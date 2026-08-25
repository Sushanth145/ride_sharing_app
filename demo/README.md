# Ride-sharing Platform

A runnable Spring Boot modular-monolith foundation for a ride-sharing system. Modules are separated by controller, service, DTO, model, and exception packages so they can later be moved into independently deployable services.

## Run

```powershell
java -version # Java 21 required
mvn -s maven-settings.xml spring-boot:run
```

## Main API flow

1. `POST /api/v1/riders` — create a rider.
2. `POST /api/v1/drivers` — create a driver; then set `PUT /api/v1/drivers/{id}/location` and `PUT /api/v1/drivers/{id}/status` to `AVAILABLE`.
3. `POST /api/v1/rides` with an `Idempotency-Key` header creates a searching ride.
4. `POST /api/v1/rides/{rideId}/accept` with `{ "driverId": "..." }` atomically reserves the driver.
5. Start, complete, and retrieve the payment through the corresponding ride/payment endpoints.

Example ride request:

```json
{
  "riderId": "<rider-id>",
  "pickup": { "latitude": 17.3850, "longitude": 78.4867 },
  "drop": { "latitude": 17.4401, "longitude": 78.3489 }
}
```

The current implementation uses thread-safe in-memory stores for zero-setup execution. Interfaces isolate persistence, fare calculation, payment, and driver allocation; production adapters can replace these with PostgreSQL, Redis GEO/locks, Kafka, and an external payment provider without changing the HTTP layer.
