package com.example.controlledautonomy.model;

public enum AutonomyDecision {
    AUTO_EXECUTE,
    VERIFY_WITH_TOOL,
    REQUIRE_SECOND_PASS_REVIEW,
    ESCALATE_TO_HUMAN,
    BLOCK
}
