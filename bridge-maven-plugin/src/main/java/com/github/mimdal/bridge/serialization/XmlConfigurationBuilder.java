package com.github.mimdal.bridge.serialization;

import org.codehaus.plexus.util.xml.Xpp3Dom;

import java.util.List;
import java.util.Map;

public final class XmlConfigurationBuilder {

    private final SerializationRules rules;

    public XmlConfigurationBuilder() {
        this(SerializationRules.empty());
    }

    public XmlConfigurationBuilder(SerializationRules rules) {
        this.rules = rules == null ? SerializationRules.empty() : rules;
    }

    public Xpp3Dom build(Map<String, Object> target) {
        Xpp3Dom configuration = new Xpp3Dom("configuration");

        if (target != null) {
            target.forEach((name, value) ->
                    configuration.addChild(toDom(name, value))
            );
        }

        return configuration;
    }

    private Xpp3Dom toDom(String name, Object value) {
        Xpp3Dom node = new Xpp3Dom(name);

        if (value instanceof Map<?, ?> map) {
            map.forEach((childName, childValue) ->
                    node.addChild(toDom(String.valueOf(childName), childValue))
            );

            return node;
        }

        if (value instanceof List<?> list) {
            if (isPlural(name) && !list.isEmpty()) {
                String childName = singular(name);

                list.forEach(item ->
                        node.addChild(toDom(childName, item))
                );

                return node;
            }

            if (list.size() == 1) {
                node.setValue(String.valueOf(list.getFirst()));

                return node;
            }

            list.forEach(item ->
                    node.addChild(toDom(name, item))
            );

            return node;
        }

        node.setValue(value == null ? "" : String.valueOf(value));

        return node;
    }

    private boolean isPlural(String name) {
        return name.endsWith("s");
    }

    private String singular(String name) {
        return name.substring(0, name.length() - 1);
    }
}