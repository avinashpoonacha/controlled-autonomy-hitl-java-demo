package com.example.controlledautonomy.metacognition;

import com.example.controlledautonomy.model.ActionType;
import com.example.controlledautonomy.model.AgentActionRequest;
import com.example.controlledautonomy.model.MetacognitiveAssessment;
import com.example.controlledautonomy.model.RiskLevel;
import org.springframework.stereotype.Service;

@Service
public class MetacognitiveAssessmentService {

    public MetacognitiveAssessment assess(AgentActionRequest request) {
        double confidence = baseConfidence(request);
        double uncertainty = baseUncertainty(request);

        if (request.evidence() == null || request.evidence().isEmpty()) {
            confidence -= 0.15;
            uncertainty += 0.15;
        }

        if (request.customerImpacting()) {
            confidence -= 0.05;
            uncertainty += 0.05;
        }

        if (request.policySensitive()) {
            uncertainty += 0.10;
        }

        confidence = clamp(confidence);
        uncertainty = clamp(uncertainty);

        String summary = "Assessment combined action risk, reversibility, customer impact, policy sensitivity, and evidence quality.";

        return new MetacognitiveAssessment(
                confidence,
                uncertainty,
                request.riskLevel(),
                request.reversible(),
                request.customerImpacting(),
                request.policySensitive(),
                summary
        );
    }

    private double baseConfidence(AgentActionRequest request) {
        if (request.actionType() == ActionType.READ_LOGS || request.actionType() == ActionType.SUMMARIZE_INCIDENT) {
            return 0.94;
        }
        if (request.riskLevel() == RiskLevel.LOW) {
            return 0.88;
        }
        if (request.riskLevel() == RiskLevel.MEDIUM) {
            return 0.76;
        }
        if (request.riskLevel() == RiskLevel.HIGH) {
            return 0.68;
        }
        return 0.55;
    }

    private double baseUncertainty(AgentActionRequest request) {
        if (request.actionType() == ActionType.READ_LOGS || request.actionType() == ActionType.SUMMARIZE_INCIDENT) {
            return 0.08;
        }
        if (request.riskLevel() == RiskLevel.LOW) {
            return 0.12;
        }
        if (request.riskLevel() == RiskLevel.MEDIUM) {
            return 0.24;
        }
        if (request.riskLevel() == RiskLevel.HIGH) {
            return 0.35;
        }
        return 0.50;
    }

    private double clamp(double value) {
        return Math.max(0.0, Math.min(1.0, value));
    }
}
