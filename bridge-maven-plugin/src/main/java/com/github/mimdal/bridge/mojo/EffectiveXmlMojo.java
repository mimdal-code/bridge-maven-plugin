package com.github.mimdal.bridge.mojo;

import com.github.mimdal.bridge.bridgefile.BridgeFile;
import com.github.mimdal.bridge.bridgefile.BridgeFileLoader;
import com.github.mimdal.bridge.generation.PomConfigurationReader;
import com.github.mimdal.bridge.generation.XmlToYamlConverter;
import com.github.mimdal.bridge.serialization.SerializationRuleReader;
import com.github.mimdal.bridge.serialization.SerializationRules;
import com.github.mimdal.bridge.serialization.XmlConfigurationBuilder;
import org.apache.maven.plugin.AbstractMojo;
import org.apache.maven.plugin.MojoExecutionException;
import org.apache.maven.plugin.MojoFailureException;
import org.apache.maven.plugins.annotations.Mojo;
import org.apache.maven.plugins.annotations.Parameter;
import org.apache.maven.project.MavenProject;
import org.codehaus.plexus.util.xml.Xpp3Dom;
import org.codehaus.plexus.util.xml.Xpp3DomWriter;

import java.io.IOException;
import java.io.StringWriter;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

@Mojo(
        name = "effective-xml",
        requiresProject = true,
        aggregator = true
)
public final class EffectiveXmlMojo extends AbstractMojo {

    @Parameter(
            defaultValue = "${project}",
            required = true,
            readonly = true
    )
    private MavenProject project;

    @Parameter(
            property = "bridge.path",
            defaultValue = "src/main/bridge"
    )
    private String bridgePath;

    @Parameter(
            property = "bridge.output",
            defaultValue = "target/bridge/effective-xml"
    )
    private String output;

    @Override
    public void execute() throws MojoExecutionException, MojoFailureException {
        Path bridgeDirectory = Path.of(bridgePath);
        Path outputDirectory = Path.of(output);

        BridgeFileLoader loader = new BridgeFileLoader();
        List<BridgeFile> files = loader.load(bridgeDirectory);

        if (files.isEmpty()) {
            getLog().info("No bridge files found in: " + bridgeDirectory);

            return;
        }

        SerializationRuleReader ruleReader = new SerializationRuleReader();
        SerializationRules rules = ruleReader.read(
                bridgeDirectory.resolve("serialization-rules.yaml")
        );

        PomConfigurationReader configurationReader = new PomConfigurationReader();
        XmlToYamlConverter xmlToYamlConverter = new XmlToYamlConverter();
        XmlConfigurationBuilder xmlBuilder = new XmlConfigurationBuilder(rules);

        try {
            Files.createDirectories(outputDirectory);
        } catch (IOException e) {
            throw new MojoExecutionException(
                    "Unable to create output directory: " + outputDirectory,
                    e
            );
        }

        for (BridgeFile file : files) {
            if (!file.plugin().enabled()) {
                continue;
            }

            String groupId = file.plugin().groupId();
            String artifactId = file.plugin().artifactId();

            Xpp3Dom effectiveConfiguration = configurationReader.readConfiguration(
                    project,
                    groupId,
                    artifactId
            );

            Xpp3Dom bridgeConfiguration = xmlBuilder.build(file.target());

            Xpp3Dom effectiveXml = merge(
                    effectiveConfiguration,
                    bridgeConfiguration
            );

            String fileName = groupId
                    + "-"
                    + artifactId
                    + "-"
                    + file.plugin().goal()
                    + ".xml";

            Path outputFile = outputDirectory.resolve(fileName);

            writeXml(outputFile, effectiveXml);

            getLog().info("Wrote effective XML: " + outputFile);
        }
    }

    private Xpp3Dom merge(
            Xpp3Dom effectiveConfiguration,
            Xpp3Dom bridgeConfiguration
    ) {
        Xpp3Dom result = new Xpp3Dom("configuration");

        copyChildren(effectiveConfiguration, result);
        copyChildren(bridgeConfiguration, result);

        return result;
    }

    private void copyChildren(Xpp3Dom source, Xpp3Dom destination) {
        if (source == null) {
            return;
        }

        for (Xpp3Dom child : source.getChildren()) {
            destination.addChild(child);
        }
    }

    private void writeXml(Path outputFile, Xpp3Dom configuration)
            throws MojoExecutionException {

        StringWriter writer = new StringWriter();

        Xpp3DomWriter.write(writer, configuration);

        try {
            Files.writeString(
                    outputFile,
                    writer.toString(),
                    StandardCharsets.UTF_8
            );
        } catch (IOException e) {
            throw new MojoExecutionException(
                    "Unable to write effective XML: " + outputFile,
                    e
            );
        }
    }
}