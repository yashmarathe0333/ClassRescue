package com.classrescue.controller;

import com.classrescue.dto.AnalyzeRequest;
import com.classrescue.dto.AnalyzeResponse;
import com.classrescue.dto.ResolveRequest;
import com.classrescue.dto.ResolveResponse;
import com.classrescue.model.DisruptionRecord;
import com.classrescue.service.DisruptionAnalysisService;
import com.classrescue.service.DisruptionHistoryService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/disruptions")
public class DisruptionController {

    private final DisruptionAnalysisService analysisService;
    private final DisruptionHistoryService historyService;

    public DisruptionController(DisruptionAnalysisService analysisService,
                                DisruptionHistoryService historyService) {
        this.analysisService = analysisService;
        this.historyService = historyService;
    }

    @PostMapping("/analyze")
    public AnalyzeResponse analyze(@Valid @RequestBody AnalyzeRequest request) {
        return analysisService.analyze(request.getMessage());
    }

    @PostMapping("/resolve")
    public ResolveResponse resolve(@Valid @RequestBody ResolveRequest request) {
        return analysisService.resolve(request.getMessage());
    }

    @GetMapping("/history")
    public List<DisruptionRecord> history() {
        return historyService.getAll();
    }

    @GetMapping("/{id}")
    public DisruptionRecord getById(@PathVariable String id) {
        return historyService.getById(id);
    }

    @DeleteMapping("/history")
    public ResponseEntity<Map<String, Object>> clearHistory() {
        historyService.clearHistory();
        return ResponseEntity.ok(Map.of("cleared", true, "message", "Disruption history cleared."));
    }
}
