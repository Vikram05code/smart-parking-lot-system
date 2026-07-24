package com.smartparking.entity;

import com.smartparking.enums.TicketStatus;
import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * Records a single parking transaction — from entry to exit.
 * Captures the vehicle, assigned spot, times, duration, and calculated fee.
 */
@Entity
@Table(name = "parking_tickets",
        indexes = {
                @Index(name = "idx_ticket_number", columnList = "ticket_number"),
                @Index(name = "idx_ticket_vehicle_status", columnList = "vehicle_id, status"),
                @Index(name = "idx_ticket_status", columnList = "status"),
                @Index(name = "idx_ticket_entry_time", columnList = "entry_time")
        })
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ParkingTicket extends BaseEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "parking_ticket_seq")
    @SequenceGenerator(name = "parking_ticket_seq", sequenceName = "parking_ticket_seq", allocationSize = 1)
    private Long id;

    @Column(name = "ticket_number", nullable = false, unique = true, length = 30)
    private String ticketNumber;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "vehicle_id", nullable = false)
    private Vehicle vehicle;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "parking_spot_id", nullable = false)
    private ParkingSpot parkingSpot;

    @Column(name = "entry_time", nullable = false)
    private LocalDateTime entryTime;

    @Column(name = "exit_time")
    private LocalDateTime exitTime;

    /** Total duration in minutes (null until vehicle exits) */
    @Column(name = "duration_minutes")
    private Long durationMinutes;

    /** Calculated fee in INR (null until vehicle exits) */
    @Column(name = "fee", precision = 10, scale = 2)
    private BigDecimal fee;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false, length = 20)
    @Builder.Default
    private TicketStatus status = TicketStatus.ACTIVE;
}
