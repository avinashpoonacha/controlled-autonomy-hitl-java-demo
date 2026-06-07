package com.example.controlledautonomy.hitl;

import com.example.controlledautonomy.model.AuditEvent;
import com.example.controlledautonomy.model.DecisionCommand;
import com.example.controlledautonomy.model.HitlDecision;
import com.example.controlledautonomy.model.HitlRequest;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/hitl")
public class HitlController {
    private final HitlService hitlService;
    private final AuditLogService auditLogService;

    public HitlController(HitlService hitlService, AuditLogService auditLogService) {
        this.hitlService = hitlService;
        this.auditLogService = auditLogService;
    }

    @GetMapping("/requests")
    public List<HitlRequest> listRequests() {
        return hitlService.listRequests();
    }

    @GetMapping("/requests/{decisionId}")
    public ResponseEntity<HitlRequest> getRequest(@PathVariable UUID decisionId) {
        return hitlService.getRequest(decisionId)
                .map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.notFound().build());
    }

    @GetMapping("/requests/{decisionId}/decision")
    public ResponseEntity<HitlDecision> getDecision(@PathVariable UUID decisionId) {
        return hitlService.getDecision(decisionId)
                .map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.notFound().build());
    }

    @PostMapping("/requests/{decisionId}/approve")
    public HitlDecision approve(@PathVariable UUID decisionId, @Valid @RequestBody DecisionCommand command) {
        return hitlService.approve(decisionId, command.approver(), command.rationale());
    }

    @PostMapping("/requests/{decisionId}/reject")
    public HitlDecision reject(@PathVariable UUID decisionId, @Valid @RequestBody DecisionCommand command) {
        return hitlService.reject(decisionId, command.approver(), command.rationale());
    }

    @GetMapping("/audit")
    public List<AuditEvent> auditEvents() {
        return auditLogService.listEvents();
    }
}
