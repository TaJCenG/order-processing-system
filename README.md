# Event-Driven Order Processing System

A production‑style microservices system demonstrating event‑driven architecture, failure handling, idempotency, JWT authentication, and an Angular frontend with polling.

## Architecture Overview

- **Order Service** (Java 17, Spring Boot, port 8080) – REST API, JWT auth, Kafka producer/consumer, MySQL.
- **Payment Service** (port 8081) – consumes `order-events`, idempotent payment processing, retries + DLQ, circuit breaker (Resilience4j), publishes `payment-events`.
- **Notification Service** (port 8082) – consumes `payment-events`, logs notifications, stores in MySQL.
- **Kafka** (broker on 9092) – event bus: topics `order-events`, `payment-events`, retry and DLQ topics.
- **MySQL** – three separate databases: `order_db` (port 3309), `payment_db` (3307), `notification_db` (3308).
- **Angular** (port 4200) – Login, Create Order form, Dashboard with auto‑refresh polling (every 5s).

## Prerequisites

- Java 17, Maven, Docker Desktop, Node.js 18+, Angular CLI (`npm install -g @angular/cli`)

## Setup Instructions

### 1. Clone / Download the project

```bash
git clone <your-repo-url>
cd order-processing-system2. Start Kafka and MySQL using Docker Compose
bash
docker-compose up -d
This starts Zookeeper, Kafka, and three MySQL instances.

3. Build the backend
From the parent order-processing-system folder:

bash
mvn clean install
4. Run the microservices (from STS or terminals)
Order Service: mvn spring-boot:run in order-service/

Payment Service: same in payment-service/

Notification Service: same in notification-service/

Make sure all start without errors. Order Service runs on 8080, Payment on 8081, Notification on 8082.

5. Run the Angular frontend
Open a new terminal (outside STS) and:

bash
git clone <your-repo-url> # or if you have the frontend separately
cd order-processing-ui
npm install
ng serve --open
The browser opens http://localhost:4200.

6. Login
Username: admin

Password: admin123

7. Create an order
Use the form. For a successful payment, use an even amount not multiple of 100 (e.g., 150). For failure, use odd amount (e.g., 49.99). For timeout+DLQ, use amount 100 (multiple of 100).

8. Dashboard
Orders table auto‑refreshes every 5 seconds. You will see status change from PENDING to SUCCESS or FAILED.

Testing the APIs (Optional)
Import the provided Postman collection and test endpoints with JWT token.

Failure Handling Demonstrated
Idempotency: Duplicate transactionId returns same order, Payment Service checks unique key.

Retries & DLQ: Payment Service retries failed processing (e.g., timeout) 3 times, then sends to order-events-dlq.

Circuit Breaker: Resilience4j opens after repeated failures, fallback publishes FAILED event.

Eventual Consistency: Order status updated asynchronously via payment-events.