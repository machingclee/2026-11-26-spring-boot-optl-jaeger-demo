# Spring Boot 4 OpenTelemetry & Jaeger Demo — Step 2: Monolith + OpenTelemetry + Jaeger

Adds Jaeger (`docker-compose.yml`) and `spring-boot-starter-opentelemetry` to the monolith. No Java code changes yet — every HTTP request is traced automatically and exported to Jaeger over OTLP/HTTP.

## Branch Progression

1. **`step-1-monolith-plain`** — Plain Spring Boot 4.2 + Java 25 monolith with virtual threads and dummy report endpoints.
2. **`step-2-monolith-otel-jaeger`** *(this branch)* — Add Jaeger (`docker-compose.yml`) and `spring-boot-starter-opentelemetry` for zero-code HTTP server tracing.
3. **`step-3-monolith-custom-spans`** — Add custom Micrometer `Observation` spans, events, error recording, and virtual-thread parallel fan-out with context propagation.
4. **`step-4-distributed-two-services`** *(and `main`)* — Extract `reportOther` into `service-b` and trace a single request across two Spring Boot services via W3C `traceparent`.

## Run It

Start Jaeger first:

```bash
docker compose up -d
```

Build and run `service-a`:

```bash
cd service-a
mvn -q -DskipTests package
java -jar target/service-a-0.0.1-SNAPSHOT.jar
```

Call the endpoints and inspect `http://localhost:16686` (choose `service-a` → Find Traces):

```bash
curl http://localhost:8080/api/reportA
curl http://localhost:8080/api/reportB
curl http://localhost:8080/api/reportC
curl http://localhost:8080/api/allReports
```

Each request produces one root HTTP server span (`http get /api/...`). You can see the total duration (e.g. ~3 s for `/api/allReports`), but not yet which internal method spent the time — that is what Step 3 adds.
