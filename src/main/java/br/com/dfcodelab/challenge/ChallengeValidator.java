package br.com.dfcodelab.challenge;

import br.com.dfcodelab.lang.ast.Program;
import br.com.dfcodelab.lang.interpreter.IOHandler;
import br.com.dfcodelab.lang.interpreter.Interpreter;
import br.com.dfcodelab.lang.parser.ParserFacade;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;

public class ChallengeValidator {

    public record Result(boolean passed, String expected, String actual, List<String> input) {}

    public List<Result> validate(String source, Challenge challenge, long timeout) {
        List<Result> results = new ArrayList<>();

        for (TestCase tc : challenge.testCases()) {
            Result result = runTestCase(source, tc, timeout);
            results.add(result);
        }

        return results;
    }

    private Result runTestCase(String source, TestCase tc, long timeout) {
        try {
            Program program = ParserFacade.parse(source, (String) null);
            List<String> output = new ArrayList<>();
            Iterator<String> inputIter = tc.input().iterator();

            IOHandler io = new IOHandler() {
                @Override
                public void write(String text) { output.add(text); }
                @Override
                public void writeln(String text) { output.add(text); }
                @Override
                public String read(String prompt) {
                    return inputIter.hasNext() ? inputIter.next() : "";
                }
                @Override
                public void clear() { output.clear(); }
            };

            Interpreter interpreter = new Interpreter(program, io);
            interpreter.setTimeout(timeout);
            interpreter.execute(Interpreter.ExecutionMode.RUN);

            String expected = String.join("\n", tc.expectedOutput()).trim();
            String actual = String.join("\n", output).trim();
            boolean passed = expected.equalsIgnoreCase(actual);

            return new Result(passed, expected, actual, tc.input());
        } catch (Exception e) {
            return new Result(false,
                    String.join("\n", tc.expectedOutput()),
                    "Erro: " + e.getMessage(),
                    tc.input());
        }
    }
}
