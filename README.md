# Parking Lot Management System

A production-style Spring Boot backend for a multi-floor parking lot — built to demonstrate
clean OOP design, layered architecture, REST semantics, and relational schema design
(the areas most fresher SDE interviews, including Josh Technology Group's, probe directly).

> **Note on verification:** this project was written in an environment without access to
> Maven Central, so it has **not** been compiled with `mvn` here. The code has been
> carefully hand-reviewed for correctness, but **you must run `mvn clean install` yourself
> as the first real build/compile check** before relying on it. Treat this as a strong
> first draft to build, run, poke at, and genuinely understand — not a black box.

## Architecture

Standard layered Spring Boot architecture:

```
controller/   REST endpoints — request/response mapping only, no business logic
service/      Business logic, transactions, orchestration
repository/   Spring Data JPA interfaces — persistence only
entity/       JPA-mapped domain model
dto/          Request/response shapes (never expose entities directly over REST)
enums/        SpotType, VehicleType, TicketStatus
exception/    Domain exceptions + a single @RestControllerAdvice mapping them to HTTP status
config/       (reserved for cross-cutting config beans)
```

### Design patterns used (and why)

- **Inheritance + polymorphism** — `Vehicle` is an abstract JPA entity (`SINGLE_TABLE`
  inheritance) with `Car`, `Bike`, `Truck` subclasses. Each subclass answers
  `getRequiredSpotType()` for itself; `SpotAssignmentService` never branches on
  vehicle type with `if/else` — it just calls the polymorphic method.
- **Factory pattern** — `VehicleFactory` centralizes "which subclass to instantiate for
  this `VehicleType`", so no other class does that switch itself.
- **Strategy pattern** — `PricingStrategy` is an interface with two implementations,
  `HourlyPricingStrategy` (flat rate) and `VehicleTypePricingStrategy` (per-type rate from
  the DB). Spring picks the active one at startup via `@ConditionalOnProperty` reading
  `parking.pricing.strategy` in `application.yml` — `ParkingService` is never aware which
  one is wired in.
- **Where Singleton would traditionally apply** — in a non-Spring implementation, the
  `ParkingLot` aggregate root (owning all floors) is the textbook Singleton, since a
  single physical lot should have exactly one in-memory representation. Here that role
  is filled by `FloorService`/`AdminService` as Spring-managed singleton beans — Spring's
  IoC container is itself acting as the Singleton registry, so a manual
  `private static instance` pattern would be redundant.

### Concurrency safety

Two people can't be assigned the same last-available spot. `ParkingSpotRepository`
uses `@Lock(LockModeType.PESSIMISTIC_WRITE)` (a `SELECT ... FOR UPDATE`) on the spot
lookup, held for the duration of the `@Transactional` entry flow, so a second concurrent
request re-checks the spot's `occupied` flag after the first transaction commits rather
than racing it. `ParkingSpot` also carries a JPA `@Version` column as a second, optimistic
line of defense.

### Database schema

5 normalized tables — `floors`, `parking_spots`, `vehicles`, `tickets`, `pricing_rules` —
defined via a Flyway migration (`src/main/resources/db/migration/V1__init_schema.sql`),
with proper primary keys, foreign keys (`ON DELETE CASCADE`/`RESTRICT` chosen deliberately
per relationship), and indexes on the columns actually queried under load
(`spot_type + occupied`, `status`, `vehicle_id + status`).

**Interview-ready analytics query** — revenue per floor per day, using `GROUP BY`:

```sql
SELECT f.floor_number, CAST(t.exit_time AS date) AS day, SUM(t.fee) AS total_revenue
FROM tickets t
JOIN parking_spots s ON t.spot_id = s.id
JOIN floors f ON s.floor_id = f.id
WHERE t.status = 'CLOSED'
GROUP BY f.floor_number, CAST(t.exit_time AS date)
ORDER BY f.floor_number, day;
```

A window-function variant (e.g. to rank each floor's best day) wraps this as a subquery
and applies `RANK() OVER (PARTITION BY floor_number ORDER BY total_revenue DESC)` — see
the comment above `findRevenuePerFloorPerDay()` in `TicketRepository` for the full query.

## Running locally

### Option A — Docker Compose (recommended, zero local setup)

```bash
docker-compose up --build
```

This starts Postgres and the app together. The app will be available at
`http://localhost:8080` once Postgres passes its healthcheck. Flyway runs the migration
(including seed data: 2 floors with 8 spots each) automatically on startup.

### Option B — Run locally against your own Postgres

```bash
# 1. Start a local Postgres (or use Docker just for the DB):
docker run -d --name parking-postgres -p 5432:5432 \
  -e POSTGRES_DB=parking_lot -e POSTGRES_USER=parking_user -e POSTGRES_PASSWORD=parking_pass \
  postgres:16-alpine

# 2. Build and run:
mvn clean install
mvn spring-boot:run
```

Environment variables (all optional, sensible defaults in `application.yml`):
`DB_HOST`, `DB_PORT`, `DB_NAME`, `DB_USER`, `DB_PASSWORD`.

### Running tests

```bash
mvn test
```

Covers `SpotAssignmentService` (exact-size match, size fallback, never-downgrades,
lot-full) and both `PricingStrategy` implementations (hourly rounding rules,
per-vehicle-type rate lookup with fallback).

## API Reference & example requests

The seed data gives you 2 floors (floor_number 1 and 2), each with spot IDs 1–8
(3 SMALL, 3 MEDIUM, 2 LARGE) on floor 1, and 9–16 on floor 2.

### Vehicle entry

```bash
curl -X POST http://localhost:8080/api/vehicles/entry \
  -H "Content-Type: application/json" \
  -d '{"vehicleType": "CAR", "plateNumber": "DL01AB1234"}'
```
`201 Created` with the assigned ticket + spot. `409 Conflict` if the lot has no eligible
spot, or if that plate already has an active ticket.

### Vehicle exit

```bash
curl -X POST http://localhost:8080/api/tickets/1/exit
```
`200 OK` with the computed fee. `404` if the ticket doesn't exist, `400` if already closed.

### Floor availability

```bash
curl http://localhost:8080/api/floors/1/availability
```
Returns available spot counts broken down by `SMALL`/`MEDIUM`/`LARGE`.

### List all floors (summary)

```bash
curl http://localhost:8080/api/floors
```

### Admin: add a floor

```bash
curl -X POST http://localhost:8080/api/admin/floors \
  -H "Content-Type: application/json" \
  -d '{"floorNumber": 3, "name": "Second Floor"}'
```

### Admin: add spots to a floor

```bash
curl -X POST http://localhost:8080/api/admin/floors/3/spots \
  -H "Content-Type: application/json" \
  -d '{"spotType": "MEDIUM", "count": 10}'
```

## Talking points to rehearse before an interview

1. **Why single-table inheritance for `Vehicle`?** Subclasses add no new columns, only
   behaviour — `JOINED` inheritance would cost an extra join on every read for no benefit.
2. **Why pessimistic lock, not just the `@Version` column alone?** Optimistic locking
   would let both transactions proceed until commit, then fail one with an exception the
   caller has to retry. Pessimistic locking blocks the second transaction *before* it
   wastes work, which fits a short, latency-sensitive critical section like this one.
   `@Version` is kept as a defense-in-depth second layer.
3. **Why does exit set `exitTime` before calling the pricing strategy?** So the strategy
   and the persisted ticket always agree on the exact stay duration used for billing —
   there's no race between "the fee I computed" and "the exitTime I saved".
4. **Trade-off you'd flag**: the lot-wide `pricing.strategy` property is global, not
   per-transaction — swapping strategies requires a restart. In a real system you might
   instead resolve the strategy per-request (e.g. from a `PricingStrategyFactory` keyed
   by lot or tenant) if different customers needed different billing models simultaneously.
