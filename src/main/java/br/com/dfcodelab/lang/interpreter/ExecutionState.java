package br.com.dfcodelab.lang.interpreter;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

public record ExecutionState(
        int currentLine,
        Environment variables,
        List<String> callStack,
        List<String> consoleOutput,
        Instant timestamp
) {
    public static ExecutionState capture(int line, Environment env, List<String> callStack, List<String> output) {
        return new ExecutionState(
                line,
                env.snapshot(),
                new ArrayList<>(callStack),
                new ArrayList<>(output),
                Instant.now()
        );
    }
}
