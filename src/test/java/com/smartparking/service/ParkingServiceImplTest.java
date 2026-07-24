package com.smartparking.service;

import com.smartparking.dto.request.VehicleEntryRequest;
import com.smartparking.dto.request.VehicleExitRequest;
import com.smartparking.dto.response.AvailabilityResponse;
import com.smartparking.dto.response.VehicleEntryResponse;
import com.smartparking.dto.response.VehicleExitResponse;
import com.smartparking.entity.ParkingFloor;
import com.smartparking.entity.ParkingSpot;
import com.smartparking.entity.ParkingTicket;
import com.smartparking.entity.Vehicle;
import com.smartparking.enums.SpotSize;
import com.smartparking.enums.SpotStatus;
import com.smartparking.enums.TicketStatus;
import com.smartparking.enums.VehicleType;
import com.smartparking.exception.SpotNotAvailableException;
import com.smartparking.exception.TicketNotFoundException;
import com.smartparking.exception.VehicleAlreadyParkedException;
import com.smartparking.repository.ParkingSpotRepository;
import com.smartparking.repository.ParkingTicketRepository;
import com.smartparking.repository.VehicleRepository;
import com.smartparking.service.impl.ParkingServiceImpl;
import com.smartparking.strategy.allocation.AllocationType;
import com.smartparking.strategy.allocation.SpotAllocationContext;
import com.smartparking.strategy.allocation.SpotAllocationStrategy;
import com.smartparking.strategy.allocation.SpotAllocationStrategyFactory;
import com.smartparking.strategy.fee.CarFeeStrategy;
import com.smartparking.strategy.fee.FeeStrategyFactory;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Collections;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ParkingServiceImplTest {

    @Mock
    private VehicleRepository vehicleRepository;

    @Mock
    private ParkingSpotRepository parkingSpotRepository;

    @Mock
    private ParkingTicketRepository parkingTicketRepository;

    @Mock
    private FeeStrategyFactory feeStrategyFactory;

    @Mock
    private SpotAllocationStrategyFactory spotAllocationStrategyFactory;

    @Mock
    private SpotAllocationStrategy spotAllocationStrategy;

    @InjectMocks
    private ParkingServiceImpl parkingService;

    private CarFeeStrategy carFeeStrategy;

    @BeforeEach
    void setUp() {

        carFeeStrategy = new CarFeeStrategy();

        org.springframework.test.util.ReflectionTestUtils.setField(
                carFeeStrategy,
                "hourlyRate",
                new BigDecimal("40.00"));

        org.springframework.test.util.ReflectionTestUtils.setField(
                carFeeStrategy,
                "minimumHours",
                1);
    }

    @Test
    @DisplayName("recordEntry() should create ticket for existing vehicle")
    void shouldCreateTicketForExistingVehicle() {

        // Arrange

        VehicleEntryRequest request = VehicleEntryRequest.builder()
                .licensePlate("MH12AB1234")
                .ownerName("Vikram")
                .vehicleType(VehicleType.CAR)
                .build();

        Vehicle vehicle = Vehicle.builder()
                .id(1L)
                .licensePlate("MH12AB1234")
                .vehicleType(VehicleType.CAR)
                .ownerName("Vikram")
                .build();

        ParkingFloor floor = ParkingFloor.builder()
                .id(1L)
                .floorNumber(1)
                .floorLabel("Ground")
                .build();

        ParkingSpot spot = ParkingSpot.builder()
                .id(10L)
                .spotNumber("A-01")
                .spotSize(SpotSize.MEDIUM)
                .status(SpotStatus.AVAILABLE)
                .floor(floor)
                .build();

        ParkingTicket ticket = ParkingTicket.builder()
                .id(100L)
                .ticketNumber("TKT-PENDING")
                .vehicle(vehicle)
                .parkingSpot(spot)
                .status(TicketStatus.ACTIVE)
                .build();

        when(parkingTicketRepository.findActiveByLicensePlate(any()))
                .thenReturn(Optional.empty());

        when(vehicleRepository.findByLicensePlate(any()))
                .thenReturn(Optional.of(vehicle));

        when(spotAllocationStrategyFactory.getStrategy(any(AllocationType.class)))
                .thenReturn(spotAllocationStrategy);

        when(spotAllocationStrategy.allocate(any(SpotAllocationContext.class)))
                .thenReturn(spot);

        when(parkingSpotRepository.save(any(ParkingSpot.class)))
                .thenReturn(spot);

        when(parkingTicketRepository.save(any(ParkingTicket.class)))
                .thenAnswer(invocation -> {

                    ParkingTicket t = invocation.getArgument(0);

                    if (t.getId() == null) {
                        t.setId(100L);
                    }

                    return t;
                });

        when(feeStrategyFactory.getStrategy(VehicleType.CAR))
                .thenReturn(carFeeStrategy);

        // Act

        VehicleEntryResponse response =
                parkingService.recordEntry(request);

        // Assert

        assertThat(response).isNotNull();

        assertThat(response.getLicensePlate())
                .isEqualTo("MH12AB1234");

        assertThat(response.getVehicleType())
                .isEqualTo(VehicleType.CAR);

        assertThat(response.getSpotNumber())
                .isEqualTo("A-01");

        assertThat(response.getSpotSize())
                .isEqualTo(SpotSize.MEDIUM);

        assertThat(response.getHourlyRate())
                .isEqualTo("₹40.00/hr");

        assertThat(response.getTicketNumber())
                .startsWith("TKT-");

        ArgumentCaptor<ParkingSpot> spotCaptor =
                ArgumentCaptor.forClass(ParkingSpot.class);

        verify(parkingSpotRepository)
                .save(spotCaptor.capture());

        assertThat(spotCaptor.getValue().getStatus())
                .isEqualTo(SpotStatus.OCCUPIED);

        verify(vehicleRepository, never())
                .save(any());

        verify(parkingTicketRepository, times(2))
                .save(any(ParkingTicket.class));

        verify(spotAllocationStrategy)
                .allocate(any(SpotAllocationContext.class));
    }

    @Test
    @DisplayName("recordEntry() should create a new vehicle when it does not exist")
    void shouldCreateNewVehicleWhenVehicleDoesNotExist() {

        // Arrange

        VehicleEntryRequest request = VehicleEntryRequest.builder()
                .licensePlate("MH12XY9999")
                .ownerName("Vikram")
                .vehicleType(VehicleType.CAR)
                .build();

        ParkingFloor floor = ParkingFloor.builder()
                .id(1L)
                .floorNumber(1)
                .floorLabel("Ground")
                .build();

        ParkingSpot spot = ParkingSpot.builder()
                .id(10L)
                .spotNumber("A-01")
                .spotSize(SpotSize.MEDIUM)
                .status(SpotStatus.AVAILABLE)
                .floor(floor)
                .build();

        Vehicle savedVehicle = Vehicle.builder()
                .id(1L)
                .licensePlate("MH12XY9999")
                .ownerName("Vikram")
                .vehicleType(VehicleType.CAR)
                .build();

        when(parkingTicketRepository.findActiveByLicensePlate(any()))
                .thenReturn(Optional.empty());

        when(vehicleRepository.findByLicensePlate(any()))
                .thenReturn(Optional.empty());

        when(vehicleRepository.save(any(Vehicle.class)))
                .thenReturn(savedVehicle);

        when(spotAllocationStrategyFactory.getStrategy(any(AllocationType.class)))
                .thenReturn(spotAllocationStrategy);

        when(spotAllocationStrategy.allocate(any(SpotAllocationContext.class)))
                .thenReturn(spot);

        when(parkingSpotRepository.save(any(ParkingSpot.class)))
                .thenReturn(spot);

        when(parkingTicketRepository.save(any(ParkingTicket.class)))
                .thenAnswer(invocation -> {
                    ParkingTicket ticket = invocation.getArgument(0);
                    if (ticket.getId() == null) {
                        ticket.setId(101L);
                    }
                    return ticket;
                });

        when(feeStrategyFactory.getStrategy(VehicleType.CAR))
                .thenReturn(carFeeStrategy);

        // Act

        VehicleEntryResponse response = parkingService.recordEntry(request);

        // Assert

        assertThat(response).isNotNull();

        assertThat(response.getLicensePlate())
                .isEqualTo("MH12XY9999");

        assertThat(response.getSpotNumber())
                .isEqualTo("A-01");

        assertThat(response.getVehicleType())
                .isEqualTo(VehicleType.CAR);

        ArgumentCaptor<Vehicle> vehicleCaptor =
                ArgumentCaptor.forClass(Vehicle.class);

        verify(vehicleRepository).save(vehicleCaptor.capture());

        Vehicle capturedVehicle = vehicleCaptor.getValue();

        assertThat(capturedVehicle.getLicensePlate())
                .isEqualTo("MH12XY9999");

        assertThat(capturedVehicle.getOwnerName())
                .isEqualTo("Vikram");

        assertThat(capturedVehicle.getVehicleType())
                .isEqualTo(VehicleType.CAR);

        verify(vehicleRepository).findByLicensePlate("MH12XY9999");
        verify(spotAllocationStrategy).allocate(any(SpotAllocationContext.class));
        verify(parkingSpotRepository).save(any(ParkingSpot.class));
        verify(parkingTicketRepository, times(2)).save(any(ParkingTicket.class));
    }

    @Test
    @DisplayName("recordEntry() should throw exception when vehicle is already parked")
    void shouldThrowExceptionWhenVehicleAlreadyParked() {

        // Arrange

        VehicleEntryRequest request = VehicleEntryRequest.builder()
                .licensePlate("MH12AB1234")
                .ownerName("Vikram")
                .vehicleType(VehicleType.CAR)
                .build();

        ParkingTicket activeTicket = ParkingTicket.builder()
                .id(1L)
                .ticketNumber("TKT-20260724-000001")
                .status(TicketStatus.ACTIVE)
                .build();

        when(parkingTicketRepository.findActiveByLicensePlate("MH12AB1234"))
                .thenReturn(Optional.of(activeTicket));

        // Act & Assert

        assertThatThrownBy(() -> parkingService.recordEntry(request))
                .isInstanceOf(VehicleAlreadyParkedException.class)
                .hasMessageContaining("MH12AB1234")
                .hasMessageContaining("TKT-20260724-000001");

        // Verify no further interactions

        verify(vehicleRepository, never()).findByLicensePlate(any());
        verify(vehicleRepository, never()).save(any());

        verify(spotAllocationStrategyFactory, never()).getStrategy(any());

        verify(spotAllocationStrategy, never()).allocate(any());

        verify(parkingSpotRepository, never()).save(any());

        verify(parkingTicketRepository, never()).save(any());
    }

    @Test
    @DisplayName("recordEntry() should throw exception when no parking spot is available")
    void shouldThrowExceptionWhenNoParkingSpotAvailable() {

        // Arrange

        VehicleEntryRequest request = VehicleEntryRequest.builder()
                .licensePlate("MH12AB1234")
                .ownerName("Vikram")
                .vehicleType(VehicleType.CAR)
                .build();

        Vehicle vehicle = Vehicle.builder()
                .id(1L)
                .licensePlate("MH12AB1234")
                .vehicleType(VehicleType.CAR)
                .ownerName("Vikram")
                .build();

        when(parkingTicketRepository.findActiveByLicensePlate("MH12AB1234"))
                .thenReturn(Optional.empty());

        when(vehicleRepository.findByLicensePlate("MH12AB1234"))
                .thenReturn(Optional.of(vehicle));

        when(spotAllocationStrategyFactory.getStrategy(any(AllocationType.class)))
                .thenReturn(spotAllocationStrategy);

        when(spotAllocationStrategy.allocate(any(SpotAllocationContext.class)))
                .thenThrow(new SpotNotAvailableException(VehicleType.CAR));

        // Act & Assert

        assertThatThrownBy(() -> parkingService.recordEntry(request))
                .isInstanceOf(SpotNotAvailableException.class);

        // Verify interactions

        verify(vehicleRepository).findByLicensePlate("MH12AB1234");

        verify(spotAllocationStrategyFactory)
                .getStrategy(any(AllocationType.class));

        verify(spotAllocationStrategy)
                .allocate(any(SpotAllocationContext.class));

        // Nothing should be persisted

        verify(parkingSpotRepository, never()).save(any());

        verify(parkingTicketRepository, never()).save(any());
    }

    @Test
    @DisplayName("recordExit() should complete parking when ticket number is provided")
    void shouldCompleteParkingWhenTicketNumberIsProvided() {

        // Arrange

        ParkingFloor floor = ParkingFloor.builder()
                .id(1L)
                .floorNumber(1)
                .floorLabel("Ground")
                .build();

        ParkingSpot spot = ParkingSpot.builder()
                .id(10L)
                .spotNumber("A-01")
                .spotSize(SpotSize.MEDIUM)
                .status(SpotStatus.OCCUPIED)
                .floor(floor)
                .build();

        Vehicle vehicle = Vehicle.builder()
                .id(1L)
                .licensePlate("MH12AB1234")
                .vehicleType(VehicleType.CAR)
                .ownerName("Vikram")
                .build();

        LocalDateTime entryTime = LocalDateTime.now().minusHours(2);

        ParkingTicket ticket = ParkingTicket.builder()
                .id(100L)
                .ticketNumber("TKT-20260724-000001")
                .vehicle(vehicle)
                .parkingSpot(spot)
                .entryTime(entryTime)
                .status(TicketStatus.ACTIVE)
                .build();

        VehicleExitRequest request = VehicleExitRequest.builder()
                .ticketNumberOrLicensePlate("TKT-20260724-000001")
                .build();

        when(parkingTicketRepository.findByTicketNumber("TKT-20260724-000001"))
                .thenReturn(Optional.of(ticket));

        when(feeStrategyFactory.getStrategy(VehicleType.CAR))
                .thenReturn(carFeeStrategy);

        when(parkingSpotRepository.save(any(ParkingSpot.class)))
                .thenReturn(spot);

        when(parkingTicketRepository.save(any(ParkingTicket.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        // Act

        VehicleExitResponse response = parkingService.recordExit(request);

        // Assert

        assertThat(response).isNotNull();

        assertThat(response.getTicketNumber())
                .isEqualTo("TKT-20260724-000001");

        assertThat(response.getLicensePlate())
                .isEqualTo("MH12AB1234");

        assertThat(response.getVehicleType())
                .isEqualTo(VehicleType.CAR);

        assertThat(response.getSpotNumber())
                .isEqualTo("A-01");

        assertThat(response.getHourlyRate())
                .isEqualByComparingTo("40.00");

        assertThat(response.getTotalFee())
                .isEqualByComparingTo("80.00");

        assertThat(response.getBilledHours())
                .isEqualTo(2);

        assertThat(response.getDurationMinutes())
                .isGreaterThanOrEqualTo(120);

        // Verify parking spot released

        ArgumentCaptor<ParkingSpot> spotCaptor =
                ArgumentCaptor.forClass(ParkingSpot.class);

        verify(parkingSpotRepository).save(spotCaptor.capture());

        assertThat(spotCaptor.getValue().getStatus())
                .isEqualTo(SpotStatus.AVAILABLE);

        // Verify ticket completed

        ArgumentCaptor<ParkingTicket> ticketCaptor =
                ArgumentCaptor.forClass(ParkingTicket.class);

        verify(parkingTicketRepository).save(ticketCaptor.capture());

        ParkingTicket savedTicket = ticketCaptor.getValue();

        assertThat(savedTicket.getStatus())
                .isEqualTo(TicketStatus.COMPLETED);

        assertThat(savedTicket.getFee())
                .isEqualByComparingTo("80.00");

        assertThat(savedTicket.getExitTime())
                .isNotNull();
    }

    @Test
    @DisplayName("recordExit() should complete parking when license plate is provided")
    void shouldCompleteParkingWhenLicensePlateIsProvided() {

        // Arrange

        ParkingFloor floor = ParkingFloor.builder()
                .id(1L)
                .floorNumber(2)
                .floorLabel("First Floor")
                .build();

        ParkingSpot spot = ParkingSpot.builder()
                .id(10L)
                .spotNumber("B-15")
                .spotSize(SpotSize.MEDIUM)
                .status(SpotStatus.OCCUPIED)
                .floor(floor)
                .build();

        Vehicle vehicle = Vehicle.builder()
                .id(1L)
                .licensePlate("MH12AB1234")
                .vehicleType(VehicleType.CAR)
                .ownerName("Vikram")
                .build();

        ParkingTicket ticket = ParkingTicket.builder()
                .id(101L)
                .ticketNumber("TKT-20260724-000001")
                .vehicle(vehicle)
                .parkingSpot(spot)
                .entryTime(LocalDateTime.now().minusMinutes(95))
                .status(TicketStatus.ACTIVE)
                .build();

        VehicleExitRequest request = VehicleExitRequest.builder()
                .ticketNumberOrLicensePlate("MH12AB1234")
                .build();

        when(parkingTicketRepository.findActiveByLicensePlate("MH12AB1234"))
                .thenReturn(Optional.of(ticket));

        when(feeStrategyFactory.getStrategy(VehicleType.CAR))
                .thenReturn(carFeeStrategy);

        when(parkingSpotRepository.save(any()))
                .thenReturn(spot);

        when(parkingTicketRepository.save(any()))
                .thenAnswer(invocation -> invocation.getArgument(0));

        // Act

        VehicleExitResponse response =
                parkingService.recordExit(request);

        // Assert

        assertThat(response).isNotNull();

        assertThat(response.getLicensePlate())
                .isEqualTo("MH12AB1234");

        assertThat(response.getVehicleType())
                .isEqualTo(VehicleType.CAR);

        assertThat(response.getSpotNumber())
                .isEqualTo("B-15");

        assertThat(response.getBilledHours())
                .isEqualTo(2);

        assertThat(response.getTotalFee())
                .isEqualByComparingTo("80.00");

        verify(parkingTicketRepository)
                .findActiveByLicensePlate("MH12AB1234");

        verify(parkingSpotRepository)
                .save(any(ParkingSpot.class));

        verify(parkingTicketRepository)
                .save(any(ParkingTicket.class));
    }

    @Test
    @DisplayName("recordExit() should throw exception when ticket is not found")
    void shouldThrowExceptionWhenTicketNotFound() {

        // Arrange

        VehicleExitRequest request = VehicleExitRequest.builder()
                .ticketNumberOrLicensePlate("TKT-20260724-999999")
                .build();

        when(parkingTicketRepository.findByTicketNumber("TKT-20260724-999999"))
                .thenReturn(Optional.empty());

        // Act & Assert

        assertThatThrownBy(() -> parkingService.recordExit(request))
                .isInstanceOf(TicketNotFoundException.class);

        verify(feeStrategyFactory, never())
                .getStrategy(any());

        verify(parkingSpotRepository, never())
                .save(any());

        verify(parkingTicketRepository, never())
                .save(any());
    }

    @Test
    @DisplayName("recordExit() should charge minimum one hour for immediate exit")
    void shouldChargeMinimumOneHour() {

        ParkingFloor floor = ParkingFloor.builder()
                .floorNumber(1)
                .floorLabel("Ground")
                .build();

        ParkingSpot spot = ParkingSpot.builder()
                .spotNumber("A-01")
                .spotSize(SpotSize.MEDIUM)
                .status(SpotStatus.OCCUPIED)
                .floor(floor)
                .build();

        Vehicle vehicle = Vehicle.builder()
                .licensePlate("MH12AB1234")
                .vehicleType(VehicleType.CAR)
                .build();

        ParkingTicket ticket = ParkingTicket.builder()
                .ticketNumber("TKT-20260724-000001")
                .vehicle(vehicle)
                .parkingSpot(spot)
                .entryTime(LocalDateTime.now())
                .status(TicketStatus.ACTIVE)
                .build();

        VehicleExitRequest request = VehicleExitRequest.builder()
                .ticketNumberOrLicensePlate("TKT-20260724-000001")
                .build();

        when(parkingTicketRepository.findByTicketNumber(any()))
                .thenReturn(Optional.of(ticket));

        when(feeStrategyFactory.getStrategy(VehicleType.CAR))
                .thenReturn(carFeeStrategy);

        when(parkingSpotRepository.save(any()))
                .thenReturn(spot);

        when(parkingTicketRepository.save(any()))
                .thenAnswer(invocation -> invocation.getArgument(0));

        VehicleExitResponse response =
                parkingService.recordExit(request);

        assertThat(response.getBilledHours()).isEqualTo(1);

        assertThat(response.getTotalFee())
                .isEqualByComparingTo("40.00");
    }

    @Test
    @DisplayName("getAvailability() should return availability summary")
    void shouldReturnAvailabilitySummary() {

        // Arrange

        List<Object[]> totalBySize = List.of(
                new Object[]{SpotSize.SMALL, 10L},
                new Object[]{SpotSize.MEDIUM, 20L},
                new Object[]{SpotSize.LARGE, 5L}
        );

        List<Object[]> byStatus = List.of(
                new Object[]{SpotSize.SMALL, SpotStatus.AVAILABLE, 6L},
                new Object[]{SpotSize.SMALL, SpotStatus.OCCUPIED, 4L},

                new Object[]{SpotSize.MEDIUM, SpotStatus.AVAILABLE, 15L},
                new Object[]{SpotSize.MEDIUM, SpotStatus.OCCUPIED, 5L},

                new Object[]{SpotSize.LARGE, SpotStatus.AVAILABLE, 2L},
                new Object[]{SpotSize.LARGE, SpotStatus.OCCUPIED, 3L}
        );

        when(parkingSpotRepository.countBySize())
                .thenReturn(totalBySize);

        when(parkingSpotRepository.countBySizeAndStatus())
                .thenReturn(byStatus);

        // Act

        AvailabilityResponse response =
                parkingService.getAvailability();

        // Assert

        assertThat(response).isNotNull();

        assertThat(response.getTotalSpots()).isEqualTo(35);
        assertThat(response.getTotalAvailable()).isEqualTo(23);
        assertThat(response.getTotalOccupied()).isEqualTo(12);

        assertThat(response.getOccupancyPercentage())
                .isEqualTo(34.29);

        assertThat(response.getTotalBySize())
                .containsEntry("SMALL", 10L)
                .containsEntry("MEDIUM", 20L)
                .containsEntry("LARGE", 5L);

        assertThat(response.getAvailableBySize())
                .containsEntry("SMALL", 6L)
                .containsEntry("MEDIUM", 15L)
                .containsEntry("LARGE", 2L);

        assertThat(response.getOccupiedBySize())
                .containsEntry("SMALL", 4L)
                .containsEntry("MEDIUM", 5L)
                .containsEntry("LARGE", 3L);

        verify(parkingSpotRepository).countBySize();
        verify(parkingSpotRepository).countBySizeAndStatus();
    }

    @Test
    @DisplayName("getAvailability() should return zero statistics when parking lot is empty")
    void shouldReturnZeroAvailabilityWhenNoSpotsExist() {

        when(parkingSpotRepository.countBySize())
                .thenReturn(Collections.emptyList());

        when(parkingSpotRepository.countBySizeAndStatus())
                .thenReturn(Collections.emptyList());

        AvailabilityResponse response =
                parkingService.getAvailability();

        assertThat(response.getTotalSpots()).isZero();
        assertThat(response.getTotalAvailable()).isZero();
        assertThat(response.getTotalOccupied()).isZero();
        assertThat(response.getOccupancyPercentage()).isZero();

        for (SpotSize size : SpotSize.values()) {

            assertThat(response.getTotalBySize())
                    .containsEntry(size.name(), 0L);

            assertThat(response.getAvailableBySize())
                    .containsEntry(size.name(), 0L);

            assertThat(response.getOccupiedBySize())
                    .containsEntry(size.name(), 0L);
        }
    }

}
