package com.example.controlledautonomy.model;

import java.time.Instant;
import java.util.UUID;

public record AuditEvent(
        Instant timestamp,
        String eventType,
        UUID decisionId,
        String detail
) {}
