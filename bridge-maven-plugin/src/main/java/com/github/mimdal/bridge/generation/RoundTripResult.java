package com.github.mimdal.bridge.generation;

import java.util.List;

public record RoundTripResult(
        boolean valid,
        String message,
        List<String> problems
) {

    public RoundTripResult {
        message = message == null ? "" : message;
        problems = problems == null ? List.of() : List.copyOf(problems);
    }

    public static RoundTripResult success() {
        return new RoundTripResult(true, "Round-trip validation passed", List.of());
    }

    public static RoundTripResult failure(String message) {
        return new RoundTripResult(false, message, List.of(message));
    }

    public static RoundTripResult failure(List<String> problems) {
        String message = problems.isEmpty()
                ? "Round-trip validation failed"
                : problems.get(0);

        return new RoundTripResult(false, message, problems);
    }
}