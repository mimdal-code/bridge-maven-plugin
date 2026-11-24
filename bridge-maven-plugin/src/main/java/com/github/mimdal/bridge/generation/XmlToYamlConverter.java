package com.github.mimdal.bridge.generation;

import org.codehaus.plexus.util.xml.Xpp3Dom;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public final class XmlToYamlConverter {

    public Map<String, Object> convert(Xpp3Dom configuration) {
        Map<String, Object> result = new LinkedHashMap<>();

        if (configuration == null) {
            return result;
        }

        for (Xpp3Dom child : configuration.getChildren()) {
            result.put(child.getName(), toValue(child));
        }

        return result;
    }

    private Object toValue(Xpp3Dom node) {
        Xpp3Dom[] children = node.getChildren();

        if (children.length == 0) {
            return node.getValue();
        }

        if (isRepeatedElement(node, children)) {
            List<Object> values = new ArrayList<>();

            for (Xpp3Dom child : children) {
                values.add(toValue(child));
            }

            return values;
        }

        Map<String, Object> values = new LinkedHashMap<>();

        for (Xpp3Dom child : children) {
            values.put(child.getName(), toValue(child));
        }

        return values;
    }

    private boolean isRepeatedElement(Xpp3Dom node, Xpp3Dom[] children) {
        String name = node.getName();

        if (!name.endsWith("s")) {
            return false;
        }

        String singularName = name.substring(0, name.length() - 1);

        for (Xpp3Dom child : children) {
            if (!singularName.equals(child.getName())) {
                return false;
            }
        }

        return true;
    }
}