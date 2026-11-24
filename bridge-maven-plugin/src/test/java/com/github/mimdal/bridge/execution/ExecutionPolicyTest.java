package com.github.mimdal.bridge.execution;

import com.github.mimdal.bridge.bridgefile.BridgeFile;
import com.github.mimdal.bridge.error.ExecutionPolicyException;
import com.github.mimdal.bridge.testsupport.BridgeFiles;
import org.apache.maven.model.Plugin;
import org.apache.maven.model.PluginExecution;
import org.apache.maven.project.MavenProject;
import org.junit.jupiter.api.Test;

import java.nio.file.Path;
import java.util.List;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThatCode;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

final class ExecutionPolicyTest {

    @Test
    void failsWhenTargetGoalIsAlreadyBound() {
        MavenProject project = new MavenProject();
        project.getBuild().addPlugin(createExistingPlugin());

        BridgeFile file = createFile();
        Plugin requested = createRequestedPlugin();

        ExecutionPolicy policy = new ExecutionPolicy(ExecutionPolicy.Policy.FAIL);

        assertThatThrownBy(() -> policy.validate(file, requested, project))
                .isInstanceOf(ExecutionPolicyException.class);
    }

    @Test
    void allowsDirectPolicyWhenTargetGoalIsAlreadyBound() {
        MavenProject project = new MavenProject();
        project.getBuild().addPlugin(createExistingPlugin());

        BridgeFile file = createFile();
        Plugin requested = createRequestedPlugin();

        ExecutionPolicy policy = new ExecutionPolicy(ExecutionPolicy.Policy.DIRECT);

        assertThatCode(() -> policy.validate(file, requested, project))
                .doesNotThrowAnyException();
    }

    private Plugin createExistingPlugin() {
        Plugin plugin = new Plugin();
        plugin.setGroupId("org.apache.maven.plugins");
        plugin.setArtifactId("maven-assembly-plugin");
        plugin.setVersion("3.7.1");

        PluginExecution execution = new PluginExecution();
        execution.setGoals(List.of("single"));

        plugin.addExecution(execution);

        return plugin;
    }

    private Plugin createRequestedPlugin() {
        Plugin plugin = new Plugin();
        plugin.setGroupId("org.apache.maven.plugins");
        plugin.setArtifactId("maven-assembly-plugin");
        plugin.setVersion("3.7.1");

        return plugin;
    }

    private BridgeFile createFile() {
        return BridgeFiles.create(
                Path.of("assembly.yaml"),
                true,
                List.of(),
                Map.of(),
                Map.of(),
                Map.of()
        );
    }
}