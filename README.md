# Hotel Booking Management - Spring Boot

Production-style example for a hotel booking system with:

- hotel search by city
- available room search by date range
- transactional booking creation
- booking cancellation
- Prometheus metrics
- unit tests, JPA tests, integration tests
- k6 performance checks

## Stack

- Java 21
- Spring Boot 3
- Spring Web / JPA / Validation / Actuator
- PostgreSQL
- Micrometer + Prometheus
- JUnit 5 + Mockito + MockMvc + Testcontainers

## Run locally

```bash
docker compose up -d
./mvnw spring-boot:run
```

Or with system Maven:

```bash
mvn spring-boot:run
```

## Run tests

```bash
mvn test
```

## Endpoints

### Search hotels

```bash
curl "http://localhost:8080/api/hotels/search?city=Goa&checkIn=2026-04-10&checkOut=2026-04-12&guests=2"
```

### Available rooms

```bash
curl "http://localhost:8080/api/hotels/1/rooms/available?checkIn=2026-04-10&checkOut=2026-04-12&guests=2"
```

### Create booking

```bash
curl -X POST "http://localhost:8080/api/bookings" \
  -H "Content-Type: application/json" \
  -d '{
    "roomId": 101,
    "guestName": "Kiddo",
    "guestEmail": "kiddo@example.com",
    "checkIn": "2026-04-10",
    "checkOut": "2026-04-12",
    "guests": 2
  }'
```

### Get booking

```bash
curl "http://localhost:8080/api/bookings/1"
```

### Cancel booking

```bash
curl -X POST "http://localhost:8080/api/bookings/1/cancel"
```

## Metrics

```bash
curl http://localhost:8080/actuator/prometheus
```

## Performance test

```bash
k6 run perf/hotel-booking.js
```

## Notes

Double-booking is prevented by:

1. locking the selected room row in the booking transaction
2. rechecking overlap inside the same transaction before insert

This is a strong starting point before adding auth, payments, Redis cache, Flyway, outbox events, or notifications.
