package com.classrescue.controller;

import com.classrescue.dto.*;
import com.classrescue.model.TimetableSession;
import com.classrescue.service.TimetableService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/timetable")
public class TimetableController {

    private final TimetableService timetableService;

    public TimetableController(TimetableService timetableService) {
        this.timetableService = timetableService;
    }

    @GetMapping
    public TimetableResponse getTimetable() {
        return timetableService.getTimetable();
    }

    @GetMapping("/summary")
    public SummaryResponse getSummary() {
        return timetableService.getSummary();
    }

    @PostMapping("/validate")
    public ValidationResult validate(@RequestBody(required = false) List<TimetableSession> customSessions) {
        return timetableService.validateCurrentTimetable(customSessions);
    }

    @PostMapping("/undo")
    public UndoResponse undo() {
        return timetableService.undoLastChange();
    }

    @PostMapping("/reset")
    public TimetableResponse reset() {
        return timetableService.resetDemo();
    }

    @PostMapping("/sessions")
    public ResponseEntity<TimetableSession> addSession(@Valid @RequestBody AddSessionRequest request) {
        TimetableSession created = timetableService.addSession(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(created);
    }
}
