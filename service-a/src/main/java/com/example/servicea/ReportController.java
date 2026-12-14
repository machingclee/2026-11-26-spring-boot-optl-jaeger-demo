package com.example.servicea;

import java.util.Map;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api")
class ReportController {

    private final ReportService reportService;

    ReportController(ReportService reportService) {
        this.reportService = reportService;
    }

    @GetMapping("/reportA")
    String reportA() {
        return this.reportService.reportA();
    }

    @GetMapping("/reportB")
    Map<String, Object> reportB() {
        return this.reportService.reportB();
    }

    @GetMapping("/reportC")
    Map<String, Object> reportC() {
        return this.reportService.reportC();
    }

    @GetMapping("/reportOther")
    Map<String, Object> reportOther() {
        return this.reportService.reportOther();
    }

    @GetMapping("/allReports")
    Map<String, Object> allReports() {
        return this.reportService.allReports();
    }

    @GetMapping("/allReportsParallel")
    Map<String, Object> allReportsParallel() {
        return this.reportService.allReportsParallel();
    }

    @GetMapping("/thread")
    Map<String, Object> threadInfo() {
        Thread current = Thread.currentThread();
        return Map.of(
                "thread", current.toString(),
                "virtual", current.isVirtual());
    }
}
