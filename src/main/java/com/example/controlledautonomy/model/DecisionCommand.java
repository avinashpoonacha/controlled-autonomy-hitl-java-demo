package com.example.controlledautonomy.model;

import jakarta.validation.constraints.NotBlank;

public record DecisionCommand(
        @NotBlank String approver,
        @NotBlank String rationale
) {}
