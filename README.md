# Trade Settlement Tracker

A small portfolio project for tracking trades as they move toward settlement — built one layer at a time.

This project starts tiny on purpose. Each step adds one thing, gets committed, and only then does the next layer go on. No employer code or data is used here; all trades are made-up examples.

## Current status

Planning / v0 not built yet. The first version will be deliberately small:

- A Java + Spring Boot skeleton
- A `Trade` model kept in memory (no database yet)
- `POST /trades` to add a trade
- `GET /trades` to list trades

## Roadmap

- [ ] v0: Spring Boot skeleton, in-memory trades, `POST /trades` + `GET /trades`
- [ ] Update settlement status: `PENDING` -> `SETTLED` / `FAILED`
- [ ] Validation and proper error handling
- [ ] Tests
- [ ] MongoDB persistence
- [ ] Fail reasons, search, and filtering
- [ ] GitHub Actions CI
- [ ] Docker
- [ ] A Kafka event when a trade fails
- [ ] A simple dashboard

## Why this project

I work with trade and settlement flows professionally, and I want a public place to practice the surrounding engineering — APIs, persistence, messaging, testing, and CI — in small, finished steps instead of one giant build.

## Tech (planned, added gradually)

Java, Spring Boot, MongoDB, Kafka, Docker, GitHub Actions
