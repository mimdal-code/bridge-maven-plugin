package com.github.mimdal.bridge.serialization;

import com.github.mimdal.bridge.error.BridgeException;

public class SerializationException extends BridgeException {

    private final String path;

    public SerializationException(String path, String message) {
        super(message);
        this.path = path;
    }

    public SerializationException(String path, String message, Throwable cause) {
        super(message, cause);
        this.path = path;
    }

    public String path() {
        return path;
    }
}