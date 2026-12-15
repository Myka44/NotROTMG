package com.notrotmg.server;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.util.Objects;

import com.notrotmg.server.interprator.ServerCommandInterpreter;

final class ServerCommandLine implements Runnable {
    private final BufferedReader input;
    private final PrintStream output;
    private final ServerCommandInterpreter interpreter;

    ServerCommandLine(AuthoritativeGameWorld world, InputStream input, PrintStream output) {
        this.input = new BufferedReader(new InputStreamReader(
                Objects.requireNonNull(input), StandardCharsets.UTF_8));
        this.output = Objects.requireNonNull(output);
        interpreter = new ServerCommandInterpreter(Objects.requireNonNull(world));
    }

    @Override
    public void run() {
        try {
            String line;
            while ((line = input.readLine()) != null) {
                String result = interpreter.interpret(line);
                if (!result.isEmpty()) {
                    output.println(result);
                }
            }
        } catch (IOException exception) {
            output.println("Server command input stopped: " + exception.getMessage());
        }
    }
}