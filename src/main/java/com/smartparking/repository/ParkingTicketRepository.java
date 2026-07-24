package com.smartparking.repository;

import com.smartparking.entity.ParkingTicket;
import com.smartparking.enums.TicketStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.Optional;

@Repository
public interface ParkingTicketRepository extends JpaRepository<ParkingTicket, Long> {

    Optional<ParkingTicket> findByTicketNumber(String ticketNumber);

    @Query("""
            SELECT pt FROM ParkingTicket pt
            JOIN pt.vehicle v
            WHERE v.licensePlate = :licensePlate
              AND pt.status = 'ACTIVE'
            """)
    Optional<ParkingTicket> findActiveByLicensePlate(@Param("licensePlate") String licensePlate);

    @Query("""
            SELECT pt FROM ParkingTicket pt
            JOIN pt.vehicle v
            WHERE v.id = :vehicleId
              AND pt.status = 'ACTIVE'
            """)
    Optional<ParkingTicket> findActiveByVehicleId(@Param("vehicleId") Long vehicleId);

    Page<ParkingTicket> findByStatusOrderByEntryTimeDesc(TicketStatus status, Pageable pageable);

    Page<ParkingTicket> findAllByOrderByEntryTimeDesc(Pageable pageable);

    @Query("""
            SELECT COUNT(pt) FROM ParkingTicket pt
            WHERE pt.status = :status
            """)
    long countByStatus(@Param("status") TicketStatus status);

    @Query("""
            SELECT pt FROM ParkingTicket pt
            WHERE pt.entryTime BETWEEN :from AND :to
            ORDER BY pt.entryTime DESC
            """)
    Page<ParkingTicket> findByEntryTimeBetween(
            @Param("from") LocalDateTime from,
            @Param("to") LocalDateTime to,
            Pageable pageable);
}
