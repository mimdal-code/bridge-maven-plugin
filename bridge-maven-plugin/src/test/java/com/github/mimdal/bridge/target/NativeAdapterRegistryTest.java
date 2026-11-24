package com.github.mimdal.bridge.target;

import com.github.mimdal.bridge.adapter.assembly.AssemblyBridgeAdapter;
import com.github.mimdal.bridge.api.BridgeTargetAdapter;
import com.github.mimdal.bridge.bridgefile.NativeYamlFile;
import org.junit.jupiter.api.Test;

import java.util.Arrays;
import java.util.List;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

final class NativeAdapterRegistryTest {

    @Test
    void findsRegisteredAdapter() {
        NativeAdapterRegistry registry = new NativeAdapterRegistry(
                List.of(new AssemblyBridgeAdapter())
        );

        assertThat(registry.supports("assembly"))
                .isTrue();

        assertThat(registry.find("assembly"))
                .isPresent()
                .get()
                .isInstanceOf(AssemblyBridgeAdapter.class);
    }

    @Test
    void returnsEmptyForUnknownNamespace() {
        NativeAdapterRegistry registry = new NativeAdapterRegistry(
                List.of(new AssemblyBridgeAdapter())
        );

        assertThat(registry.supports("unknown"))
                .isFalse();

        assertThat(registry.find("unknown"))
                .isEmpty();
    }

    @Test
    void rejectsDuplicateNamespace() {
        assertThatThrownBy(() -> new NativeAdapterRegistry(
                List.of(
                        new AssemblyBridgeAdapter(),
                        new AssemblyBridgeAdapter()
                )
        ))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("Duplicate native adapter namespace: assembly");
    }

    @Test
    void rejectsBlankNamespace() {
        assertThatThrownBy(() -> new NativeAdapterRegistry(
                List.of(new BlankNamespaceAdapter())
        ))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("Adapter namespace must not be blank");
    }

    @Test
    void rejectsNullAdapter() {
        assertThatThrownBy(() -> new NativeAdapterRegistry(
                Arrays.asList((BridgeTargetAdapter) null)
        ))
                .isInstanceOf(NullPointerException.class)
                .hasMessageContaining("adapter must not be null");
    }

    private static final class BlankNamespaceAdapter
            implements BridgeTargetAdapter {

        @Override
        public String namespace() {
            return "";
        }

        @Override
        public boolean supports(String namespace) {
            return false;
        }

        @Override
        public Map<String, Object> adapt(Map<String, Object> nativeConfiguration) {
            return Map.of();
        }

        @Override
        public void validate(NativeYamlFile file) {
        }

        @Override
        public String describe(NativeYamlFile file) {
            return "blank adapter";
        }
    }
}