# Spring Boot 4 Distributed Tracing Demo

Two Spring Boot 4.2 services that report one trace to Jaeger through the official
`spring-boot-starter-opentelemetry` starter. This is the project from the article
`src/mds/articles/tech/676-trace-spring-boot-4-services-with-the-opentelemetry-starter.md`
in the blog repository.

The code here is exactly the code that was built and run during verification: one
trace, 11 spans, `report.a` in ERROR state, and service B joined to the same trace.

## What Is Inside

```text
spring-boot-4-tracing-demo/
├── docker-compose.yml          Jaeger all-in-one with the OTLP receiver
├── service-a/                  four report endpoints, calls service B
│   ├── pom.xml
│   └── src/main/
│       ├── java/com/example/servicea/
│       │   ├── ReportController.java
│       │   ├── ReportNotFoundException.java
│       │   ├── ReportService.java
│       │   ├── RestClientConfig.java
│       │   └── ServiceAApplication.java
│       └── resources/application.yaml
└── service-b/                  one endpoint with its own span
    ├── pom.xml
    └── src/main/
        ├── java/com/example/serviceb/
        │   ├── ReportController.java
        │   └── ServiceBApplication.java
        └── resources/application.yaml
```

## Requirements

- JDK 21 or later (Spring Boot 4.2 needs at least JDK 17).
- Maven 3.6.3 or later.
- Docker, for Jaeger.

## Run It

Start Jaeger first. The compose file maps the UI on 16686 and OTLP HTTP on 4318.

```bash
docker compose up -d
```

Build and start service B in one terminal.

```bash
cd service-b
mvn -q -DskipTests package
java -jar target/service-b-0.0.1-SNAPSHOT.jar
```

Build and start service A in a second terminal.

```bash
cd service-a
mvn -q -DskipTests package
java -jar target/service-a-0.0.1-SNAPSHOT.jar
```

Send the requests from a third terminal.

```bash
curl http://localhost:8080/api/reportA
curl http://localhost:8080/api/reportB
curl http://localhost:8080/api/reportC
curl http://localhost:8080/api/allReports
```

Open <http://localhost:16686>, choose `service-a`, and press Find Traces. The exporter
batches spans, so a trace shows up a few seconds after the request.

## Endpoints

| Endpoint | Behavior |
| --- | --- |
| `GET /api/reportA` | Sleeps 500 ms, records the `report.missing` event, throws, returns HTTP 500 |
| `GET /api/reportB` | Sleeps 100 ms, then two child spans of 50 ms each |
| `GET /api/reportC` | Sleeps 2 seconds, the slow branch |
| `GET /api/allReports` | Runs all four reports in order and returns a JSON map |
| `GET /api/reportOther` | Service B only, sleeps 200 ms inside `report.other.handle` |

## What To Look For In The Trace

- The root span is `http get /api/allReports`, around 3 seconds.
- `report.c` takes 2 seconds and dominates the timeline.
- `report.a` has status ERROR and two events: the exception and `report.missing`.
- `report.other` reaches service B through the `http get` client span, and the server
  span in service B carries the same trace id.

## Configuration Notes

These are the settings that matter, and the pitfalls behind them.

- `management.opentelemetry.tracing.export.otlp.endpoint` must be the full signal URL,
  `http://localhost:4318/v1/traces`. The OTel HTTP exporter does not append the path.
  A bare `http://localhost:4318` sends spans to `/` and Jaeger drops them.
- `management.tracing.sampling.probability` is `1.0` here. Boot samples 10% by default,
  which makes a demo look broken.
- `management.otlp.metrics.export.enabled` is `false`. The starter also brings
  `micrometer-registry-otlp`, and Jaeger stores traces only.
- The `RestClient` comes from the auto-configured `RestClient.Builder`. A client built
  with `RestClient.create()` sends no `traceparent` header, and service B would start a
  second trace.

## Experiment Ideas

- Set the endpoint to `http://localhost:4318` and watch the trace disappear.
- Remove `probability: 1.0` and refresh a few times to see the 10% sample rate.
- Replace `allReports` with the `openScope` version from the article and watch the root
  span drop from about 3 seconds to about 2 seconds.
# 2026-11-26-spring-boot-optl-jaeger-demo
