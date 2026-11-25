package com.github.mimdal.bridge.execution;

import com.github.mimdal.bridge.error.BridgeException;

public final class ExecutionPolicy {

    public enum Policy {
        FAIL,
        SKIP
    }

    private final Policy policy;

    public ExecutionPolicy(Policy policy) {
        this.policy = policy;
    }

    public Policy policy() {
        return policy;
    }

    public void validate() {
        if (policy == Policy.FAIL) {
            throw new BridgeException("Execution policy is FAIL");
        }
    }
}