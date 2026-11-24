package com.github.mimdal.bridge.execution;

import com.github.mimdal.bridge.bridgefile.BridgeFile;
import com.github.mimdal.bridge.error.ExecutionPolicyException;
import org.apache.maven.model.Plugin;
import org.apache.maven.project.MavenProject;

import java.util.Objects;

public final class ExecutionPolicy {

    private final Policy policy;

    public ExecutionPolicy(Policy policy) {
        this.policy = policy == null ? Policy.FAIL : policy;
    }

    public void validate(BridgeFile file, Plugin plugin, MavenProject project) {
        if (policy != Policy.FAIL) {
            return;
        }

        boolean duplicate = project.getBuildPlugins().stream()
                .anyMatch(existing -> isDuplicate(existing, plugin, file));

        if (duplicate) {
            throw new ExecutionPolicyException(
                    "Target plugin goal is already bound in the project: "
                            + plugin.getGroupId() + ":"
                            + plugin.getArtifactId() + ":"
                            + plugin.getVersion() + ":"
                            + file.plugin().goal()
            );
        }
    }

    private boolean isDuplicate(
            Plugin existing,
            Plugin requested,
            BridgeFile file
    ) {
        return Objects.equals(existing.getGroupId(), requested.getGroupId())
                && Objects.equals(existing.getArtifactId(), requested.getArtifactId())
                && Objects.equals(existing.getVersion(), requested.getVersion())
                && existing.getExecutions().stream()
                .anyMatch(execution -> execution.getGoals().contains(file.plugin().goal()));
    }

    public enum Policy {
        DIRECT,
        FAIL,
        INJECT,
        REPLACE
    }
}