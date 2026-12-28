# Services marketplace API

[![CI](https://github.com/mohsen-bernaoui/Micro_Service/actions/workflows/ci.yml/badge.svg)](https://github.com/mohsen-bernaoui/Micro_Service/actions/workflows/ci.yml)

A REST API for a marketplace of services: categories, offers, members and their subscriptions, orders,
reviews and complaints. Spring Boot 4, Java 21, MySQL, Flyway.

It started as team coursework in a microservices course at Esprit. My part was the category feature
(entity, service and REST controller), the Swagger setup, and fixes to reviews and subscriptions. I later
rebuilt the whole service on my own; the team's original work is in the commit history.

## Run it

```bash
docker compose up --build
```

Then open <http://localhost:8090/docs>. The demo data is invented.

<img src="docs/api.png" alt="The API endpoints in Swagger UI: catalogue, members, orders and complaints" width="100%">

## The rules it enforces

| Area | Rule |
| --- | --- |
| Orders | `PENDING` to `ACCEPTED` to `COMPLETED`; either of the first two can be `CANCELLED` |
| Prices | An order keeps the price of the day it was placed |
| Reviews | Only for a completed order, one per order, 1 to 5 stars; categories show the average |
| Subscriptions | Renewing early adds to the time left |
| Complaints | Move forward only, and can only point at the member's own order |
| Deleting | Nothing that is still referred to can be deleted |

Errors are [RFC 9457](https://www.rfc-editor.org/rfc/rfc9457) problem documents (400, 404, 409), and
simultaneous edits of an order or complaint are detected with a version column.

## Test

```bash
./mvnw verify    # needs Docker: the tests run against a real MySQL with Testcontainers
```

## What it does not do

There is no sign-in: the course version had none, and every endpoint is open. For authentication and a
split into services, see [freelance-marketplace](https://github.com/mohsen-bernaoui/freelance-marketplace).
