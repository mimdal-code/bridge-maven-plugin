package com.github.mimdal.bridge.generation;

import com.github.mimdal.bridge.serialization.SerializationRules;
import com.github.mimdal.bridge.serialization.XmlConfigurationBuilder;
import org.codehaus.plexus.util.xml.Xpp3Dom;

import java.util.Map;

public final class RoundTripValidator {

    private final XmlConfigurationBuilder configurationBuilder;

    public RoundTripValidator(SerializationRules rules) {
        this.configurationBuilder = new XmlConfigurationBuilder(rules);
    }

    public RoundTripResult validate(
            Xpp3Dom original,
            Map<String, Object> yamlConfiguration
    ) {
        Xpp3Dom regenerated = configurationBuilder.build(yamlConfiguration);

        if (equals(original, regenerated)) {
            return RoundTripResult.success();
        }

        return RoundTripResult.failure(
                "Generated YAML does not reproduce the original POM configuration"
        );
    }

    private boolean equals(Xpp3Dom left, Xpp3Dom right) {
        if (left == null && right == null) {
            return true;
        }

        if (left == null || right == null) {
            return false;
        }

        if (!left.getName().equals(right.getName())) {
            return false;
        }

        if (!equalsValue(left.getValue(), right.getValue())) {
            return false;
        }

        if (left.getChildCount() != right.getChildCount()) {
            return false;
        }

        for (int index = 0; index < left.getChildCount(); index++) {
            if (!equals(left.getChild(index), right.getChild(index))) {
                return false;
            }
        }

        return true;
    }

    private boolean equalsValue(String left, String right) {
        if (left == null && right == null) {
            return true;
        }

        if (left == null || right == null) {
            return false;
        }

        return left.equals(right);
    }
}