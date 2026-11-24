package com.github.mimdal.bridge.api;

import java.util.List;

public record ValidationResult(
        boolean valid,
        List<ValidationProblem> problems
) {

    public static ValidationResult success() {
        return new ValidationResult(true, List.of());
    }

    public static ValidationResult failure(List<ValidationProblem> problems) {
        return new ValidationResult(false, List.copyOf(problems));
    }
}