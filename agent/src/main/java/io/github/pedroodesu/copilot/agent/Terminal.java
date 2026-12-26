package io.github.pedroodesu.copilot.agent;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.UncheckedIOException;

import org.springframework.stereotype.Component;

/** The person at the keyboard. */
@Component
public class Terminal {

    private final BufferedReader piped = new BufferedReader(new InputStreamReader(System.in));

    public void print(String text) {
        System.out.println(text);
    }

    /** Returns null when there is no more input. */
    public String ask(String prompt) {
        System.out.print(prompt);
        System.out.flush();
        // The console knows the keyboard charset, which matters on Windows
        if (System.console() != null) {
            return System.console().readLine();
        }
        try {
            return piped.readLine();
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }
}
