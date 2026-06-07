package com.example.controlledautonomy.model;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.util.Map;
import java.util.UUID;

public record AgentActionRequest(
        @NotNull UUID workflowId,
        @NotBlank String agentName,
        @NotNull ActionType actionType,
        @NotBlank String targetSystem,
        @NotBlank String businessContext,
        @NotNull RiskLevel riskLevel,
        boolean customerImpacting,
        boolean reversible,
        boolean policySensitive,
        Map<String, Object> evidence
) {}
