package com.classrescue.service;

import com.classrescue.exception.ResourceNotFoundException;
import com.classrescue.model.DisruptionRecord;
import com.classrescue.repository.TimetableRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class DisruptionHistoryService {

    private final TimetableRepository repository;

    public DisruptionHistoryService(TimetableRepository repository) {
        this.repository = repository;
    }

    public void record(DisruptionRecord record) {
        repository.saveHistory(record);
    }

    public List<DisruptionRecord> getAll() {
        return repository.getHistory();
    }

    public DisruptionRecord getById(String id) {
        return repository.findHistoryById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Disruption record not found with id: " + id));
    }

    public void clearHistory() {
        repository.clearHistory();
    }
}
