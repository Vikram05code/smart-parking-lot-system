# 🚗 Smart Parking Lot System

A production-ready backend application built using **Java 21**, **Spring Boot**, and **PostgreSQL** to automate parking management in multi-floor parking lots.

The application allocates parking spots intelligently, tracks vehicle entry and exit, calculates parking fees based on vehicle type and duration, and maintains real-time parking availability.

---

# Features

- Vehicle Check-In
- Vehicle Check-Out
- Automatic Parking Spot Allocation
- Multi-floor Parking Support
- Vehicle Type Based Allocation
- Parking Fee Calculation
- Real-time Availability Tracking
- REST APIs
- Global Exception Handling
- Input Validation
- Swagger API Documentation
- Flyway Database Migration
- Strategy Pattern for Fee Calculation
- Factory Pattern Implementation
- JUnit Testing

---

# Tech Stack

| Technology | Version |
|------------|----------|
| Java | 21 |
| Spring Boot | 3.x |
| Spring Data JPA | Latest |
| PostgreSQL | 16+ |
| Maven | Latest |
| Flyway | Latest |
| Lombok | Latest |
| Swagger OpenAPI | Latest |
| JUnit 5 | Latest |
| Mockito | Latest |

---

# System Architecture

```
                Client
                   │
                   ▼
          REST Controller
                   │
                   ▼
            Service Layer
        ┌──────────┴──────────┐
        ▼                     ▼
 Spot Allocation        Fee Strategy
        │                     │
        └──────────┬──────────┘
                   ▼
            Repository Layer
                   │
                   ▼
             PostgreSQL
```

---

# Project Structure

```
smart-parking-lot
│
├── controller
├── service
├── repository
├── entity
├── dto
├── config
├── exception
├── strategy
├── factory
├── util
├── docs
└── test
```

---

# Supported Vehicle Types

| Vehicle | Parking Spot |
|----------|--------------|
| Motorcycle | Bike Spot |
| Car | Car Spot |
| Bus | Large Spot |

---

# Parking Flow

## Vehicle Entry

```
Vehicle Arrives

↓

Vehicle Validation

↓

Find Available Spot

↓

Allocate Spot

↓

Generate Ticket

↓

Save Ticket

↓

Return Ticket
```

---

## Vehicle Exit

```
Vehicle Leaves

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

# Design Patterns Used

- Strategy Pattern
- Factory Pattern
- Builder Pattern
- Repository Pattern
- Dependency Injection

---

# Database

Main Tables

- Vehicle
- Parking Spot
- Parking Ticket
- Parking Floor

---

# REST APIs

| Method | Endpoint |
|----------|----------------------|
| POST | /api/v1/checkin |
| POST | /api/v1/checkout/{ticketId} |
| GET | /api/v1/availability |

---

# Running the Project

Clone repository

```bash
git clone https://github.com/<your-username>/smart-parking-lot.git
```

Start PostgreSQL

```bash
docker compose up -d postgres
```

Run application

```bash
mvn spring-boot:run
```

---

# Swagger

```
http://localhost:8080/swagger-ui/index.html
```

---

# Testing

```bash
mvn test
```

---

# Future Enhancements

- Redis Cache
- Kafka Event Streaming
- QR Code Entry
- RFID Integration
- Reservation System
- EV Charging Support
- Dynamic Pricing
- AI Parking Prediction
- WebSocket Live Dashboard

---

# Documentation

Detailed documents are available in the `docs/` directory.

- Software Requirement Specification
- Low Level Design
- Database Design
- API Documentation
- Test Cases
- Deployment Guide

---

# License

This project is intended for educational purposes and backend system design practice.