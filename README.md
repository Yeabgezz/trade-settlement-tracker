# Trade Settlement Tracker

A small personal learning project in Java + Spring Boot: record made-up
example trades and track whether they settled or failed, and why.

**Example data only.** No real trades, and no code or data from any
employer — everything here is invented for learning.

## Run it

Requires Java 21.

```bash
./mvnw spring-boot:run
```

## Try it

```bash
# Add an example trade (starts PENDING)
curl -X POST localhost:8080/trades -H 'Content-Type: application/json' \
  -d '{"symbol":"EXMPL","side":"BUY","quantity":10,"price":25.50}'

# List trades
curl localhost:8080/trades

# Mark one settled, or failed with a reason
curl -X PUT localhost:8080/trades/<id>/status -H 'Content-Type: application/json' \
  -d '{"status":"SETTLED"}'
curl -X PUT localhost:8080/trades/<id>/status -H 'Content-Type: application/json' \
  -d '{"status":"FAILED","failReason":"Example: shares not delivered"}'
```

## Roadmap (one small slice at a time)

- [x] v0: in-memory trades, POST/GET /trades
- [x] Status updates: PENDING → SETTLED / FAILED with a reason
- [x] Validation and error handling
- [ ] MongoDB persistence
- [x] Search/filter by status and symbol
- [ ] GitHub Actions CI
- [ ] Docker
- [ ] Kafka event when a trade fails
