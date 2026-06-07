package com.example.controlledautonomy.hitl;

import com.example.controlledautonomy.model.AuditEvent;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.CopyOnWriteArrayList;

@Service
public class AuditLogService {
    private final List<AuditEvent> events = new CopyOnWriteArrayList<>();

    public void record(String eventType, UUID decisionId, String detail) {
        events.add(new AuditEvent(Instant.now(), eventType, decisionId, detail));
    }

    public List<AuditEvent> listEvents() {
        return new ArrayList<>(events);
    }
}
