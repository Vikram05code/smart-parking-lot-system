package com.smartparking.entity;

import com.smartparking.enums.SpotType;
import com.smartparking.enums.SpotSize;
import com.smartparking.enums.SpotStatus;
import jakarta.persistence.*;
import lombok.*;

/**
 * Represents an individual parking spot on a floor.
 * Uses optimistic locking (version field) in addition to pessimistic locks
 * during allocation to guard against concurrent assignment.
 */
@Entity
@Table(name = "parking_spots",
        uniqueConstraints = @UniqueConstraint(
                name = "uq_spot_floor", columnNames = {"spot_number", "floor_id"}),
        indexes = {
                @Index(name = "idx_spot_status_size", columnList = "status, spot_size"),
                @Index(name = "idx_spot_floor", columnList = "floor_id")
        })
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ParkingSpot extends BaseEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "parking_spot_seq")
    @SequenceGenerator(name = "parking_spot_seq", sequenceName = "parking_spot_seq", allocationSize = 50)
    private Long id;

    @Column(name = "spot_number", nullable = false, length = 10)
    private String spotNumber;

    @Enumerated(EnumType.STRING)
    @Column(name = "spot_size", nullable = false, length = 20)
    private SpotSize spotSize;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false, length = 20)
    @Builder.Default
    private SpotStatus status = SpotStatus.AVAILABLE;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "floor_id", nullable = false)
    private ParkingFloor floor;

    /** Optimistic lock version for conflict detection */
    @Version
    @Column(name = "version")
    private Long version;

    @Enumerated(EnumType.STRING)
    @Column(name = "spot_type", nullable = false, length = 30)
    @Builder.Default
    private SpotType spotType = SpotType.STANDARD;

    @Column(name = "priority", nullable = false)
    @Builder.Default
    private Integer priority = 100;

    @Column(name = "distance_from_entrance", nullable = false)
    @Builder.Default
    private Integer distanceFromEntrance = 999;

    @Column(name = "reservable", nullable = false)
    @Builder.Default
    private boolean reservable = true;

    /**
     * Convenience method to check if this spot can accept a vehicle.
     */
    public boolean isAvailable() {
        return status == SpotStatus.AVAILABLE;
    }

}
