# Spring Boot 4 OpenTelemetry & Jaeger Demo — Step 1: Plain Monolith

A plain Spring Boot 4.2 + Java 25 monolith with virtual threads enabled and dummy report endpoints. No OpenTelemetry and no Docker yet.

## Branch Progression

1. **`step-1-monolith-plain`** *(this branch)* — Plain Spring Boot 4.2 + Java 25 monolith with virtual threads (`spring.threads.virtual.enabled: true`) and dummy report endpoints.
2. **`step-2-monolith-otel-jaeger`** — Add Jaeger (`docker-compose.yml`) and `spring-boot-starter-opentelemetry` for zero-code HTTP server tracing.
3. **`step-3-monolith-custom-spans`** — Add custom Micrometer `Observation` spans, events, error recording, and virtual-thread parallel fan-out with context propagation.
4. **`step-4-distributed-two-services`** *(and `main`)* — Extract `reportOther` into `service-b` and trace a single request across two Spring Boot services via W3C `traceparent`.

## Run It

```bash
cd service-a
mvn -q -DskipTests package
java -jar target/service-a-0.0.1-SNAPSHOT.jar
```

Test the endpoints:

```bash
curl http://localhost:8080/api/thread
curl http://localhost:8080/api/reportA
curl http://localhost:8080/api/reportB
curl http://localhost:8080/api/reportC
curl http://localhost:8080/api/reportOther
curl http://localhost:8080/api/allReports
```
