package com.github.mimdal.bridge.bridgefile;

import com.github.mimdal.bridge.error.BridgeException;
import com.github.mimdal.bridge.execution.ExecutionPolicy;

import java.util.Map;

public final class ExecutionPolicyReader {

    public ExecutionPolicy read(BridgeFile file) {
        Object policy = OptionalBridgeValue.get(
                file.bridge(),
                "execution",
                "policy"
        );

        if (policy == null) {
            return new ExecutionPolicy(ExecutionPolicy.Policy.FAIL);
        }

        try {
            return new ExecutionPolicy(
                    ExecutionPolicy.Policy.valueOf(String.valueOf(policy).toUpperCase())
            );
        } catch (IllegalArgumentException e) {
            throw new BridgeException(
                    "Unknown execution policy: " + policy
            );
        }
    }

    private static final class OptionalBridgeValue {

        private OptionalBridgeValue() {
        }

        static Object get(
                Map<String, Object> bridge,
                String firstKey,
                String secondKey
        ) {
            if (bridge == null) {
                return null;
            }

            Object first = bridge.get(firstKey);

            if (!(first instanceof Map<?, ?> firstMap)) {
                return null;
            }

            return firstMap.get(secondKey);
        }
    }
}