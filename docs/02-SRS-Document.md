# Software Requirements Specification (SRS)

# Smart Parking Lot System

**Version:** 1.0

**Author:** Vikram Kumar

**Technology Stack:** Java 21, Spring Boot 3.x, PostgreSQL, Maven

---

# Revision History

| Version | Date | Description |
|----------|------|-------------|
| 1.0 | July 2026 | Initial Version |

---

# Table of Contents

1. Introduction
2. Overall Description
3. Functional Requirements
4. Non-Functional Requirements
5. Business Rules
6. Use Cases
7. System Constraints
8. Assumptions
9. External Interfaces
10. Acceptance Criteria

---

# 1. Introduction

## 1.1 Purpose

The Smart Parking Lot System is designed to automate vehicle parking operations in a multi-floor parking facility.

The system performs the following operations:

- Registers vehicle entry
- Allocates parking spots automatically
- Records parking duration
- Calculates parking fees
- Releases parking spots on exit
- Maintains live parking availability

The goal is to eliminate manual parking management and improve operational efficiency.

---

## 1.2 Scope

The application provides backend REST APIs for parking lot management.

The system supports:

- Multiple parking floors
- Multiple vehicle types
- Automatic parking allocation
- Fee calculation
- Parking ticket generation
- Real-time parking availability

The current version focuses only on backend services.

---

## 1.3 Intended Audience

This document is intended for:

- Software Developers
- Architects
- QA Engineers
- Technical Reviewers
- Project Managers

---

## 1.4 Definitions

| Term | Description |
|------|-------------|
| Parking Spot | Space assigned to a vehicle |
| Parking Ticket | Entry record generated during check-in |
| Check-In | Vehicle enters parking lot |
| Check-Out | Vehicle exits parking lot |
| Vehicle Type | Motorcycle, Car, Bus |

---

# 2. Overall Description

## 2.1 Product Perspective

The system works as a centralized parking management service.

```
Vehicle

↓

Check-In

↓

Spot Allocation

↓

Ticket Generation

↓

Parking

↓

Check-Out

↓

Fee Calculation

↓

Spot Released
```

---

## 2.2 Product Functions

The application supports:

- Vehicle registration
- Parking allocation
- Spot release
- Parking fee calculation
- Ticket management
- Live availability

---

## 2.3 User Types

### Parking Operator

- Registers vehicles
- Performs check-in
- Performs check-out

---

### Administrator

- Views parking status
- Monitors occupancy
- Configures parking fees
- Manages parking spots

---

# 3. Functional Requirements

## FR-1 Vehicle Check-In

### Description

The system shall allow vehicles to enter the parking lot.

### Preconditions

Vehicle number must be valid.

### Flow

- Receive vehicle details
- Validate request
- Find available spot
- Allocate parking spot
- Generate ticket
- Store ticket

### Output

Parking Ticket

---

## FR-2 Parking Spot Allocation

The system shall automatically allocate a parking spot based on:

- Vehicle Type
- Spot Availability

Priority:

- Bike → Bike Spot
- Car → Car Spot
- Bus → Large Spot

---

## FR-3 Vehicle Check-Out

The system shall:

- Locate parking ticket
- Calculate parking duration
- Calculate parking fee
- Release parking spot
- Update ticket

---

## FR-4 Parking Fee Calculation

Fee depends on:

- Vehicle Type
- Parking Duration

Example:

| Vehicle | Hourly Fee |
|----------|------------|
| Bike | ₹20 |
| Car | ₹40 |
| Bus | ₹80 |

---

## FR-5 Live Availability

The system shall update parking availability immediately after:

- Vehicle Entry
- Vehicle Exit

---

# 4. Non-Functional Requirements

## Performance

- Spot allocation should complete in under 500 ms.
- APIs should respond within 1 second under normal load.

---

## Scalability

The system should support:

- Multiple parking floors
- Thousands of parking spots
- Concurrent vehicle requests

---

## Availability

System uptime should exceed 99%.

---

## Reliability

Parking data must remain consistent even if failures occur during check-in or check-out.

---

## Security

- Validate all incoming requests.
- Protect APIs from invalid input.
- Prevent duplicate active tickets for the same vehicle.

---

## Maintainability

The application should follow:

- SOLID Principles
- Layered Architecture
- Design Patterns

---

# 5. Business Rules

BR-1

A vehicle cannot have more than one active parking ticket.

---

BR-2

A parking spot can accommodate only one vehicle at a time.

---

BR-3

A parking spot becomes available immediately after successful check-out.

---

BR-4

Parking fees are calculated based on the total parking duration.

---

BR-5

Vehicles must be assigned only compatible parking spots.

---

# 6. Use Cases

## UC-1 Vehicle Check-In

Actor

Parking Operator

Precondition

Vehicle arrives.

Main Flow

1. Enter vehicle details.
2. System validates request.
3. Allocate parking spot.
4. Generate ticket.
5. Save ticket.
6. Return ticket.

Postcondition

Vehicle successfully parked.

---

## UC-2 Vehicle Check-Out

Actor

Parking Operator

Main Flow

1. Enter ticket ID.
2. System retrieves ticket.
3. Calculate parking duration.
4. Calculate fee.
5. Release parking spot.
6. Close ticket.

Postcondition

Vehicle exits successfully.

---

# 7. System Constraints

- Java 21
- Spring Boot
- PostgreSQL
- REST APIs only
- Flyway for database migration
- Maven build system

---

# 8. Assumptions

- Vehicle details are entered correctly.
- Parking spots are preconfigured.
- Parking fee configuration exists.
- System clock is accurate.

---

# 9. External Interfaces

## REST API

```
POST /api/v1/checkin

POST /api/v1/checkout/{ticketId}

GET /api/v1/availability
```

---

## Database

PostgreSQL

---

## Swagger

```
/swagger-ui/index.html
```

---

# 10. Acceptance Criteria

The system shall be considered complete when:

- Vehicle check-in works successfully.
- Vehicle check-out works successfully.
- Parking fees are calculated correctly.
- Parking spots are allocated automatically.
- Parking availability updates in real time.
- Invalid requests return meaningful error messages.
- Unit tests pass successfully.
- API documentation is available.