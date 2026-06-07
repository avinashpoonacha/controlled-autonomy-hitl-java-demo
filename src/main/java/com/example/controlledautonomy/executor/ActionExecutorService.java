package com.example.controlledautonomy.executor;

import com.example.controlledautonomy.model.ActionExecutionResult;
import com.example.controlledautonomy.model.AgentActionRequest;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

@Service
public class ActionExecutorService {
    private final Set<UUID> executedWorkflows = ConcurrentHashMap.newKeySet();

    public ActionExecutionResult execute(AgentActionRequest request) {
        boolean firstExecution = executedWorkflows.add(request.workflowId());
        String outcome = firstExecution
                ? "Simulated execution completed. No real production action was taken."
                : "Workflow was already executed. Idempotency guard prevented duplicate execution.";

        return new ActionExecutionResult(
                request.workflowId(),
                request.actionType(),
                request.targetSystem(),
                outcome,
                Instant.now()
        );
    }
}
