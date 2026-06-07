package com.example.controlledautonomy.hitl;

import com.example.controlledautonomy.model.ActionType;
import com.example.controlledautonomy.model.AgentActionRequest;
import com.example.controlledautonomy.model.HitlDecision;
import com.example.controlledautonomy.model.HitlRequest;
import com.example.controlledautonomy.model.HitlStatus;
import com.example.controlledautonomy.model.MetacognitiveAssessment;
import com.example.controlledautonomy.model.RiskLevel;
import org.junit.jupiter.api.Test;

import java.util.Map;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

class HitlServiceTest {

    @Test
    void createsAndApprovesHumanReviewRequest() {
        AuditLogService auditLogService = new AuditLogService();
        HitlService service = new HitlService(new RoleResolver(), auditLogService);

        AgentActionRequest actionRequest = new AgentActionRequest(
                UUID.randomUUID(),
                "test-agent",
                ActionType.REPLAY_PAYMENT_BATCH,
                "payments-core",
                "Replay failed batch",
                RiskLevel.HIGH,
                true,
                false,
                true,
                Map.of("incidentId", "INC-1")
        );
        MetacognitiveAssessment assessment = new MetacognitiveAssessment(0.7, 0.3, RiskLevel.HIGH, false, true, true, "escalate");

        HitlRequest hitlRequest = service.submitForReview(actionRequest, assessment);
        HitlDecision decision = service.approve(hitlRequest.decisionId(), "manager", "approved for recovery");

        assertThat(hitlRequest.requiredApproverRole()).isEqualTo("Payments Operations Manager");
        assertThat(decision.status()).isEqualTo(HitlStatus.APPROVED);
        assertThat(auditLogService.listEvents()).hasSize(2);
    }
}
