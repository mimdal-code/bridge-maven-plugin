package com.github.mimdal.bridge.adapter;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

public final class AdapterRegistry {

    private final Map<String, NativeAdapter> adapters = new HashMap<>();

    public AdapterRegistry(List<NativeAdapter> adapters) {
        for (NativeAdapter adapter : adapters) {
            this.adapters.put(adapter.namespace(), adapter);
        }
    }

    public Optional<NativeAdapter> find(String namespace) {
        return Optional.ofNullable(adapters.get(namespace));
    }
}