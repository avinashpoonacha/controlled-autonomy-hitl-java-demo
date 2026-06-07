package com.example.controlledautonomy.model;

public record MetacognitiveAssessment(
        double confidenceScore,
        double uncertaintyScore,
        RiskLevel riskLevel,
        boolean reversible,
        boolean customerImpacting,
        boolean policySensitive,
        String reasoningSummary
) {}
