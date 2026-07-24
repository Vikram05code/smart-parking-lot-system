package com.smartparking.repository;

import com.smartparking.entity.ParkingSpot;
import com.smartparking.enums.SpotSize;
import com.smartparking.enums.SpotStatus;
import com.smartparking.enums.SpotType;
import jakarta.persistence.LockModeType;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ParkingSpotRepository extends JpaRepository<ParkingSpot, Long> {

    /**
     * Finds the first available spot matching one of the given sizes.
     * Uses a PESSIMISTIC_WRITE lock to prevent concurrent double-allocation.
     * Ordered by floor number then spot number to prefer lower floors and lower spot IDs.
     */

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("""
    SELECT ps
    FROM ParkingSpot ps
    JOIN ps.floor f
    WHERE ps.status = 'AVAILABLE'
      AND ps.spotSize IN :sizes
    ORDER BY
        f.floorNumber,
        ps.spotNumber
    """)
    List<ParkingSpot> findFirstAvailable(
            @Param("sizes") List<SpotSize> sizes,
            Pageable pageable);

    /**
     * Real-time availability counts grouped by spot size.
     */
    @Query("""
            SELECT ps.spotSize, COUNT(ps)
            FROM ParkingSpot ps
            WHERE ps.status = :status
            GROUP BY ps.spotSize
            """)
    List<Object[]> countByStatus(@Param("status") SpotStatus status);

    /**
     * All spots with their status for a given floor.
     */
    List<ParkingSpot> findByFloorIdOrderBySpotNumberAsc(Long floorId);

    /**
     * Total spot count grouped by size.
     */
    @Query("SELECT ps.spotSize, COUNT(ps) FROM ParkingSpot ps GROUP BY ps.spotSize")
    List<Object[]> countBySize();

    /**
     * Availability overview: count per size and status.
     */
    @Query("""
            SELECT ps.spotSize, ps.status, COUNT(ps)
            FROM ParkingSpot ps
            GROUP BY ps.spotSize, ps.status
            """)
    List<Object[]> countBySizeAndStatus();

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("""
    SELECT ps
    FROM ParkingSpot ps
    JOIN ps.floor f
    WHERE ps.status = 'AVAILABLE'
      AND ps.spotSize IN :sizes
    ORDER BY
        f.entrancePriority,
        ps.distanceFromEntrance,
        ps.priority
    """)
    List<ParkingSpot> findNearestAvailable(
            @Param("sizes") List<SpotSize> sizes,
            Pageable pageable);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("""
    SELECT ps
    FROM ParkingSpot ps
    JOIN ps.floor f
    WHERE ps.status = 'AVAILABLE'
      AND ps.spotType = :spotType
      AND ps.spotSize IN :sizes
    ORDER BY
        f.entrancePriority,
        ps.priority
    """)
    List<ParkingSpot> findAvailableBySpotType(
            @Param("spotType") SpotType spotType,
            @Param("sizes") List<SpotSize> sizes,
            Pageable pageable);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("""
    SELECT ps
    FROM ParkingSpot ps
    WHERE ps.status='AVAILABLE'
      AND ps.floor.floorNumber=:floor
      AND ps.spotSize IN :sizes
    ORDER BY ps.priority
    """)
    List<ParkingSpot> findAvailableOnFloor(
            @Param("floor") Integer floor,
            @Param("sizes") List<SpotSize> sizes,
            Pageable pageable);


}
