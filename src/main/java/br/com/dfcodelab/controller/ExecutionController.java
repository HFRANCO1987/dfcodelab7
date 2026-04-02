package br.com.dfcodelab.controller;

import br.com.dfcodelab.config.AppConfig;
import br.com.dfcodelab.lang.ast.Program;
import br.com.dfcodelab.lang.interpreter.*;
import br.com.dfcodelab.lang.parser.ParserFacade;
import br.com.dfcodelab.lang.types.PortugolValue;

import java.util.*;
import java.util.concurrent.BlockingQueue;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.concurrent.LinkedBlockingQueue;

public class ExecutionController {

    private final DebugController debugController = new DebugController();
    private final List<String> consoleOutput = new CopyOnWriteArrayList<>();
    private final BlockingQueue<String> inputQueue = new LinkedBlockingQueue<>();
    private volatile String errorMessage = null;
    private volatile boolean waitingForInput = false;
    private volatile String pendingFragment = "";
    private volatile int stepCount = 0;
    private volatile long startTimeMs = 0;

    public DebugController getDebugController() { return debugController; }
    public List<String> getConsoleOutput() {
        var out = new ArrayList<>(consoleOutput);
        String runtimeErr = debugController.getLastError();
        if (runtimeErr != null && out.stream().noneMatch(l -> l.contains(runtimeErr))) {
            out.add("[!] " + runtimeErr);
        }
        return out;
    }
    public String getErrorMessage() {
        if (errorMessage != null) return errorMessage;
        return debugController.getLastError();
    }
    public boolean isWaitingForInput() { return waitingForInput; }
    public int getStepCount() { return stepCount; }

    public void clearError() { errorMessage = null; }

    public int getHistorySize() {
        return debugController.getHistory().size();
    }

    public int getHistoryPosition() {
        var history = debugController.getHistory();
        return history.isEmpty() ? 0 : history.size();
    }

    public void run(String source, ParserFacade.Syntax syntax, AppConfig config) {
        consoleOutput.clear();
        pendingFragment = "";
        errorMessage = null;
        inputQueue.clear();
        stepCount = 0;
        startTimeMs = System.currentTimeMillis();
        try {
            Program program = ParserFacade.parse(source, syntax);

            IOHandler io = createIOHandler();
            debugController.load(program, io, config.getMaxHistory(), config.getTimeout());
            debugController.setSpeed(config.getSpeed());
            debugController.play();
        } catch (ParserFacade.ParseException e) {
            errorMessage = e.getMessage();
            consoleOutput.add("[!] " + e.getMessage());
        } catch (Exception e) {
            errorMessage = "Erro: " + e.getMessage();
            consoleOutput.add("[!] " + e.getMessage());
        }
    }

    public void step(String source, ParserFacade.Syntax syntax, AppConfig config) {
        if (debugController.getState() == DebugController.State.PAUSED) {
            debugController.step();
            stepCount++;
            return;
        }
        consoleOutput.clear();
        pendingFragment = "";
        errorMessage = null;
        inputQueue.clear();
        stepCount = 0;
        startTimeMs = System.currentTimeMillis();
        try {
            Program program = ParserFacade.parse(source, syntax);
            IOHandler io = createIOHandler();
            debugController.load(program, io, config.getMaxHistory(), config.getTimeout());
            debugController.step();
            stepCount = 1;
        } catch (ParserFacade.ParseException e) {
            errorMessage = e.getMessage();
            consoleOutput.add("[!] " + e.getMessage());
        } catch (Exception e) {
            errorMessage = "Erro: " + e.getMessage();
            consoleOutput.add("[!] " + e.getMessage());
        }
    }

    /** Mensagem pós-execução (ex.: validação de desafio). */
    public void appendConsoleLine(String line) {
        consoleOutput.add(line);
    }

    public void stepOver() {
        debugController.stepOver();
        stepCount++;
    }

    public void back() {
        debugController.back();
        if (stepCount > 0) stepCount--;
    }

    public void stop() {
        debugController.stop();
    }

    public void submitInput(String input) {
        inputQueue.offer(input);
    }

    public int getCurrentLine() { return debugController.getCurrentLine(); }
    public Map<String, PortugolValue> getVariables() { return debugController.getVariables(); }
    public Map<String, DebugController.ScopedVariable> getVariablesWithScope() { return debugController.getVariablesWithScope(); }

    public String getStateLabel() {
        return switch (debugController.getState()) {
            case IDLE -> "\u23F9 Parado";
            case RUNNING -> waitingForInput ? "\u2328 Aguardando entrada" : "\u25B6 Executando";
            case PAUSED -> "\u23F8 Pausado [passo " + stepCount + "]";
            case FINISHED -> {
                long elapsed = startTimeMs > 0 ? System.currentTimeMillis() - startTimeMs : 0;
                String runtimeErr = debugController.getLastError();
                if (runtimeErr != null) {
                    yield "\u2718 Erro (" + elapsed + "ms)";
                }
                yield "\u2714 Finalizado (" + elapsed + "ms)";
            }
        };
    }

    private IOHandler createIOHandler() {
        return new IOHandler() {
            @Override
            public void write(String text) {
                synchronized (consoleOutput) {
                    pendingFragment += text;
                }
            }

            @Override
            public void writeln(String text) {
                synchronized (consoleOutput) {
                    consoleOutput.add("[out] " + pendingFragment + text);
                    pendingFragment = "";
                }
            }

            @Override
            public String read(String prompt) {
                synchronized (consoleOutput) {
                    if (!pendingFragment.isEmpty()) {
                        consoleOutput.add(pendingFragment);
                        pendingFragment = "";
                    }
                }
                if (!prompt.isEmpty()) consoleOutput.add("[out] " + prompt);
                waitingForInput = true;
                try {
                    String input = inputQueue.take();
                    consoleOutput.add("[in] " + input);
                    return input;
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                    return "";
                } finally {
                    waitingForInput = false;
                }
            }

            @Override
            public void clear() {
                consoleOutput.clear();
                pendingFragment = "";
            }
        };
    }
}
