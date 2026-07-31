# 🚗 Parking Lot Management System


### 🏗️ Production-Style Spring Boot REST API

**Clean Architecture • Object-Oriented Design • Spring Boot • PostgreSQL
• Docker • Flyway • JPA**


------------------------------------------------------------------------

# 📖 Overview

A production-style backend for managing a multi-floor parking lot. The
project demonstrates clean software architecture, RESTful API design,
object-oriented programming principles, concurrency handling, relational
database modeling, and modern Spring Boot development practices.

------------------------------------------------------------------------

# ✨ Features

-   🚗 Multi-floor parking management
-   🅿️ Automatic parking spot allocation
-   🎯 Vehicle-type aware spot assignment
-   🧠 Strategy-based pricing engine
-   🏭 Factory-based vehicle creation
-   🔄 Polymorphic vehicle hierarchy
-   🔒 Pessimistic + optimistic locking
-   🗄️ PostgreSQL + Spring Data JPA
-   📜 Flyway database migrations
-   🐳 Docker Compose support
-   🧪 Unit tested service layer
-   🌐 RESTful APIs

------------------------------------------------------------------------

# 🏛️ Architecture

``` text
Client
   │
REST Controllers
   │
Business Services
   │
Repositories (Spring Data JPA)
   │
PostgreSQL Database
```

### 📂 Layered Structure

``` text
controller/
service/
repository/
entity/
dto/
enums/
exception/
config/
```

------------------------------------------------------------------------

# 🎨 Design Patterns

  Pattern                   Purpose
  ------------------------- -----------------------------------------
  🏭 Factory                Vehicle creation
  🎯 Strategy               Pricing engine
  🧬 Inheritance            Vehicle hierarchy
  🔀 Polymorphism           Spot selection without condition chains
  📦 Dependency Injection   Spring-managed services

------------------------------------------------------------------------

# 🔒 Concurrency

To prevent multiple users from occupying the same parking spot:

-   🔐 `PESSIMISTIC_WRITE` locking
-   🔄 `@Transactional` service methods
-   🛡️ JPA `@Version` optimistic locking

------------------------------------------------------------------------

# 🗄️ Database

Core tables:

-   Floors
-   Parking Spots
-   Vehicles
-   Tickets
-   Pricing Rules

Managed through Flyway migrations.

------------------------------------------------------------------------

# 🚀 Running

## 🐳 Docker

``` bash
docker-compose up --build
```

## 💻 Local

``` bash
mvn clean install
mvn spring-boot:run
```

------------------------------------------------------------------------

# 📡 REST APIs

  Endpoint                              Description
  ------------------------------------- --------------------
  POST `/api/vehicles/entry`            Vehicle entry
  POST `/api/tickets/{id}/exit`         Vehicle exit
  GET `/api/floors`                     List floors
  GET `/api/floors/{id}/availability`   Floor availability
  POST `/api/admin/floors`              Add floor
  POST `/api/admin/floors/{id}/spots`   Add parking spots

------------------------------------------------------------------------

# 🧪 Testing

Run:

``` bash
mvn test
```

Tests cover:

-   Spot allocation
-   Pricing strategies
-   Business logic
-   Edge cases

------------------------------------------------------------------------

# 📁 Repository Structure

``` text
src
├── controller
├── service
├── repository
├── entity
├── dto
├── enums
├── exception
├── config
└── resources
```

------------------------------------------------------------------------

# ⚙️ Technologies

-   ☕ Java 21
-   🍃 Spring Boot
-   🗄️ PostgreSQL
-   📜 Flyway
-   🐳 Docker
-   🛠 Maven
-   🌱 Spring Data JPA

------------------------------------------------------------------------

# 🔮 Future Improvements

-   📱 Mobile application
-   📊 Analytics dashboard
-   💳 Payment gateway
-   📷 ANPR integration
-   ☁️ Cloud deployment
-   📡 WebSocket live occupancy

------------------------------------------------------------------------

# 📄 License

Released for educational and portfolio purposes.

------------------------------------------------------------------------

### ⭐ If you found this project useful, consider starring the repository!

