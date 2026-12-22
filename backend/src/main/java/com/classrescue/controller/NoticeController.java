package com.classrescue.controller;

import com.classrescue.dto.NoticeGenerateRequest;
import com.classrescue.dto.NoticeGenerateResponse;
import com.classrescue.model.DisruptionRecord;
import com.classrescue.model.StudentNotice;
import com.classrescue.repository.TimetableRepository;
import com.classrescue.service.DisruptionHistoryService;
import com.classrescue.service.NoticeGenerationService;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/notices")
public class NoticeController {

    private final NoticeGenerationService noticeGenerationService;
    private final DisruptionHistoryService historyService;
    private final TimetableRepository repository;

    public NoticeController(NoticeGenerationService noticeGenerationService,
                            DisruptionHistoryService historyService,
                            TimetableRepository repository) {
        this.noticeGenerationService = noticeGenerationService;
        this.historyService = historyService;
        this.repository = repository;
    }

    @PostMapping("/generate")
    public NoticeGenerateResponse generate(@RequestBody(required = false) NoticeGenerateRequest request) {
        List<StudentNotice> notices;
        if (request != null && request.getDisruptionId() != null && !request.getDisruptionId().isBlank()) {
            DisruptionRecord record = historyService.getById(request.getDisruptionId());
            notices = noticeGenerationService.generateFromProposals(record.getProposals());
        } else {
            notices = noticeGenerationService.generateFromModifiedSessions(repository.getCurrentSessions());
        }

        if (request != null && request.getSessionId() != null && !request.getSessionId().isBlank()) {
            notices = notices.stream()
                    .filter(n -> request.getSessionId().equals(n.getSessionId()))
                    .toList();
        }
        return new NoticeGenerateResponse(notices);
    }
}
