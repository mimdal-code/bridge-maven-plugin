package com.github.mimdal.bridge.adapter.assembly;

import com.github.mimdal.bridge.api.YamlSchema;

public final class AssemblyYamlSchema implements YamlSchema {

    public static final AssemblyYamlSchema INSTANCE = new AssemblyYamlSchema();

    private AssemblyYamlSchema() {
    }

    @Override
    public String namespace() {
        return "assembly";
    }
}