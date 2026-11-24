package com.github.mimdal.bridge.ui;

public final class ColorScheme {

    private final boolean enabled;

    private ColorScheme(boolean enabled) {
        this.enabled = enabled;
    }

    public static ColorScheme defaultScheme() {
        return new ColorScheme(true);
    }

    public static ColorScheme disabled() {
        return new ColorScheme(false);
    }

    public String red(String text) {
        return color("\u001B[31m", text);
    }

    public String green(String text) {
        return color("\u001B[32m", text);
    }

    public String yellow(String text) {
        return color("\u001B[33m", text);
    }

    public String blue(String text) {
        return color("\u001B[34m", text);
    }

    public String cyan(String text) {
        return color("\u001B[36m", text);
    }

    public String bold(String text) {
        return color("\u001B[1m", text);
    }

    public String dim(String text) {
        return color("\u001B[2m", text);
    }

    private String color(String code, String text) {
        if (!enabled) {
            return text;
        }

        return code + text + "\u001B[0m";
    }
}