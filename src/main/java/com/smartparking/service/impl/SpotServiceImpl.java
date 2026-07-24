package com.smartparking.service.impl;

import com.smartparking.dto.response.ParkingSpotResponse;
import com.smartparking.entity.ParkingSpot;
import com.smartparking.enums.SpotStatus;
import com.smartparking.repository.ParkingFloorRepository;
import com.smartparking.repository.ParkingSpotRepository;
import com.smartparking.service.SpotService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class SpotServiceImpl implements SpotService {

    private final ParkingSpotRepository spotRepository;
    private final ParkingFloorRepository floorRepository;

    @Override
    @Transactional(readOnly = true)
    public Page<ParkingSpotResponse> getAllSpots(Pageable pageable) {
        return spotRepository.findAll(pageable).map(this::toResponse);
    }

    @Override
    @Transactional(readOnly = true)
    public List<ParkingSpotResponse> getSpotsByFloor(int floorNumber) {
        return floorRepository.findAll().stream()
                .filter(f -> f.getFloorNumber() == floorNumber)
                .findFirst()
                .map(floor -> spotRepository.findByFloorIdOrderBySpotNumberAsc(floor.getId())
                        .stream().map(this::toResponse).collect(Collectors.toList()))
                .orElse(List.of());
    }

    @Override
    @Transactional(readOnly = true)
    public List<ParkingSpotResponse> getSpotsByStatus(SpotStatus status) {
        return spotRepository.findAll().stream()
                .filter(s -> s.getStatus() == status)
                .map(this::toResponse)
                .collect(Collectors.toList());
    }

    private ParkingSpotResponse toResponse(ParkingSpot s) {
        return ParkingSpotResponse.builder()
                .id(s.getId())
                .spotNumber(s.getSpotNumber())
                .spotSize(s.getSpotSize())
                .status(s.getStatus())
                .floorNumber(s.getFloor().getFloorNumber())
                .floorLabel(s.getFloor().getFloorLabel())
                .build();
    }
}
