package com.example.controlledautonomy.agent;

import com.example.controlledautonomy.executor.ActionExecutorService;
import com.example.controlledautonomy.hitl.HitlService;
import com.example.controlledautonomy.metacognition.AutonomyDecisionEngine;
import com.example.controlledautonomy.metacognition.MetacognitiveAssessmentService;
import com.example.controlledautonomy.model.ActionExecutionResult;
import com.example.controlledautonomy.model.AgentActionRequest;
import com.example.controlledautonomy.model.AgentWorkflowOutcome;
import com.example.controlledautonomy.model.AutonomyDecision;
import com.example.controlledautonomy.model.HitlDecision;
import com.example.controlledautonomy.model.HitlRequest;
import com.example.controlledautonomy.model.HitlStatus;
import com.example.controlledautonomy.model.MetacognitiveAssessment;
import org.springframework.stereotype.Service;

import java.util.UUID;

@Service
public class AgentWorkflowService {
    private final MetacognitiveAssessmentService assessmentService;
    private final AutonomyDecisionEngine decisionEngine;
    private final HitlService hitlService;
    private final ActionExecutorService actionExecutorService;

    public AgentWorkflowService(
            MetacognitiveAssessmentService assessmentService,
            AutonomyDecisionEngine decisionEngine,
            HitlService hitlService,
            ActionExecutorService actionExecutorService
    ) {
        this.assessmentService = assessmentService;
        this.decisionEngine = decisionEngine;
        this.hitlService = hitlService;
        this.actionExecutorService = actionExecutorService;
    }

    public AgentWorkflowOutcome handleProposedAction(AgentActionRequest request) {
        MetacognitiveAssessment assessment = assessmentService.assess(request);
        AutonomyDecision decision = decisionEngine.decide(request, assessment);

        return switch (decision) {
            case AUTO_EXECUTE -> {
                ActionExecutionResult result = actionExecutorService.execute(request);
                yield new AgentWorkflowOutcome(
                        request.workflowId(),
                        request.actionType(),
                        decision,
                        null,
                        "Action executed automatically because the action was low-risk, reversible, and evidence-backed.",
                        assessment,
                        result
                );
            }
            case VERIFY_WITH_TOOL -> new AgentWorkflowOutcome(
                    request.workflowId(),
                    request.actionType(),
                    decision,
                    null,
                    "Action paused for tool verification. A production version would run deterministic checks before deciding again.",
                    assessment,
                    null
            );
            case REQUIRE_SECOND_PASS_REVIEW -> new AgentWorkflowOutcome(
                    request.workflowId(),
                    request.actionType(),
                    decision,
                    null,
                    "Action requires automated second-pass review before execution or escalation.",
                    assessment,
                    null
            );
            case ESCALATE_TO_HUMAN -> {
                HitlRequest hitlRequest = hitlService.submitForReview(request, assessment);
                yield new AgentWorkflowOutcome(
                        request.workflowId(),
                        request.actionType(),
                        decision,
                        hitlRequest.decisionId(),
                        "Action escalated to human review. Required role: " + hitlRequest.requiredApproverRole(),
                        assessment,
                        null
                );
            }
            case BLOCK -> new AgentWorkflowOutcome(
                    request.workflowId(),
                    request.actionType(),
                    decision,
                    null,
                    "Action blocked by policy. The system should not ask a human to approve policy-violating behavior.",
                    assessment,
                    null
            );
        };
    }

    public AgentWorkflowOutcome continueAfterHumanDecision(UUID decisionId) {
        HitlRequest request = hitlService.getRequest(decisionId)
                .orElseThrow(() -> new IllegalArgumentException("Unknown HITL decision ID: " + decisionId));

        HitlDecision decision = hitlService.getDecision(decisionId)
                .orElseThrow(() -> new IllegalStateException("No human decision has been recorded yet for: " + decisionId));

        if (decision.status() == HitlStatus.APPROVED) {
            ActionExecutionResult result = actionExecutorService.execute(request.originalRequest());
            return new AgentWorkflowOutcome(
                    request.originalRequest().workflowId(),
                    request.originalRequest().actionType(),
                    AutonomyDecision.ESCALATE_TO_HUMAN,
                    decisionId,
                    "Human approval received from " + decision.approver() + ". Action executed.",
                    request.assessment(),
                    result
            );
        }

        return new AgentWorkflowOutcome(
                request.originalRequest().workflowId(),
                request.originalRequest().actionType(),
                AutonomyDecision.ESCALATE_TO_HUMAN,
                decisionId,
                "Human decision was " + decision.status() + ". Action was not executed. Rationale: " + decision.rationale(),
                request.assessment(),
                null
        );
    }
}
