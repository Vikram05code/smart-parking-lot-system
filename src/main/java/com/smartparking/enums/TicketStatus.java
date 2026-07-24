package com.smartparking.enums;

/**
 * Lifecycle status of a parking ticket.
 */
public enum TicketStatus {
    /** Vehicle is currently parked; exit time and fee are not yet set */
    ACTIVE,
    /** Vehicle has exited; fee has been calculated and recorded */
    COMPLETED,
    /** Ticket was voided (administrative cancellation) */
    CANCELLED
}
