package com.github.mimdal.bridge.error;

import com.github.mimdal.bridge.serialization.SerializationException;
import org.apache.maven.plugin.MojoFailureException;

public final class BridgeErrorReporter {

    private BridgeErrorReporter() {
    }

    public static MojoFailureException failure(
            String bridgeFile,
            Exception exception
    ) {
        StringBuilder message = new StringBuilder();

        message.append("Bridge configuration failed.\n");
        message.append("Bridge file: ").append(bridgeFile).append("\n");

        if (exception instanceof SerializationException serializationException) {
            message.append("Configuration path: ")
                    .append(serializationException.path())
                    .append("\n");
        }

        message.append("Problem: ")
                .append(exception.getMessage());

        return new MojoFailureException(message.toString(), exception);
    }
}