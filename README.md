# Spring Boot 4 OpenTelemetry & Jaeger Demo — Step 3: Monolith + Custom Spans & Virtual Threads

Still a single Spring Boot monolith (`service-a`), now instrumented with custom Micrometer `Observation` spans, tags, events, error recording, nested child spans, and Java 25 virtual-thread parallel fan-out.

## Branch Progression

1. **`step-1-monolith-plain`** — Plain Spring Boot 4.2 + Java 25 monolith with virtual threads and dummy report endpoints.
2. **`step-2-monolith-otel-jaeger`** — Add Jaeger (`docker-compose.yml`) and `spring-boot-starter-opentelemetry` for zero-code HTTP server tracing.
3. **`step-3-monolith-custom-spans`** *(this branch)* — Add custom Micrometer `Observation` spans, events, error recording, and virtual-thread parallel fan-out with context propagation.
4. **`step-4-distributed-two-services`** *(and `main`)* — Extract `reportOther` into `service-b` and trace a single request across two Spring Boot services via W3C `traceparent`.

## Run It

Make sure Jaeger is running:

```bash
docker compose up -d
```

Build and run `service-a`:

```bash
cd service-a
mvn -q -DskipTests package
java -jar target/service-a-0.0.1-SNAPSHOT.jar
```

Compare sequential vs. virtual-thread parallel traces in Jaeger (`http://localhost:16686`):

```bash
curl http://localhost:8080/api/allReports
curl http://localhost:8080/api/allReportsParallel
```

- `/api/allReports` produces 9 spans inside `service-a` and lasts ~3 s.
- `/api/allReportsParallel` fans out across Java 25 virtual threads with `parent.openScope()` and drops total latency to ~2 s while keeping all 9 spans in one trace.
