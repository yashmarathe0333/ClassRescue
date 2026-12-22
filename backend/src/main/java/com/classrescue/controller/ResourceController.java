package com.classrescue.controller;

import com.classrescue.dto.AddResourceRequest;
import com.classrescue.dto.ResourcesResponse;
import com.classrescue.model.Resource;
import com.classrescue.service.TimetableService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/resources")
public class ResourceController {

    private final TimetableService timetableService;

    public ResourceController(TimetableService timetableService) {
        this.timetableService = timetableService;
    }

    @GetMapping
    public ResourcesResponse getResources() {
        return timetableService.getResources();
    }

    @PostMapping
    public ResponseEntity<Resource> addResource(@Valid @RequestBody AddResourceRequest request) {
        Resource created = timetableService.addResource(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(created);
    }
}
