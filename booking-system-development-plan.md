# Booking System -- Development Plan

## ✅ Phase 1: Core Booking System (Completed)

### ✔ Application Setup

-   Spring Boot project created
-   Profile-based configuration (local / staging / prod)
-   Dockerized application
-   Health endpoint working

### ✔ Database (Local)

-   PostgreSQL installed locally (EDB)
-   `Seat` entity created
-   Optimistic locking using `@Version`
-   Hibernate auto table creation working
-   Manual seat insertion via SQL

### ✔ Booking API

-   Seat booking endpoint implemented
-   Proper "Seat not found", "Seat already exist" exception handling
-   Local testing successful

------------------------------------------------------------------------

## 🔜 Phase 1.5: Staging Deployment (Next Step)

### ⏳ To Do

-   Create PostgreSQL instance on Render (staging)
-   Configure environment variables
-   Deploy Dockerized app to Render
-   Verify booking API via public staging URL

------------------------------------------------------------------------

## 🔜 Phase 2: Production-Readiness Improvements

### ⏳ To Do

-   Implement global exception handling
-   Handle Optimistic Lock failure gracefully
-   Add GET /seats endpoint
-   Introduce Flyway for DB migrations
-   Add validation & improved response models

------------------------------------------------------------------------

## 🔜 Phase 3: Event-Driven Architecture

### ⏳ To Do

-   Integrate Kafka
-   Publish booking events
-   Add consumer for processing bookings
-   Implement retry & dead-letter queue handling

------------------------------------------------------------------------

## 🔜 Phase 4: CI/CD & DevOps

### ⏳ To Do

-   GitHub Actions pipeline
-   Enforce staging → production flow
-   Environment-based deployment rules
-   Production monitoring setup

------------------------------------------------------------------------

## 📌 Current Status

We have completed: - Core local booking functionality - Dockerization -
Profile setup - Database integration - Manual seat provisioning

Next Immediate Focus: 👉 Deploy staging DB on Render and validate full
remote flow.

### run local db -> psql -U neelchavan -d booking_db
### run springboot on local env -> SPRING_PROFILES_ACTIVE=local ./gradlew bootRun
