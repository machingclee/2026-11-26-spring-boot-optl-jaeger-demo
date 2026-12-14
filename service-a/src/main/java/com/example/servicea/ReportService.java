package com.example.servicea;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.function.Supplier;

import org.springframework.stereotype.Service;

@Service
public class ReportService {

    public String reportA() {
        sleep(500);
        throw new ReportNotFoundException("Report A not found");
    }

    public Map<String, Object> reportB() {
        sleep(100);
        walk("report.b.1");
        walk("report.b.2");
        return Map.of("b", "context");
    }

    public Map<String, Object> reportC() {
        sleep(2000);
        return Map.of("c", "context");
    }

    public Map<String, Object> reportOther() {
        sleep(200);
        return Map.of("other", "context");
    }

    public Map<String, Object> allReports() {
        Map<String, Object> result = new LinkedHashMap<>();
        result.put("A", runSafely(this::reportA));
        result.put("B", runSafely(this::reportB));
        result.put("C", runSafely(this::reportC));
        result.put("Other", runSafely(this::reportOther));
        return result;
    }

    private void walk(String name) {
        sleep(50);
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
