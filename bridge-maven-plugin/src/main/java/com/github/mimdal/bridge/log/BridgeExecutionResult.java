package com.github.mimdal.bridge.log;

public final class BridgeExecutionResult {

    private int executed;
    private int skipped;
    private int failed;

    public void incrementExecuted() {
        executed++;
    }

    public void incrementSkipped() {
        skipped++;
    }

    public void incrementFailed() {
        failed++;
    }

    public int executed() {
        return executed;
    }

    public int skipped() {
        return skipped;
    }

    public int failed() {
        return failed;
    }
}