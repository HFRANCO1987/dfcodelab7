package br.com.dfcodelab.lang.interpreter;

import br.com.dfcodelab.lang.ast.Program;
import br.com.dfcodelab.lang.types.PortugolValue;

import java.util.*;

public class DebugController {

    public enum State { IDLE, RUNNING, PAUSED, FINISHED }

    private Interpreter interpreter;
    private Thread executionThread;
    private State state = State.IDLE;
    private double speed = 1.0;
    private Runnable onStateChanged;
    private volatile String lastError = null;
    private volatile int lastErrorLine = -1;

    public void setOnStateChanged(Runnable listener) { this.onStateChanged = listener; }
    public State getState() { return state; }
    public double getSpeed() { return speed; }
    public String getLastError() { return lastError; }

    /** Linha do editor (1-based) do ultimo erro de execucao, ou -1. */
    public int getLastErrorLine() { return lastErrorLine; }

    public void setSpeed(double speed) {
        this.speed = Math.max(0.5, Math.min(5.0, speed));
    }

    public void load(Program program, IOHandler ioHandler, int maxHistory, long timeout) {
        stop();
        lastError = null;
        lastErrorLine = -1;
        interpreter = new Interpreter(program, ioHandler);
        interpreter.setMaxHistory(maxHistory);
        interpreter.setTimeout(timeout);
        interpreter.setOnStateChanged(() -> {
            if (interpreter.isPaused()) state = State.PAUSED;
            else if (interpreter.isStopped()) state = State.FINISHED;
            else state = State.RUNNING;
            notifyStateChanged();
        });
        state = State.IDLE;
        notifyStateChanged();
    }

    public void play() {
        if (interpreter == null) return;
        if (state == State.PAUSED) {
            interpreter.resume();
            state = State.RUNNING;
            notifyStateChanged();
            return;
        }
        if (state == State.IDLE || state == State.FINISHED) {
            lastError = null;
            lastErrorLine = -1;
            state = State.RUNNING;
            notifyStateChanged();
            executionThread = new Thread(() -> {
                try {
                    interpreter.execute(Interpreter.ExecutionMode.RUN);
                } catch (Exception e) {
                    lastError = e.getMessage();
                    lastErrorLine = interpreter != null ? interpreter.getLastErrorLine() : -1;
                } finally {
                    state = State.FINISHED;
                    notifyStateChanged();
                }
            }, "dfcodelab-interpreter");
            executionThread.setDaemon(true);
            executionThread.start();
        }
    }

    public void step() {
        if (interpreter == null) return;
        if (state == State.PAUSED) {
            interpreter.step();
            return;
        }
        if (state == State.IDLE || state == State.FINISHED) {
            lastError = null;
            lastErrorLine = -1;
            state = State.RUNNING;
            executionThread = new Thread(() -> {
                try {
                    interpreter.execute(Interpreter.ExecutionMode.STEP);
                } catch (Exception e) {
                    lastError = e.getMessage();
                    lastErrorLine = interpreter != null ? interpreter.getLastErrorLine() : -1;
                } finally {
                    if (interpreter.isStopped() || lastError != null) {
                        state = State.FINISHED;
                        notifyStateChanged();
                    }
                }
            }, "dfcodelab-interpreter");
            executionThread.setDaemon(true);
            executionThread.start();
        }
    }

    public void stepOver() {
        if (interpreter == null || state != State.PAUSED) return;
        interpreter.stepOver();
    }

    public void stepInto() {
        if (interpreter == null || state != State.PAUSED) return;
        interpreter.stepInto();
    }

    public ExecutionState back() {
        if (interpreter == null) return null;
        return interpreter.back();
    }

    public void stop() {
        if (interpreter != null) {
            interpreter.stop();
        }
        if (executionThread != null && executionThread.isAlive()) {
            executionThread.interrupt();
            try { executionThread.join(1000); } catch (InterruptedException ignored) {}
        }
        state = State.IDLE;
        notifyStateChanged();
    }

    public void toggleBreakpoint(int line) {
        if (interpreter != null) interpreter.toggleBreakpoint(line);
    }

    public Set<Integer> getBreakpoints() {
        return interpreter != null ? interpreter.getBreakpoints() : Set.of();
    }

    public int getCurrentLine() {
        return interpreter != null ? interpreter.getCurrentLine() : 0;
    }

    public List<String> getConsoleOutput() {
        return interpreter != null ? interpreter.getConsoleOutput() : List.of();
    }

    public record ScopedVariable(PortugolValue value, String scope) {}

    public Map<String, PortugolValue> getVariables() {
        if (interpreter == null || interpreter.getEnvironment() == null) return Map.of();
        return interpreter.getEnvironment().allVariables();
    }

    public Map<String, ScopedVariable> getVariablesWithScope() {
        if (interpreter == null || interpreter.getEnvironment() == null) return Map.of();
        Environment global = interpreter.getEnvironment();
        Environment current = interpreter.getCurrentEnvironment();

        Map<String, ScopedVariable> result = new LinkedHashMap<>();
        for (var entry : global.localVariables().entrySet()) {
            result.put(entry.getKey(), new ScopedVariable(entry.getValue(), "GLOBAL"));
        }
        if (current != null && current != global) {
            for (var entry : current.localVariables().entrySet()) {
                result.put(entry.getKey(), new ScopedVariable(entry.getValue(), "LOCAL"));
            }
        }
        return result;
    }

    public List<ExecutionState> getHistory() {
        return interpreter != null ? interpreter.getHistory() : List.of();
    }

    private void notifyStateChanged() {
        if (onStateChanged != null) onStateChanged.run();
    }
}
