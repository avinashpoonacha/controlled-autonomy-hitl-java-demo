package com.example.controlledautonomy.model;

import java.util.UUID;

public record AgentWorkflowOutcome(
        UUID workflowId,
        ActionType actionType,
        AutonomyDecision autonomyDecision,
        UUID hitlDecisionId,
        String message,
        MetacognitiveAssessment assessment,
        ActionExecutionResult executionResult
) {}
