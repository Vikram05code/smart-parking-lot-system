package com.smartparking.controller;

import com.smartparking.dto.response.ApiResponse;
import com.smartparking.dto.response.TicketResponse;
import com.smartparking.enums.TicketStatus;
import com.smartparking.service.TicketService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springdoc.core.annotations.ParameterObject;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/tickets")
@RequiredArgsConstructor
@Tag(name = "Tickets", description = "Parking ticket history and details")
public class TicketController {

    private final TicketService ticketService;

    @Operation(summary = "Get all tickets (paginated)", description = "Returns all tickets ordered by entry time, newest first.")
    @GetMapping
    public ResponseEntity<ApiResponse<Page<TicketResponse>>> getAllTickets(
            @ParameterObject
            @PageableDefault(size = 20, sort = "entryTime", direction = Sort.Direction.DESC)
            Pageable pageable) {
        return ResponseEntity.ok(
                ApiResponse.success(ticketService.getAll(pageable), "Tickets fetched successfully"));
    }

    @Operation(summary = "Get a ticket by ticket number")
    @GetMapping("/{ticketNumber}")
    public ResponseEntity<ApiResponse<TicketResponse>> getTicket(
            @Parameter(description = "Ticket number", example = "TKT-20240101-000001")
            @PathVariable String ticketNumber) {
        return ResponseEntity.ok(
                ApiResponse.success(ticketService.getByTicketNumber(ticketNumber), "Ticket found"));
    }

    @Operation(summary = "Filter tickets by status")
    @GetMapping("/status/{status}")
    public ResponseEntity<ApiResponse<Page<TicketResponse>>> getByStatus(
            @Parameter(description = "Ticket status", example = "ACTIVE")
            @PathVariable TicketStatus status,
            @ParameterObject
            @PageableDefault(size = 20, sort = "entryTime", direction = Sort.Direction.DESC)
            Pageable pageable) {
        return ResponseEntity.ok(
                ApiResponse.success(ticketService.getByStatus(status, pageable),
                        "Tickets with status " + status + " fetched successfully"));
    }
}
