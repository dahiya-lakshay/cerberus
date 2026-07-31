package com.jtg.parkinglot.repository;

import com.jtg.parkinglot.entity.Ticket;
import com.jtg.parkinglot.enums.TicketStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface TicketRepository extends JpaRepository<Ticket, Long> {

    Optional<Ticket> findBySpotIdAndStatus(Long spotId, TicketStatus status);

    Optional<Ticket> findByVehicleIdAndStatus(Long vehicleId, TicketStatus status);

    /**
     * Interview-ready analytics query: total revenue per floor per day,
     * using GROUP BY over closed tickets.
     *
     * Returns rows of [floor_number, day, total_revenue].
     *
     * A window-function variant of the same idea (e.g. to additionally
     * rank days by revenue within each floor) would look like:
     *
     *   SELECT floor_number, day, total_revenue,
     *          RANK() OVER (PARTITION BY floor_number ORDER BY total_revenue DESC) AS rank_in_floor
     *   FROM ( ...the GROUP BY query below as a subquery... ) revenue_by_day;
     *
     * i.e. wrap this aggregate in a subquery and apply RANK()/DENSE_RANK()
     * partitioned by floor_number to answer "best day per floor" style
     * questions without a second round trip to the DB.
     */
    @Query(value = """
            SELECT f.floor_number AS floorNumber,
                   CAST(t.exit_time AS date) AS day,
                   SUM(t.fee) AS totalRevenue
            FROM tickets t
            JOIN parking_spots s ON t.spot_id = s.id
            JOIN floors f ON s.floor_id = f.id
            WHERE t.status = 'CLOSED'
            GROUP BY f.floor_number, CAST(t.exit_time AS date)
            ORDER BY f.floor_number ASC, day ASC
            """, nativeQuery = true)
    List<FloorDailyRevenueRow> findRevenuePerFloorPerDay();

    interface FloorDailyRevenueRow {
        Integer getFloorNumber();
        java.sql.Date getDay();
        java.math.BigDecimal getTotalRevenue();
    }
}
