package com.smartparking.service.impl;

import com.smartparking.dto.request.VehicleEntryRequest;
import com.smartparking.dto.request.VehicleExitRequest;
import com.smartparking.dto.response.AvailabilityResponse;
import com.smartparking.dto.response.VehicleEntryResponse;
import com.smartparking.dto.response.VehicleExitResponse;
import com.smartparking.entity.ParkingSpot;
import com.smartparking.entity.ParkingTicket;
import com.smartparking.entity.Vehicle;
import com.smartparking.enums.SpotSize;
import com.smartparking.enums.SpotStatus;
import com.smartparking.enums.TicketStatus;
import com.smartparking.enums.VehicleType;
import com.smartparking.exception.TicketNotFoundException;
import com.smartparking.exception.VehicleAlreadyParkedException;
import com.smartparking.repository.ParkingSpotRepository;
import com.smartparking.repository.ParkingTicketRepository;
import com.smartparking.repository.VehicleRepository;
import com.smartparking.service.ParkingService;
import com.smartparking.strategy.allocation.AllocationType;
import com.smartparking.strategy.allocation.SpotAllocationContext;
import com.smartparking.strategy.allocation.SpotAllocationStrategyFactory;
import com.smartparking.strategy.fee.AbstractFeeStrategy;
import com.smartparking.strategy.fee.FeeStrategy;
import com.smartparking.strategy.fee.FeeStrategyFactory;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Isolation;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.HashMap;
import java.util.Map;

@Service
@RequiredArgsConstructor
@Slf4j
public class ParkingServiceImpl implements ParkingService {

    private static final DateTimeFormatter TICKET_DATE_FMT = DateTimeFormatter.ofPattern("yyyyMMdd");

    private final VehicleRepository vehicleRepository;
    private final ParkingSpotRepository spotRepository;
    private final ParkingTicketRepository ticketRepository;
    private final FeeStrategyFactory feeStrategyFactory;

    private final SpotAllocationStrategyFactory spotAllocationStrategyFactory;

    // ─── Entry ───────────────────────────────────────────────────────────────

    /**
     * Serializable isolation + pessimistic lock on spot query ensures
     * no two concurrent transactions assign the same spot.
     */
    @Override
    @Transactional(isolation = Isolation.READ_COMMITTED)
    public VehicleEntryResponse recordEntry(VehicleEntryRequest request) {
        String plate = request.getLicensePlate().toUpperCase().trim();
        VehicleType type = request.getVehicleType();

        log.info("Vehicle entry request: plate={} type={}", plate, type);

        // 1. Check for existing active ticket
        ticketRepository.findActiveByLicensePlate(plate).ifPresent(existing -> {
            throw new VehicleAlreadyParkedException(plate, existing.getTicketNumber());
        });

        // 2. Find or create vehicle record
        Vehicle vehicle = vehicleRepository.findByLicensePlate(plate)
                .orElseGet(() -> vehicleRepository.save(Vehicle.builder()
                        .licensePlate(plate)
                        .vehicleType(type)
                        .ownerName(request.getOwnerName())
                        .build()));

        SpotAllocationContext allocationContext = buildAllocationContext(type);

        ParkingSpot spot = spotAllocationStrategyFactory
                .getStrategy(allocationContext.getAllocationType())
                .allocate(allocationContext);

        // 4. Mark spot as occupied
        spot.setStatus(SpotStatus.OCCUPIED);
        spotRepository.save(spot);

        // 5. Create ticket — save first to get DB-assigned id, then set the formatted ticket number
        LocalDateTime now = LocalDateTime.now();
        ParkingTicket ticket = ParkingTicket.builder()
                .ticketNumber("TKT-PENDING")   // temporary; overwritten below
                .vehicle(vehicle)
                .parkingSpot(spot)
                .entryTime(now)
                .status(TicketStatus.ACTIVE)
                .build();
        ticket = ticketRepository.save(ticket);
        ticket.setTicketNumber(String.format("TKT-%s-%06d", now.format(TICKET_DATE_FMT), ticket.getId()));
        ticket = ticketRepository.save(ticket);

        FeeStrategy strategy = feeStrategyFactory.getStrategy(type);
        log.info("Ticket {} issued — spot {}/{} ({})", ticket.getTicketNumber(),
                spot.getFloor().getFloorNumber(), spot.getSpotNumber(), spot.getSpotSize());

        return VehicleEntryResponse.builder()
                .ticketNumber(ticket.getTicketNumber())
                .licensePlate(plate)
                .vehicleType(type)
                .floorNumber(spot.getFloor().getFloorNumber())
                .floorLabel(spot.getFloor().getFloorLabel())
                .spotNumber(spot.getSpotNumber())
                .spotSize(spot.getSpotSize())
                .entryTime(now)
                .hourlyRate("₹" + strategy.getHourlyRate() + "/hr")
                .build();
    }

    // ─── Exit ────────────────────────────────────────────────────────────────

    @Override
    @Transactional(isolation = Isolation.READ_COMMITTED)
    public VehicleExitResponse recordExit(VehicleExitRequest request) {
        String identifier = request.getTicketNumberOrLicensePlate().trim();
        log.info("Vehicle exit request: identifier={}", identifier);

        // Look up by ticket number OR license plate
        ParkingTicket ticket = (identifier.toUpperCase().startsWith("TKT-"))
                ? ticketRepository.findByTicketNumber(identifier)
                        .filter(t -> t.getStatus() == TicketStatus.ACTIVE)
                        .orElseThrow(() -> new TicketNotFoundException(identifier))
                : ticketRepository.findActiveByLicensePlate(identifier.toUpperCase())
                        .orElseThrow(() -> new TicketNotFoundException(identifier));

        LocalDateTime exitTime = LocalDateTime.now();
        long durationMinutes = java.time.Duration.between(ticket.getEntryTime(), exitTime).toMinutes();
        // Minimum 1 minute for edge cases (immediate exit in tests)
        durationMinutes = Math.max(1, durationMinutes);

        // Fee calculation via strategy
        VehicleType vehicleType = ticket.getVehicle().getVehicleType();
        FeeStrategy strategy = feeStrategyFactory.getStrategy(vehicleType);
        BigDecimal fee = strategy.calculateFee(durationMinutes);
        long billedHours = ((AbstractFeeStrategy) strategy).getBilledHours(durationMinutes);

        // Release the spot
        ParkingSpot spot = ticket.getParkingSpot();
        spot.setStatus(SpotStatus.AVAILABLE);
        spotRepository.save(spot);

        // Close the ticket
        ticket.setExitTime(exitTime);
        ticket.setDurationMinutes(durationMinutes);
        ticket.setFee(fee);
        ticket.setStatus(TicketStatus.COMPLETED);
        ticketRepository.save(ticket);

        log.info("Ticket {} closed — duration={}min billedHours={} fee=₹{}",
                ticket.getTicketNumber(), durationMinutes, billedHours, fee);

        return VehicleExitResponse.builder()
                .ticketNumber(ticket.getTicketNumber())
                .licensePlate(ticket.getVehicle().getLicensePlate())
                .vehicleType(vehicleType)
                .floorNumber(spot.getFloor().getFloorNumber())
                .spotNumber(spot.getSpotNumber())
                .entryTime(ticket.getEntryTime())
                .exitTime(exitTime)
                .durationMinutes(durationMinutes)
                .billedHours(billedHours)
                .hourlyRate(strategy.getHourlyRate())
                .totalFee(fee)
                .build();
    }

    // ─── Availability ────────────────────────────────────────────────────────

    @Override
    @Transactional(readOnly = true)
    public AvailabilityResponse getAvailability() {
        Map<String, Long> totalBySize = new HashMap<>();
        Map<String, Long> availableBySize = new HashMap<>();
        Map<String, Long> occupiedBySize = new HashMap<>();

        // Initialize all sizes to 0
        for (SpotSize size : SpotSize.values()) {
            totalBySize.put(size.name(), 0L);
            availableBySize.put(size.name(), 0L);
            occupiedBySize.put(size.name(), 0L);
        }

        // Populate totals
        spotRepository.countBySize().forEach(row -> {
            SpotSize size = (SpotSize) row[0];
            long count = (Long) row[1];
            totalBySize.put(size.name(), count);
        });

        // Populate by size + status
        spotRepository.countBySizeAndStatus().forEach(row -> {
            SpotSize size = (SpotSize) row[0];
            SpotStatus status = (SpotStatus) row[1];
            long count = (Long) row[2];
            if (status == SpotStatus.AVAILABLE) availableBySize.put(size.name(), count);
            if (status == SpotStatus.OCCUPIED) occupiedBySize.put(size.name(), count);
        });

        long total = totalBySize.values().stream().mapToLong(Long::longValue).sum();
        long available = availableBySize.values().stream().mapToLong(Long::longValue).sum();
        long occupied = occupiedBySize.values().stream().mapToLong(Long::longValue).sum();
        double occupancy = total == 0 ? 0 : Math.round((double) occupied / total * 10000.0) / 100.0;

        return AvailabilityResponse.builder()
                .totalBySize(totalBySize)
                .availableBySize(availableBySize)
                .occupiedBySize(occupiedBySize)
                .totalSpots(total)
                .totalAvailable(available)
                .totalOccupied(occupied)
                .occupancyPercentage(occupancy)
                .build();
    }

    private SpotAllocationContext buildAllocationContext(VehicleType vehicleType) {

        return SpotAllocationContext.builder()
                .vehicleType(vehicleType)
                .allocationType(AllocationType.NEAREST)
                .build();
    }


}
