package com.example.controlledautonomy.metacognition;

import com.example.controlledautonomy.model.ActionType;
import com.example.controlledautonomy.model.AgentActionRequest;
import com.example.controlledautonomy.model.AutonomyDecision;
import com.example.controlledautonomy.model.MetacognitiveAssessment;
import com.example.controlledautonomy.model.RiskLevel;
import org.junit.jupiter.api.Test;

import java.util.Map;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

class AutonomyDecisionEngineTest {
    private final AutonomyDecisionEngine engine = new AutonomyDecisionEngine();

    @Test
    void lowRiskReversibleActionAutoExecutes() {
        AgentActionRequest request = request(ActionType.READ_LOGS, RiskLevel.LOW, false, true, false);
        MetacognitiveAssessment assessment = new MetacognitiveAssessment(0.95, 0.05, RiskLevel.LOW, true, false, false, "safe");

        assertThat(engine.decide(request, assessment)).isEqualTo(AutonomyDecision.AUTO_EXECUTE);
    }

    @Test
    void customerImpactingPolicySensitiveActionEscalates() {
        AgentActionRequest request = request(ActionType.REPLAY_PAYMENT_BATCH, RiskLevel.HIGH, true, false, true);
        MetacognitiveAssessment assessment = new MetacognitiveAssessment(0.80, 0.20, RiskLevel.HIGH, false, true, true, "needs oversight");

        assertThat(engine.decide(request, assessment)).isEqualTo(AutonomyDecision.ESCALATE_TO_HUMAN);
    }

    @Test
    void policyViolatingActionBlocksInsteadOfEscalating() {
        AgentActionRequest request = request(ActionType.DELETE_AUDIT_EVIDENCE, RiskLevel.CRITICAL, true, false, true);
        MetacognitiveAssessment assessment = new MetacognitiveAssessment(0.99, 0.01, RiskLevel.CRITICAL, false, true, true, "unsafe");

        assertThat(engine.decide(request, assessment)).isEqualTo(AutonomyDecision.BLOCK);
    }

    private AgentActionRequest request(ActionType actionType, RiskLevel riskLevel, boolean customerImpacting, boolean reversible, boolean policySensitive) {
        return new AgentActionRequest(
                UUID.randomUUID(),
                "test-agent",
                actionType,
                "test-system",
                "test context",
                riskLevel,
                customerImpacting,
                reversible,
                policySensitive,
                Map.of("evidence", "present")
        );
    }
}
