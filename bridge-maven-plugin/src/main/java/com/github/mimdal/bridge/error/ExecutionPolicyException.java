package com.github.mimdal.bridge.error;

public class ExecutionPolicyException extends BridgeException {

    public ExecutionPolicyException(String message) {
        super(message);
    }

    public ExecutionPolicyException(String message, Throwable cause) {
        super(message, cause);
    }
}