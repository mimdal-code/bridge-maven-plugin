package com.github.mimdal.bridge.bridgefile;

public final class PhaseMatcher {

    public boolean matches(String lifecyclePhase, BridgeFile file) {
        return file.plugin().phase().equals(lifecyclePhase);
    }
}