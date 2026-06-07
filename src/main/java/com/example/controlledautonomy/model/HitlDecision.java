package com.example.controlledautonomy.model;

import java.time.Instant;
import java.util.UUID;

public record HitlDecision(
        UUID decisionId,
        HitlStatus status,
        String approver,
        String rationale,
        Instant decidedAt
) {}
