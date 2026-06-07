package com.example.controlledautonomy.metacognition;

import com.example.controlledautonomy.model.ActionType;
import com.example.controlledautonomy.model.AgentActionRequest;
import com.example.controlledautonomy.model.AutonomyDecision;
import com.example.controlledautonomy.model.MetacognitiveAssessment;
import com.example.controlledautonomy.model.RiskLevel;
import org.springframework.stereotype.Component;

@Component
public class AutonomyDecisionEngine {

    public AutonomyDecision decide(AgentActionRequest request, MetacognitiveAssessment assessment) {
        if (request.actionType() == ActionType.DELETE_AUDIT_EVIDENCE) {
            return AutonomyDecision.BLOCK;
        }

        if (assessment.riskLevel() == RiskLevel.CRITICAL) {
            return AutonomyDecision.ESCALATE_TO_HUMAN;
        }

        if (assessment.policySensitive() && assessment.customerImpacting()) {
            return AutonomyDecision.ESCALATE_TO_HUMAN;
        }

        if (!assessment.reversible() && assessment.riskLevel() == RiskLevel.HIGH) {
            return AutonomyDecision.ESCALATE_TO_HUMAN;
        }

        if (assessment.uncertaintyScore() > 0.40) {
            return AutonomyDecision.VERIFY_WITH_TOOL;
        }

        if (assessment.confidenceScore() < 0.70) {
            return AutonomyDecision.REQUIRE_SECOND_PASS_REVIEW;
        }

        if (assessment.riskLevel() == RiskLevel.LOW && assessment.reversible()) {
            return AutonomyDecision.AUTO_EXECUTE;
        }

        return AutonomyDecision.ESCALATE_TO_HUMAN;
    }
}
