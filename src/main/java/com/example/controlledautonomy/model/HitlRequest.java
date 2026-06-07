package com.example.controlledautonomy.model;

import java.time.Instant;
import java.util.UUID;

public record HitlRequest(
        UUID decisionId,
        AgentActionRequest originalRequest,
        MetacognitiveAssessment assessment,
        HitlStatus status,
        String requiredApproverRole,
        Instant createdAt
) {}
