package com.github.mimdal.bridge.overlay;

import org.codehaus.plexus.util.xml.Xpp3Dom;

import java.util.List;

public final class ConfigurationMerger {

    public Xpp3Dom merge(Xpp3Dom base, Xpp3Dom overlay) {
        if (base == null) {
            return copy(overlay);
        }

        if (overlay == null) {
            return base;
        }

        Xpp3Dom result = copy(base);

        for (Xpp3Dom child : overlay.getChildren()) {
            Xpp3Dom existing = result.getChild(child.getName());

            if (existing == null) {
                result.addChild(copy(child));
                continue;
            }

            if (existing.getChildCount() > 0 || child.getChildCount() > 0) {
                Xpp3Dom merged = merge(existing, child);
                result.removeChild(existing);
                result.addChild(merged);

                continue;
            }

            existing.setValue(child.getValue());
        }

        return result;
    }

    public Xpp3Dom buildList(String name, List<String> values) {
        Xpp3Dom container = new Xpp3Dom(name);

        String childName = singular(name);

        for (String value : values) {
            Xpp3Dom child = new Xpp3Dom(childName);
            child.setValue(value);

            container.addChild(child);
        }

        return container;
    }

    private Xpp3Dom copy(Xpp3Dom source) {
        if (source == null) {
            return null;
        }

        Xpp3Dom copy = new Xpp3Dom(source.getName());

        if (source.getValue() != null) {
            copy.setValue(source.getValue());
        }

        for (String attributeName : source.getAttributeNames()) {
            copy.setAttribute(attributeName, source.getAttribute(attributeName));
        }

        for (Xpp3Dom child : source.getChildren()) {
            copy.addChild(copy(child));
        }

        return copy;
    }

    private String singular(String name) {
        if (name.endsWith("ies")) {
            return name.substring(0, name.length() - 3) + "y";
        }

        if (name.endsWith("s")) {
            return name.substring(0, name.length() - 1);
        }

        return name;
    }
}