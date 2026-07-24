package com.smartparking.entity;

import jakarta.persistence.*;
import lombok.*;

import java.util.ArrayList;
import java.util.List;

/**
 * Represents a single floor within a parking lot.
 */
@Entity
@Table(name = "parking_floors",
        uniqueConstraints = @UniqueConstraint(
                name = "uq_floor_lot", columnNames = {"floor_number", "parking_lot_id"}))
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ParkingFloor extends BaseEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "parking_floor_seq")
    @SequenceGenerator(name = "parking_floor_seq", sequenceName = "parking_floor_seq", allocationSize = 1)
    private Long id;

    @Column(name = "floor_number", nullable = false)
    private int floorNumber;

    @Column(name = "floor_label", nullable = false, length = 50)
    private String floorLabel;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "parking_lot_id", nullable = false)
    private ParkingLot parkingLot;

    @OneToMany(mappedBy = "floor", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    @Builder.Default
    private List<ParkingSpot> spots = new ArrayList<>();

    @Column(name = "entrance_priority", nullable = false)
    @Builder.Default
    private Integer entrancePriority = 1;
}
