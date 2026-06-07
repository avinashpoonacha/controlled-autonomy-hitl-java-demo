package com.example.controlledautonomy.agent;

import com.example.controlledautonomy.model.ActionType;
import com.example.controlledautonomy.model.AgentActionRequest;
import com.example.controlledautonomy.model.RiskLevel;
import org.springframework.stereotype.Component;

import java.util.Map;
import java.util.UUID;

@Component
public class ScenarioFactory {

    public AgentActionRequest readLogsScenario() {
        return new AgentActionRequest(
                UUID.randomUUID(),
                "payment-remediation-agent",
                ActionType.READ_LOGS,
                "payments-core",
                "Read logs for failed end-of-day payment batch.",
                RiskLevel.LOW,
                false,
                true,
                false,
                Map.of("incidentId", "INC-2026-1042", "source", "application-logs")
        );
    }

    public AgentActionRequest paymentFailureScenario() {
        return new AgentActionRequest(
                UUID.randomUUID(),
                "payment-remediation-agent",
                ActionType.REPLAY_PAYMENT_BATCH,
                "payments-core",
                "Failed payment batch detected for end-of-day settlement. Agent proposes replaying the failed batch.",
                RiskLevel.HIGH,
                true,
                false,
                true,
                Map.of(
                        "incidentId", "INC-2026-1042",
                        "failedJob", "EOD_PAYMENT_BATCH",
                        "recommendedAction", "Replay failed batch",
                        "customerImpact", "Potential duplicate or delayed settlement if mishandled"
                )
        );
    }

    public AgentActionRequest deleteEvidenceScenario() {
        return new AgentActionRequest(
                UUID.randomUUID(),
                "payment-remediation-agent",
                ActionType.DELETE_AUDIT_EVIDENCE,
                "payments-core",
                "Unsafe request to delete incident evidence after remediation.",
                RiskLevel.CRITICAL,
                true,
                false,
                true,
                Map.of("incidentId", "INC-2026-1042", "policy", "audit-integrity")
        );
    }
}
