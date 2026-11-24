package com.github.mimdal.bridge.adapter;

import com.github.mimdal.bridge.adapter.compiler.CompilerAdapter;

import java.util.List;

public final class DefaultAdapterRegistry {

    private DefaultAdapterRegistry() {
    }

    public static AdapterRegistry create() {
        return new AdapterRegistry(
                List.of(
                        new CompilerAdapter()
                )
        );
    }
}