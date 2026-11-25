package com.github.mimdal.bridge.execution;

import com.github.mimdal.bridge.bridgefile.BridgeFile;

import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.Optional;

public final class TargetSelectionPolicy {

    private TargetSelectionPolicy() {
    }

    public static Decision decide(
            String executionPhase,
            String targetPhase,
            boolean enabled,
            List<String> targetTags,
            List<String> userTags
    ) {
        if (!enabled) {
            return Decision.skip("disabled");
        }

        String normalizedExecutionPhase = normalize(executionPhase);
        String normalizedTargetPhase = normalize(targetPhase);

        if (!normalizedExecutionPhase.equals(normalizedTargetPhase)) {
            return Decision.skip(
                    "phase mismatch; execution phase: "
                            + normalizedExecutionPhase
                            + ", yaml phase: "
                            + normalizedTargetPhase
            );
        }

        if (userTags == null || userTags.isEmpty()) {
            return Decision.run();
        }

        List<String> normalizedUserTags = userTags.stream()
                .map(TargetSelectionPolicy::normalize)
                .toList();

        boolean hasMatchingTag = targetTags != null
                && targetTags.stream()
                .map(TargetSelectionPolicy::normalize)
                .anyMatch(normalizedUserTags::contains);

        if (!hasMatchingTag) {
            return Decision.skip(
                    "no matching tags; supplied tags: "
                            + userTags
                            + ", yaml tags: "
                            + targetTags
            );
        }

        return Decision.run();
    }

    public static List<BridgeFile> sort(List<BridgeFile> bridgeFiles) {
        if (bridgeFiles == null || bridgeFiles.isEmpty()) {
            return List.of();
        }

        return bridgeFiles.stream()
                .sorted(targetOrder())
                .toList();
    }

    private static Comparator<BridgeFile> targetOrder() {
        return Comparator
                .comparing(TargetSelectionPolicy::orderGroup)
                .thenComparing(TargetSelectionPolicy::orderValue)
                .thenComparing(
                        bridgeFile -> normalizeText(bridgeFile.title())
                )
                .thenComparing(
                        bridgeFile -> fileName(bridgeFile.path())
                )
                .thenComparing(
                        bridgeFile -> normalizeText(
                                String.valueOf(bridgeFile.path())
                        )
                );
    }

    private static int orderGroup(BridgeFile bridgeFile) {
        return parseOrder(bridgeFile.order()).isPresent() ? 0 : 1;
    }

    private static int orderValue(BridgeFile bridgeFile) {
        return parseOrder(bridgeFile.order()).orElse(Integer.MAX_VALUE);
    }

    private static Optional<Integer> parseOrder(String order) {
        if (order == null || order.isBlank()) {
            return Optional.empty();
        }

        try {
            return Optional.of(Integer.parseInt(order.trim()));
        } catch (NumberFormatException e) {
            return Optional.empty();
        }
    }

    private static String fileName(java.nio.file.Path path) {
        if (path == null || path.getFileName() == null) {
            return "";
        }

        return normalizeText(path.getFileName().toString());
    }

    private static String normalizeText(String value) {
        return value == null ? "" : value.trim().toLowerCase(Locale.ROOT);
    }

    private static String normalize(String value) {
        return value == null ? "" : value.trim().toLowerCase(Locale.ROOT);
    }

    public record Decision(boolean shouldRun, String reason) {

        public static Decision run() {
            return new Decision(true, null);
        }

        public static Decision skip(String reason) {
            return new Decision(false, reason);
        }
    }
}