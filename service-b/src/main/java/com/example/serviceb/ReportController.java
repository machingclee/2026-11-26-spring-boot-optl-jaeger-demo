package com.example.serviceb;

import java.util.Map;

import io.micrometer.observation.Observation;
import io.micrometer.observation.ObservationRegistry;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
class ReportController {

    private final ObservationRegistry registry;

    ReportController(ObservationRegistry registry) {
        this.registry = registry;
    }

    @GetMapping("/api/reportOther")
    Map<String, Object> reportOther() {
        Observation observation = Observation.createNotStarted("report.other.handle", this.registry);
        return observation.observe(() -> {
            try {
                Thread.sleep(200);
            }
            catch (InterruptedException ex) {
                Thread.currentThread().interrupt();
            }
            return Map.of("other", "context");
        });
    }
}
