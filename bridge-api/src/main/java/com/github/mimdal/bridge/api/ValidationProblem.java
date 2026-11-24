package com.github.mimdal.bridge.api;

public record ValidationProblem(
        String path,
        String message
) {
}