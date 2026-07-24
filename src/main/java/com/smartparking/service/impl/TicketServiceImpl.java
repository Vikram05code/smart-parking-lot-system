package com.smartparking.service.impl;

import com.smartparking.dto.response.TicketResponse;
import com.smartparking.entity.ParkingTicket;
import com.smartparking.enums.TicketStatus;
import com.smartparking.exception.TicketNotFoundException;
import com.smartparking.repository.ParkingTicketRepository;
import com.smartparking.service.TicketService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Slf4j
public class TicketServiceImpl implements TicketService {

    private final ParkingTicketRepository ticketRepository;

    @Override
    @Transactional(readOnly = true)
    public TicketResponse getByTicketNumber(String ticketNumber) {
        ParkingTicket ticket = ticketRepository.findByTicketNumber(ticketNumber)
                .orElseThrow(() -> new TicketNotFoundException(ticketNumber));
        return toResponse(ticket);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<TicketResponse> getAll(Pageable pageable) {
        return ticketRepository.findAllByOrderByEntryTimeDesc(pageable).map(this::toResponse);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<TicketResponse> getByStatus(TicketStatus status, Pageable pageable) {
        return ticketRepository.findByStatusOrderByEntryTimeDesc(status, pageable).map(this::toResponse);
    }

    private TicketResponse toResponse(ParkingTicket t) {
        return TicketResponse.builder()
                .id(t.getId())
                .ticketNumber(t.getTicketNumber())
                .licensePlate(t.getVehicle().getLicensePlate())
                .vehicleType(t.getVehicle().getVehicleType())
                .ownerName(t.getVehicle().getOwnerName())
                .floorNumber(t.getParkingSpot().getFloor().getFloorNumber())
                .spotNumber(t.getParkingSpot().getSpotNumber())
                .spotSize(t.getParkingSpot().getSpotSize().name())
                .entryTime(t.getEntryTime())
                .exitTime(t.getExitTime())
                .durationMinutes(t.getDurationMinutes())
                .fee(t.getFee())
                .status(t.getStatus())
                .build();
    }
}
