package com.github.mimdal.bridge.error;

public class TargetPluginResolutionException extends BridgeException {

    public TargetPluginResolutionException(String message) {
        super(message);
    }

    public TargetPluginResolutionException(String message, Throwable cause) {
        super(message, cause);
    }
}