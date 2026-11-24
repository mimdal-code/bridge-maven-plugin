package com.github.mimdal.bridge.adapter;

import java.util.ArrayList;
import java.util.List;
import java.util.ServiceLoader;

public final class ServiceLoaderAdapterRegistry {

    private ServiceLoaderAdapterRegistry() {
    }

    public static AdapterRegistry load() {
        List<NativeAdapter> adapters = new ArrayList<>();

        ServiceLoader.load(
                NativeAdapter.class,
                ServiceLoaderAdapterRegistry.class.getClassLoader()
        ).forEach(adapters::add);

        return new AdapterRegistry(adapters);
    }
}