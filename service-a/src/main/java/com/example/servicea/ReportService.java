package com.example.servicea;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.function.Supplier;

import io.micrometer.observation.Observation;
import io.micrometer.observation.ObservationRegistry;

import org.springframework.core.ParameterizedTypeReference;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;

@Service
public class ReportService {

    private final ObservationRegistry registry;

    private final RestClient reportClient;

    ReportService(ObservationRegistry registry, RestClient reportClient) {
        this.registry = registry;
        this.reportClient = reportClient;
    }

    public String reportA() {
        Observation observation = Observation.createNotStarted("report.a", this.registry)
                .lowCardinalityKeyValue("report", "A");
        return observation.observe(() -> {
            sleep(500);
            observation.event(Observation.Event.of("report.missing", "Report A not found"));
            throw new ReportNotFoundException("Report A not found");
        });
    }

    public Map<String, Object> reportB() {
        Observation observation = Observation.createNotStarted("report.b", this.registry)
                .lowCardinalityKeyValue("report", "B");
        return observation.observe(() -> {
            sleep(100);
            walk("report.b.1");
            walk("report.b.2");
            return Map.of("b", "context");
        });
    }

    public Map<String, Object> reportC() {
        Observation observation = Observation.createNotStarted("report.c", this.registry)
                .lowCardinalityKeyValue("report", "C");
        return observation.observe(() -> {
            sleep(2000);
            return Map.of("c", "context");
        });
    }

    public Map<String, Object> reportOther() {
        Observation observation = Observation.createNotStarted("report.other", this.registry)
                .lowCardinalityKeyValue("report", "Other");
        return observation.observe(() -> this.reportClient.get()
                .uri("/api/reportOther")
                .retrieve()
                .body(new ParameterizedTypeReference<Map<String, Object>>() {
                }));
    }

    public Map<String, Object> allReports() {
        Observation observation = Observation.createNotStarted("report.all", this.registry);
        return observation.observe(() -> {
            Map<String, Object> result = new LinkedHashMap<>();
            result.put("A", runSafely(this::reportA));
            result.put("B", runSafely(this::reportB));
            result.put("C", runSafely(this::reportC));
            result.put("Other", runSafely(this::reportOther));
            return result;
        });
    }

    public Map<String, Object> allReportsParallel() {
        Observation parent = Observation.createNotStarted("report.all.parallel", this.registry).start();
        try (ExecutorService executor = Executors.newVirtualThreadPerTaskExecutor()) {
            CompletableFuture<Object> futureA = CompletableFuture.supplyAsync(
                    () -> inScope(parent, () -> runSafely(this::reportA)), executor);
            CompletableFuture<Object> futureB = CompletableFuture.supplyAsync(
                    () -> inScope(parent, () -> runSafely(this::reportB)), executor);
            CompletableFuture<Object> futureC = CompletableFuture.supplyAsync(
                    () -> inScope(parent, () -> runSafely(this::reportC)), executor);
            CompletableFuture<Object> futureOther = CompletableFuture.supplyAsync(
                    () -> inScope(parent, () -> runSafely(this::reportOther)), executor);

            Map<String, Object> result = new LinkedHashMap<>();
            result.put("A", futureA.join());
            result.put("B", futureB.join());
            result.put("C", futureC.join());
            result.put("Other", futureOther.join());
            return result;
        }
        finally {
            parent.stop();
        }
    }

    private void walk(String name) {
        Observation.createNotStarted(name, this.registry).observe(() -> sleep(50));
    }

    private Object inScope(Observation parent, Supplier<?> supplier) {
        try (Observation.Scope scope = parent.openScope()) {
            return supplier.get();
        }
    }

    private Object runSafely(Supplier<?> supplier) {
        try {
            return supplier.get();
        }
        catch (RuntimeException ex) {
            return Map.of("error", ex.getMessage());
        }
    }

    private static void sleep(long millis) {
        try {
            Thread.sleep(millis);
        }
        catch (InterruptedException ex) {
            Thread.currentThread().interrupt();
        }
    }
}
