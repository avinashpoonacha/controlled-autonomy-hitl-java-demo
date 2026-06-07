package com.example.controlledautonomy.agent;

import com.example.controlledautonomy.model.AgentActionRequest;
import com.example.controlledautonomy.model.AgentWorkflowOutcome;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.UUID;

@RestController
@RequestMapping("/agent")
public class AgentWorkflowController {
    private final AgentWorkflowService workflowService;
    private final ScenarioFactory scenarioFactory;

    public AgentWorkflowController(AgentWorkflowService workflowService, ScenarioFactory scenarioFactory) {
        this.workflowService = workflowService;
        this.scenarioFactory = scenarioFactory;
    }

    @PostMapping("/actions")
    public AgentWorkflowOutcome proposeAction(@Valid @RequestBody AgentActionRequest request) {
        return workflowService.handleProposedAction(request);
    }

    @PostMapping("/scenarios/read-logs")
    public AgentWorkflowOutcome readLogsScenario() {
        return workflowService.handleProposedAction(scenarioFactory.readLogsScenario());
    }

    @PostMapping("/scenarios/payment-failure")
    public AgentWorkflowOutcome paymentFailureScenario() {
        return workflowService.handleProposedAction(scenarioFactory.paymentFailureScenario());
    }

    @PostMapping("/scenarios/delete-evidence")
    public AgentWorkflowOutcome deleteEvidenceScenario() {
        return workflowService.handleProposedAction(scenarioFactory.deleteEvidenceScenario());
    }

    @PostMapping("/continue/{decisionId}")
    public AgentWorkflowOutcome continueAfterDecision(@PathVariable UUID decisionId) {
        return workflowService.continueAfterHumanDecision(decisionId);
    }
}
