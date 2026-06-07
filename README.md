# Controlled Autonomy HITL Java Demo

This is a hands-on Spring Boot demo for the blog post **"Human-in-the-Loop Is Not the Goal: Building Agents That Know When to Escalate"**.

The point of this repo is not to build a full AI agent. It demonstrates an enterprise architecture pattern:

```text
Agent Workflow
  -> Metacognitive Assessment
  -> Autonomy Decision Engine
  -> HITL Control Plane only when needed
  -> Action Executor
```

## Why this exists

Many agentic systems use human-in-the-loop (HITL) as a default safety blanket. That does not scale. This demo shows how to make human oversight selective by routing actions through a metacognitive decision layer first.

The demo separates:

- **Agent workflow logic**: proposes the action.
- **Metacognitive assessment**: estimates confidence, uncertainty, reversibility, customer impact, and policy sensitivity.
- **Autonomy decision engine**: decides whether to auto-execute, verify, second-review, escalate, or block.
- **HITL control plane**: routes human approvals and keeps an audit trail.
- **Action executor**: simulates the final operation.

## Requirements

- Java 21
- Maven 3.9+

## Run locally

```bash
mvn spring-boot:run
```

The app starts on `http://localhost:8080`.

## Try the scenarios

### 1. Low-risk read-only action: auto-executes

```bash
curl -s -X POST http://localhost:8080/agent/scenarios/read-logs | jq
```

Expected result: `AUTO_EXECUTE`.

### 2. High-risk payment action: escalates to a human

```bash
curl -s -X POST http://localhost:8080/agent/scenarios/payment-failure | jq
```

Expected result: `ESCALATE_TO_HUMAN` and a `hitlDecisionId`.

Copy the `hitlDecisionId`, then approve it:

```bash
curl -s -X POST http://localhost:8080/hitl/requests/<DECISION_ID>/approve \
  -H "Content-Type: application/json" \
  -d '{"approver":"payments-ops-manager","rationale":"Incident validated. Replay approved under controlled recovery procedure."}' | jq
```

Then continue the workflow:

```bash
curl -s -X POST http://localhost:8080/agent/continue/<DECISION_ID> | jq
```

Expected result: the action executes after approval.

### 3. Policy-violating action: blocks

```bash
curl -s -X POST http://localhost:8080/agent/scenarios/delete-evidence | jq
```

Expected result: `BLOCK`.

### 4. Inspect the audit trail

```bash
curl -s http://localhost:8080/hitl/audit | jq
```

## Custom action request

You can also submit your own proposed action:

```bash
curl -s -X POST http://localhost:8080/agent/actions \
  -H "Content-Type: application/json" \
  -d '{
    "workflowId":"11111111-1111-1111-1111-111111111111",
    "agentName":"ops-agent",
    "actionType":"RESTART_SERVICE",
    "targetSystem":"payments-api",
    "businessContext":"Restart service after failed health checks",
    "riskLevel":"MEDIUM",
    "customerImpacting":true,
    "reversible":true,
    "policySensitive":false,
    "evidence":{"incidentId":"INC-1001","errorRate":"12%"}
  }' | jq
```

## Run tests

```bash
mvn test
```

## What to extend for enterprise use

| Demo component | Enterprise version |
|---|---|
| `AutonomyDecisionEngine` | Central autonomy policy service |
| `RiskPolicyEngine` | OPA, Drools, or internal risk rules |
| `RoleResolver` | LDAP, Active Directory, Okta, SailPoint |
| `HitlService` | ServiceNow, Jira, Teams, Slack, internal approval portal |
| `AuditLogService` | Immutable event store, SIEM, compliance archive |
| `ActionExecutorService` | Runbooks, deployment tools, change automation |
| `MetacognitiveAssessmentService` | Model confidence, tool verification, telemetry, eval harness |

## Important note

This demo intentionally uses in-memory stores. That keeps the architecture easy to understand. For production, persist HITL requests, decisions, and audit events in a durable store and make the action executor idempotent.
