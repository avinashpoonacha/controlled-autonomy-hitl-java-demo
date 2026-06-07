package com.example.controlledautonomy.hitl;

import com.example.controlledautonomy.model.AgentActionRequest;
import com.example.controlledautonomy.model.HitlDecision;
import com.example.controlledautonomy.model.HitlRequest;
import com.example.controlledautonomy.model.HitlStatus;
import com.example.controlledautonomy.model.MetacognitiveAssessment;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;

@Service
public class HitlService {
    private final RoleResolver roleResolver;
    private final AuditLogService auditLogService;
    private final ConcurrentMap<UUID, HitlRequest> requests = new ConcurrentHashMap<>();
    private final ConcurrentMap<UUID, HitlDecision> decisions = new ConcurrentHashMap<>();

    public HitlService(RoleResolver roleResolver, AuditLogService auditLogService) {
        this.roleResolver = roleResolver;
        this.auditLogService = auditLogService;
    }

    public HitlRequest submitForReview(AgentActionRequest actionRequest, MetacognitiveAssessment assessment) {
        UUID decisionId = UUID.randomUUID();
        String approverRole = roleResolver.resolveApproverRole(actionRequest);

        HitlRequest hitlRequest = new HitlRequest(
                decisionId,
                actionRequest,
                assessment,
                HitlStatus.PENDING_HUMAN_REVIEW,
                approverRole,
                Instant.now()
        );

        requests.put(decisionId, hitlRequest);
        auditLogService.record(
                "HITL_REQUEST_CREATED",
                decisionId,
                "ApproverRole=" + approverRole + ", ActionType=" + actionRequest.actionType()
        );
        return hitlRequest;
    }

    public HitlDecision approve(UUID decisionId, String approver, String rationale) {
        ensureRequestExists(decisionId);
        HitlDecision decision = new HitlDecision(
                decisionId,
                HitlStatus.APPROVED,
                approver,
                rationale,
                Instant.now()
        );
        decisions.put(decisionId, decision);
        auditLogService.record("HITL_APPROVED", decisionId, "ApprovedBy=" + approver + ", Rationale=" + rationale);
        return decision;
    }

    public HitlDecision reject(UUID decisionId, String approver, String rationale) {
        ensureRequestExists(decisionId);
        HitlDecision decision = new HitlDecision(
                decisionId,
                HitlStatus.REJECTED,
                approver,
                rationale,
                Instant.now()
        );
        decisions.put(decisionId, decision);
        auditLogService.record("HITL_REJECTED", decisionId, "RejectedBy=" + approver + ", Rationale=" + rationale);
        return decision;
    }

    public Optional<HitlDecision> getDecision(UUID decisionId) {
        return Optional.ofNullable(decisions.get(decisionId));
    }

    public Optional<HitlRequest> getRequest(UUID decisionId) {
        return Optional.ofNullable(requests.get(decisionId));
    }

    public List<HitlRequest> listRequests() {
        return new ArrayList<>(requests.values());
    }

    private void ensureRequestExists(UUID decisionId) {
        if (!requests.containsKey(decisionId)) {
            throw new IllegalArgumentException("Unknown HITL decision ID: " + decisionId);
        }
    }
}
