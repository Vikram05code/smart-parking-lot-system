package com.smartparking.service;

import com.smartparking.dto.response.TicketResponse;
import com.smartparking.enums.TicketStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

/**
 * Read-only queries on parking tickets.
 */
public interface TicketService {

    TicketResponse getByTicketNumber(String ticketNumber);

    Page<TicketResponse> getAll(Pageable pageable);

    Page<TicketResponse> getByStatus(TicketStatus status, Pageable pageable);
}
