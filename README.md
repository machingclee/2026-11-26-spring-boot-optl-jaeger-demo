# Spring Boot 4 OpenTelemetry & Jaeger Demo

A step-by-step walkthrough of OpenTelemetry tracing in Spring Boot 4.2 + Java 25 (with virtual threads enabled) and Jaeger, organized into four incremental Git branches — starting from a plain monolith and ending with two distributed services.

## Branch Progression

Check out any branch to study one layer at a time, or diff consecutive branches to see the exact changes added at each step:

| Branch | Focus | Services |
| --- | --- | --- |
| `step-1-monolith-plain` | Plain Spring Boot 4.2 + Java 25 monolith with virtual threads and dummy report endpoints | `service-a` |
| `step-2-monolith-otel-jaeger` | Add Jaeger (`docker-compose.yml`) and `spring-boot-starter-opentelemetry` (zero Java changes) | `service-a` + Jaeger |
| `step-3-monolith-custom-spans` | Add custom Micrometer `Observation` spans, events, error status, and virtual-thread parallel fan-out | `service-a` + Jaeger |
| `step-4-distributed-two-services` *(and `main`)* | Extract `reportOther` into `service-b` and propagate `traceparent` via `RestClient.Builder` | `service-a` + `service-b` + Jaeger |

```bash
git diff step-1-monolith-plain..step-2-monolith-otel-jaeger
git diff step-2-monolith-otel-jaeger..step-3-monolith-custom-spans
git diff step-3-monolith-custom-spans..step-4-distributed-two-services
```

## Requirements

- JDK 25 (Spring Boot 4.2 runs on JDK 17+, this demo targets Java 25 with virtual threads enabled).
- Maven 3.9+.
- Docker, for Jaeger.

## Run It

Start Jaeger first. The compose file exposes the UI on `16686` and OTLP/HTTP on `4318`.

```bash
docker compose up -d
```

Build and start `service-b` in one terminal:

```bash
cd service-b
mvn -q -DskipTests package
java -jar target/service-b-0.0.1-SNAPSHOT.jar
```

Build and start `service-a` in a second terminal:

```bash
cd service-a
mvn -q -DskipTests package
java -jar target/service-a-0.0.1-SNAPSHOT.jar
```

Call the endpoints from a third terminal:

```bash
curl http://localhost:8080/api/thread
curl http://localhost:8080/api/reportA
curl http://localhost:8080/api/reportB
curl http://localhost:8080/api/reportC
curl http://localhost:8080/api/reportOther
curl http://localhost:8080/api/allReports
curl http://localhost:8080/api/allReportsParallel
```

Open <http://localhost:16686>, choose `service-a`, and click **Find Traces**.

## Endpoints

| Endpoint | Service | Behavior |
| --- | --- | --- |
| `GET /api/thread` | `service-a` | Shows the current thread name and confirms virtual threads are active |
| `GET /api/reportA` | `service-a` | Sleeps 500 ms, records `report.missing` event, throws `ReportNotFoundException` (HTTP 500) |
| `GET /api/reportB` | `service-a` | Sleeps 100 ms, then two child spans (`report.b.1`, `report.b.2`) of 50 ms each |
| `GET /api/reportC` | `service-a` | Sleeps 2000 ms (the slow branch) |
| `GET /api/reportOther` | `service-a` → `service-b` | Calls `service-b /api/reportOther` via instrumented `RestClient` |
| `GET /api/allReports` | `service-a` → `service-b` | Runs all four reports sequentially (~3 s, 11 spans across 2 services) |
| `GET /api/allReportsParallel` | `service-a` → `service-b` | Runs all four reports concurrently on Java 25 virtual threads with `parent.openScope()` (~2 s, 11 spans across 2 services) |
| `GET /api/reportOther` | `service-b` | Sleeps 200 ms inside `report.other.handle` |

## Configuration Notes

- `management.opentelemetry.tracing.export.otlp.endpoint` must include the full signal path (`http://localhost:4318/v1/traces`). A bare `http://localhost:4318` sends spans to `/` and Jaeger drops them.
- `management.tracing.sampling.probability` is `1.0` for the demo (Spring Boot defaults to `0.1`).
- `management.otlp.metrics.export.enabled` is `false` because Jaeger stores traces only.
- `RestClient` is built from Spring Boot's auto-configured `RestClient.Builder` so W3C `traceparent` is written automatically.
