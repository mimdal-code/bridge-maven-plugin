package com.github.mimdal.bridge.log;

import org.apache.maven.plugin.logging.Log;

import java.util.List;

public final class BridgeLogger {

    private static final String REPORT_DIVIDER = "***************************************************";

    private final Log log;

    public BridgeLogger(Log log) {
        this.log = log;
    }

    public void targetsLoaded(int count, String bridgeDirectory) {
        log.info("Loaded " + count + " Bridge target(s) from " + bridgeDirectory);
    }

    public void phaseTargetsSelected(String executionPhase, List<String> targetDescriptions) {
        StringBuilder message = new StringBuilder();
        message.append("Phase '")
                .append(executionPhase)
                .append("' selected ")
                .append(targetDescriptions.size())
                .append(" target(s):\n");

        for (int index = 0; index < targetDescriptions.size(); index++) {
            message.append(index + 1)
                    .append(". ")
                    .append(targetDescriptions.get(index));

            if (index < targetDescriptions.size() - 1) {
                message.append('\n');
            }
        }

        log.info(message.toString());
    }

    public void targetStarted(String title) {
        log.info("Starting " + title);
    }

    public void targetCompleted(String title, long elapsedMillis) {
        log.info("Completed " + title + " in " + formatDuration(elapsedMillis));
    }

    public void targetSkipped(String title, String reason) {
        log.info("Skipped " + title + ": " + reason);
    }

    public void targetFailed(String title, String reason) {
        log.error("Failed " + title + ": " + reason);
    }

    public void runStarted(String executionPhase, int targetCount) {
        String message = "\n\n %%%%%%%%%%%%%%%%% Starting Bridge RUN for phase '" + executionPhase + "' with " + targetCount + " target(s)  %%%%%%%%%%%%%%%%% \n";

        log.info(message);
    }

    public void runCompleted(
            String executionPhase,
            int executed,
            int skipped,
            int failed,
            long elapsedMillis
    ) {
        log.info("END of Bridge RUN --- Phase '" + executionPhase + "' completed: "
                + executed + " executed, "
                + skipped + " skipped, "
                + failed + " failed"
                + " in " + formatDuration(elapsedMillis) + "\n\n") ;
    }

    public void reportStarted(String goal, int targetCount) {
        String message = "\nBridge " + goal + "\n"
                + REPORT_DIVIDER + "\n"
                + "Starting Bridge " + goal
                + " for " + targetCount + " target(s)\n";

        log.info(message);
    }

    public void reportCompleted(String goal, long elapsedMillis, String report) {
        String message = "Completed Bridge " + goal
                + " in " + formatDuration(elapsedMillis);

        if (report != null && !report.isBlank()) {
            message += "\n\n" + report;
        }

        message += "\n\n"
                + REPORT_DIVIDER + "\n"
                + "Bridge " + goal + " completed\n"
                + REPORT_DIVIDER + "\n";

        log.info(message);
    }

    private String formatDuration(long elapsedMillis) {
        if (elapsedMillis < 1_000) {
            return elapsedMillis + " ms";
        }

        return String.format("%.1f s", elapsedMillis / 1_000.0);
    }
}