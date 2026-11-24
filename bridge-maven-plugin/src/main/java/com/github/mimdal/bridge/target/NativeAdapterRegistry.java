package com.github.mimdal.bridge.target;

import com.github.mimdal.bridge.api.BridgeTargetAdapter;

import java.util.*;

public final class NativeAdapterRegistry {

    private final Map<String, BridgeTargetAdapter> adapters = new HashMap<>();

    public NativeAdapterRegistry(List<BridgeTargetAdapter> adapters) {
        for (BridgeTargetAdapter adapter : adapters) {
            Objects.requireNonNull(adapter, "adapter must not be null");

            String namespace = adapter.namespace();

            if (namespace == null || namespace.isBlank()) {
                throw new IllegalArgumentException(
                        "Adapter namespace must not be blank"
                );
            }

            if (this.adapters.containsKey(namespace)) {
                throw new IllegalArgumentException(
                        "Duplicate native adapter namespace: " + namespace
                );
            }

            this.adapters.put(namespace, adapter);
        }
    }

    public Optional<BridgeTargetAdapter> find(String namespace) {
        return Optional.ofNullable(adapters.get(namespace));
    }

    public boolean supports(String namespace) {
        return adapters.containsKey(namespace);
    }
}