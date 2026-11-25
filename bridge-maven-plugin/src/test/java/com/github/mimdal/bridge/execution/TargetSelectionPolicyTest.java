package com.github.mimdal.bridge.execution;

import org.junit.jupiter.api.Test;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

class TargetSelectionPolicyTest {

    @Test
    void runsWhenNoTagsAreSupplied() {
        TargetSelectionPolicy.Decision decision = TargetSelectionPolicy.decide(
                "package",
                "package",
                true,
                List.of(),
                List.of()
        );

        assertThat(decision.shouldRun()).isTrue();
        assertThat(decision.reason()).isNull();
    }

    @Test
    void runsWhenUserTagMatchesYamlTag() {
        TargetSelectionPolicy.Decision decision = TargetSelectionPolicy.decide(
                "package",
                "package",
                true,
                List.of("release"),
                List.of("release")
        );

        assertThat(decision.shouldRun()).isTrue();
        assertThat(decision.reason()).isNull();
    }

    @Test
    void runsWhenAnyUserTagMatchesYamlTag() {
        TargetSelectionPolicy.Decision decision = TargetSelectionPolicy.decide(
                "package",
                "package",
                true,
                List.of("release", "slow"),
                List.of("fast", "release")
        );

        assertThat(decision.shouldRun()).isTrue();
        assertThat(decision.reason()).isNull();
    }

    @Test
    void skipsWhenUserTagDoesNotMatchYamlTag() {
        TargetSelectionPolicy.Decision decision = TargetSelectionPolicy.decide(
                "package",
                "package",
                true,
                List.of("release"),
                List.of("fast")
        );

        assertThat(decision.shouldRun()).isFalse();
        assertThat(decision.reason())
                .contains("no matching tags")
                .contains("[fast]")
                .contains("[release]");
    }

    @Test
    void skipsDisabledTarget() {
        TargetSelectionPolicy.Decision decision = TargetSelectionPolicy.decide(
                "package",
                "package",
                false,
                List.of(),
                List.of()
        );

        assertThat(decision.shouldRun()).isFalse();
        assertThat(decision.reason()).isEqualTo("disabled");
    }

    @Test
    void skipsPhaseMismatch() {
        TargetSelectionPolicy.Decision decision = TargetSelectionPolicy.decide(
                "package",
                "compile",
                true,
                List.of(),
                List.of()
        );

        assertThat(decision.shouldRun()).isFalse();
        assertThat(decision.reason())
                .contains("phase mismatch")
                .contains("execution phase: package")
                .contains("yaml phase: compile");
    }

    @Test
    void comparesPhasesWithoutCaseSensitivity() {
        TargetSelectionPolicy.Decision decision = TargetSelectionPolicy.decide(
                "PACKAGE",
                "Package",
                true,
                List.of(),
                List.of()
        );

        assertThat(decision.shouldRun()).isTrue();
    }

    @Test
    void comparesTagsWithoutCaseSensitivity() {
        TargetSelectionPolicy.Decision decision = TargetSelectionPolicy.decide(
                "package",
                "package",
                true,
                List.of("Release"),
                List.of("release")
        );

        assertThat(decision.shouldRun()).isTrue();
    }
}