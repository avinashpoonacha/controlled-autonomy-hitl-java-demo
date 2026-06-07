package com.example.controlledautonomy.model;

import java.time.Instant;
import java.util.UUID;

public record ActionExecutionResult(
        UUID workflowId,
        ActionType actionType,
        String targetSystem,
        String outcome,
        Instant executedAt
) {}
