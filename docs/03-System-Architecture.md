# System Architecture

# Smart Parking Lot System

Version: 1.0

---

# Table of Contents

1. Overview
2. Architectural Goals
3. High-Level Architecture
4. Layered Architecture
5. Component Diagram
6. Request Flow
7. Deployment Architecture
8. Technology Stack
9. Design Decisions
10. Scalability
11. Security
12. Logging & Monitoring
13. Future Architecture

---

# 1. Overview

The Smart Parking Lot System is a backend RESTful application that manages vehicle parking operations for a multi-floor parking facility.

The system provides:

- Vehicle Check-In
- Parking Spot Allocation
- Parking Ticket Generation
- Parking Fee Calculation
- Vehicle Check-Out
- Real-Time Parking Availability

The application follows a layered architecture based on Spring Boot best practices, ensuring separation of concerns, maintainability, and scalability.

---

# 2. Architectural Goals

The architecture is designed to achieve the following objectives:

- High Cohesion
- Low Coupling
- Scalability
- Maintainability
- Testability
- Extensibility
- Thread Safety
- Clean Code

---

# 3. High-Level Architecture

```
                    +----------------------+
                    |      Client          |
                    | (Postman / Browser)  |
                    +----------+-----------+
                               |
                               |
                               v
                    +----------------------+
                    |   REST Controller    |
                    +----------+-----------+
                               |
                               |
                               v
                    +----------------------+
                    |    Service Layer     |
                    +----------+-----------+
                               |
          +--------------------+---------------------+
          |                                          |
          v                                          v
+----------------------+               +------------------------+
| Spot Allocation      |               | Fee Calculation        |
| Strategy             |               | Strategy               |
+-----------+----------+               +-----------+------------+
            |                                      |
            +-------------------+------------------+
                                |
                                v
                    +----------------------+
                    | Repository Layer     |
                    +----------+-----------+
                               |
                               v
                    +----------------------+
                    | PostgreSQL Database  |
                    +----------------------+
```

---

# 4. Layered Architecture

## Presentation Layer

Responsible for:

- Receiving HTTP requests
- Validating input
- Returning API responses
- Mapping DTOs

Components:

- ParkingController

---

## Service Layer

Contains business logic.

Responsibilities:

- Check-In
- Check-Out
- Spot Allocation
- Fee Calculation
- Transaction Management

Components:

- ParkingService
- FeeService
- SpotAllocationService

---

## Strategy Layer

Encapsulates interchangeable business rules.

Current Strategies:

- FeeCalculationStrategy

Future Strategies:

- SpotAllocationStrategy
- DynamicPricingStrategy
- ReservationStrategy

---

## Repository Layer

Responsible for database access.

Uses Spring Data JPA.

Repositories:

- VehicleRepository
- ParkingSpotRepository
- ParkingTicketRepository
- ParkingFloorRepository

---

## Database Layer

Stores:

- Vehicles
- Parking Tickets
- Parking Spots
- Parking Floors

---

# 5. Component Diagram

```
ParkingController
       |
       v
ParkingService
       |
       +----------------------+
       |                      |
       v                      v
SpotAllocationStrategy   FeeCalculationStrategy
       |                      |
       +----------+-----------+
                  |
                  v
Repository Layer
       |
       v
Database
```

---

# 6. Request Flow

## Vehicle Check-In

```
Client

↓

POST /checkin

↓

Controller

↓

ParkingService

↓

Validate Vehicle

↓

Find Available Spot

↓

Allocate Spot

↓

Generate Ticket

↓

Persist Data

↓

Return Ticket
```

---

## Vehicle Check-Out

```
Client

↓

POST /checkout

↓

Controller

↓

ParkingService

↓

Find Ticket

↓

Calculate Duration

↓

Calculate Fee

↓

Release Spot

↓

Update Ticket

↓

Return Receipt
```

---

# 7. Deployment Architecture

```
+----------------------+
|     Client           |
+----------+-----------+
           |
           |
           v
+----------------------+
| Spring Boot API      |
| (Embedded Tomcat)    |
+----------+-----------+
           |
           |
           v
+----------------------+
| PostgreSQL Database  |
+----------------------+
```

Future deployment can use:

- Docker
- Kubernetes
- AWS ECS
- Azure AKS

---

# 8. Technology Stack

| Layer | Technology |
|--------|------------|
| Language | Java 21 |
| Framework | Spring Boot |
| ORM | Spring Data JPA |
| Database | PostgreSQL |
| Migration | Flyway |
| Build Tool | Maven |
| API Docs | Swagger |
| Testing | JUnit 5 |
| Dependency Injection | Spring IoC |

---

# 9. Design Decisions

## Layered Architecture

Chosen to separate concerns and improve maintainability.

Benefits:

- Easier testing
- Loose coupling
- Better readability

---

## Strategy Pattern

Used for fee calculation.

Benefits:

- Easy to introduce new pricing rules
- Open/Closed Principle
- Runtime flexibility

Future:

- Spot Allocation Strategy
- Dynamic Pricing Strategy

---

## Factory Pattern

Used to create the appropriate fee calculation strategy.

Benefits:

- Removes conditional logic
- Simplifies object creation
- Improves extensibility

---

## DTO Pattern

Used to separate internal entities from external API models.

Benefits:

- Prevents exposing database entities
- Better API stability
- Flexible response models

---

## Global Exception Handling

Centralized exception handling using `@ControllerAdvice`.

Benefits:

- Consistent error responses
- Reduced code duplication
- Easier maintenance

---

# 10. Scalability

The architecture supports:

- Multiple parking floors
- Thousands of parking spots
- High concurrent traffic
- Horizontal scaling of application instances

Future enhancements:

- Redis for availability caching
- Kafka for event-driven processing
- WebSocket for live occupancy dashboards

---

# 11. Security

Current:

- Input validation
- Exception handling
- DTO isolation

Future:

- Spring Security
- JWT Authentication
- Role-Based Access Control (RBAC)
- API Rate Limiting
- Audit Logging

---

# 12. Logging & Monitoring

Logging:

- Request logging
- Exception logging
- Parking events
- Fee calculation events

Monitoring:

- Spring Boot Actuator
- Health checks
- Metrics
- Application logs

Future:

- Prometheus
- Grafana
- ELK Stack

---

# 13. Future Architecture

The current design intentionally supports future enhancements without major refactoring.

Potential additions:

- EV Charging Spot Management
- Online Reservation
- RFID / QR Code Entry
- Dynamic Pricing
- AI-Based Spot Recommendation
- Multi-City Parking Management
- Payment Gateway Integration
- Mobile Application
- Notification Service