package com.example.controlledautonomy.hitl;

import com.example.controlledautonomy.model.ActionType;
import com.example.controlledautonomy.model.AgentActionRequest;
import com.example.controlledautonomy.model.RiskLevel;
import org.springframework.stereotype.Component;

@Component
public class RoleResolver {

    public String resolveApproverRole(AgentActionRequest request) {
        if (request.riskLevel() == RiskLevel.CRITICAL) {
            return "Incident Commander";
        }
        if (request.actionType() == ActionType.REPLAY_PAYMENT_BATCH) {
            return "Payments Operations Manager";
        }
        if (request.actionType() == ActionType.UPDATE_CUSTOMER_RECORD) {
            return "Data Steward";
        }
        if (request.actionType() == ActionType.RESTART_SERVICE) {
            return "Application Support Lead";
        }
        return "Workflow Owner";
    }
}
