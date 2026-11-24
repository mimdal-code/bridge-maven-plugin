package com.github.mimdal.bridge.ui;

import org.jline.reader.LineReader;
import org.jline.reader.LineReaderBuilder;
import org.jline.terminal.Terminal;
import org.jline.terminal.TerminalBuilder;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.util.List;

public final class TerminalUi implements AutoCloseable {

    private final Terminal terminal;
    private final LineReader reader;
    private final boolean interactive;
    private final ColorScheme colors;

    public TerminalUi(boolean interactive) {
        this.interactive = interactive;

        try {
            this.terminal = TerminalBuilder.builder()
                    .system(true)
                    .build();

            this.reader = LineReaderBuilder.builder()
                    .terminal(terminal)
                    .build();

            this.colors = ColorScheme.defaultScheme();
        } catch (IOException e) {
            throw new UncheckedIOException(
                    "Unable to initialize terminal",
                    e
            );
        }
    }

    public boolean interactive() {
        return interactive;
    }

    public void clear() {
        if (!interactive) {
            return;
        }

        terminal.writer().print("\u001B[H\u001B[2J");
        terminal.writer().flush();
    }

    public void title(String text) {
        println("");
        println(colors.bold(colors.cyan(text)));
        println(colors.cyan("=".repeat(text.length())));
        println("");
    }

    public void muted(String text) {
        println(colors.dim(text));
    }

    public void info(String text) {
        println(colors.blue(text));
    }

    public void success(String text) {
        println(colors.bold(colors.green("✔ " + text)));
    }

    public void warning(String text) {
        println(colors.bold(colors.yellow("⚠ " + text)));
    }

    public void error(String text) {
        println(colors.bold(colors.red("✖ " + text)));
    }

    public String prompt(String question) {
        return reader.readLine(question + " ");
    }

    public int select(String question, List<String> options) {
        println(question);

        for (int index = 0; index < options.size(); index++) {
            println("  " + (index + 1) + ". " + options.get(index));
        }

        while (true) {
            String answer = reader.readLine(
                    "Select [1-" + options.size() + "]: "
            );

            try {
                int choice = Integer.parseInt(answer.trim());

                if (choice >= 1 && choice <= options.size()) {
                    return choice - 1;
                }
            } catch (NumberFormatException ignored) {
                // Ask again.
            }

            warning(
                    "Please enter a number between 1 and " + options.size()
            );
        }
    }

    public void waitForEnter() {
        if (!interactive) {
            return;
        }

        reader.readLine("Press Enter to continue...");
    }

    public void println(String message) {
        terminal.writer().println(message);
        terminal.writer().flush();
    }

    @Override
    public void close() {
        try {
            terminal.close();
        } catch (IOException e) {
            throw new UncheckedIOException(
                    "Unable to close terminal",
                    e
            );
        }
    }
}