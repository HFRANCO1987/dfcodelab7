package br.com.dfcodelab.lang.interpreter;

import br.com.dfcodelab.lang.ast.*;
import br.com.dfcodelab.lang.types.PortugolType;
import br.com.dfcodelab.lang.types.PortugolValue;

import java.util.*;
import java.util.concurrent.atomic.AtomicBoolean;

public class Interpreter {

    private final Program program;
    private final IOHandler ioHandler;
    private Environment globalEnv;
    private volatile Environment currentEnv;
    private final Map<String, FunctionDecl> functionTable = new HashMap<>();
    private final List<String> callStack = new ArrayList<>();
    private final List<String> consoleOutput = new ArrayList<>();
    private final List<ExecutionState> history = new ArrayList<>();
    private int maxHistory = 100;
    private int currentLine = 0;
    /** Linha do ultimo erro em tempo de execucao (ex.: leia); -1 se nenhum. */
    private int lastErrorLine = -1;
    private final AtomicBoolean paused = new AtomicBoolean(false);
    private final AtomicBoolean stopped = new AtomicBoolean(false);
    private final Set<Integer> breakpoints = new HashSet<>();
    private ExecutionMode mode = ExecutionMode.RUN;
    private boolean stepComplete = false;
    private int stepOverDepth = -1;
    private Runnable onStateChanged;
    private long timeout = 5000;
    private long startTime;

    public enum ExecutionMode { RUN, STEP, STEP_OVER, STEP_INTO }

    private static class ReturnException extends RuntimeException {
        final PortugolValue value;
        ReturnException(PortugolValue value) {
            super(null, null, true, false);
            this.value = value;
        }
    }

    public Interpreter(Program program, IOHandler ioHandler) {
        this.program = program;
        this.ioHandler = ioHandler;
    }

    public void setOnStateChanged(Runnable listener) { this.onStateChanged = listener; }
    public void setTimeout(long ms) { this.timeout = ms; }
    public void setMaxHistory(int max) { this.maxHistory = max; }
    public void setBreakpoints(Set<Integer> bp) { breakpoints.clear(); breakpoints.addAll(bp); }
    public void toggleBreakpoint(int line) {
        if (!breakpoints.remove(line)) breakpoints.add(line);
    }
    public Set<Integer> getBreakpoints() { return Collections.unmodifiableSet(breakpoints); }
    public int getCurrentLine() { return currentLine; }

    public int getLastErrorLine() { return lastErrorLine; }
    public List<String> getConsoleOutput() { return Collections.unmodifiableList(consoleOutput); }
    public List<ExecutionState> getHistory() { return Collections.unmodifiableList(history); }
    public Environment getEnvironment() { return globalEnv; }
    public Environment getCurrentEnvironment() { return currentEnv != null ? currentEnv : globalEnv; }
    public boolean isStopped() { return stopped.get(); }
    public boolean isPaused() { return paused.get(); }

    public void execute(ExecutionMode execMode) {
        this.mode = execMode;
        this.stopped.set(false);
        this.paused.set(false);
        this.stepComplete = false;
        this.startTime = System.currentTimeMillis();
        this.lastErrorLine = -1;

        globalEnv = new Environment();
        functionTable.clear();
        callStack.clear();

        for (var func : program.functions()) {
            functionTable.put(func.name(), func);
        }

        declareVariables(program.variables(), globalEnv);
        callStack.add("principal");

        try {
            executeBlock(program.body(), globalEnv);
        } catch (ReturnException ignored) {
        } catch (StopException ignored) {
        }

        stopped.set(true);
        notifyStateChanged();
    }

    public void step() {
        mode = ExecutionMode.STEP;
        stepComplete = false;
        paused.set(false);
    }

    public void stepOver() {
        mode = ExecutionMode.STEP_OVER;
        stepOverDepth = callStack.size();
        stepComplete = false;
        paused.set(false);
    }

    public void stepInto() {
        mode = ExecutionMode.STEP_INTO;
        stepComplete = false;
        paused.set(false);
    }

    public void resume() {
        mode = ExecutionMode.RUN;
        paused.set(false);
    }

    public void stop() {
        stopped.set(true);
    }

    public ExecutionState back() {
        if (history.size() > 1) {
            history.remove(history.size() - 1);
            return history.get(history.size() - 1);
        }
        return history.isEmpty() ? null : history.get(0);
    }

    private void checkpoint(int line) {
        this.currentLine = line;
        checkTimeout();
        if (stopped.get()) throw new StopException();

        var state = ExecutionState.capture(line, globalEnv, callStack, consoleOutput);
        if (history.size() >= maxHistory) {
            history.remove(0);
        }
        history.add(state);

        if (mode == ExecutionMode.STEP || mode == ExecutionMode.STEP_INTO) {
            paused.set(true);
            stepComplete = true;
        } else if (mode == ExecutionMode.STEP_OVER && callStack.size() <= stepOverDepth) {
            paused.set(true);
            stepComplete = true;
        } else if (mode == ExecutionMode.RUN && breakpoints.contains(line)) {
            paused.set(true);
        }

        notifyStateChanged();

        while (paused.get() && !stopped.get()) {
            try { Thread.sleep(50); } catch (InterruptedException e) { Thread.currentThread().interrupt(); break; }
        }
        if (stopped.get()) throw new StopException();
    }

    private void checkTimeout() {
        if (mode == ExecutionMode.STEP || mode == ExecutionMode.STEP_INTO || mode == ExecutionMode.STEP_OVER) {
            return;
        }
        if (System.currentTimeMillis() - startTime > timeout) {
            throw new RuntimeException("Tempo limite excedido (" + timeout + "ms)");
        }
    }

    private void declareVariables(List<VarDecl> vars, Environment env) {
        for (var decl : vars) {
            for (String name : decl.names()) {
                if (decl.type() == PortugolType.VETOR && !decl.dimensions().isEmpty()) {
                    env.define(name, PortugolValue.ofVetor(
                            decl.elementType() != null ? decl.elementType() : PortugolType.INTEIRO,
                            decl.dimensions().get(0)));
                } else if (decl.type() == PortugolType.MATRIZ && decl.dimensions().size() >= 2) {
                    env.define(name, PortugolValue.ofMatriz(
                            decl.elementType() != null ? decl.elementType() : PortugolType.INTEIRO,
                            decl.dimensions().get(0), decl.dimensions().get(1)));
                } else {
                    env.define(name, decl.type());
                }
            }
        }
    }

    private void executeBlock(Block block, Environment env) {
        for (var stmt : block.statements()) {
            executeStatement(stmt, env);
        }
    }

    private void executeStatement(ASTNode node, Environment env) {
        if (stopped.get()) throw new StopException();
        currentEnv = env;
        checkpoint(node.line());

        switch (node) {
            case Assignment a -> executeAssignment(a, env);
            case IfStatement s -> executeIf(s, env);
            case WhileStatement s -> executeWhile(s, env);
            case ForStatement s -> executeFor(s, env);
            case RepeatStatement s -> executeRepeat(s, env);
            case SwitchStatement s -> executeSwitch(s, env);
            case ReadStatement s -> executeRead(s, env);
            case WriteStatement s -> executeWrite(s, env);
            case ReturnStatement s -> {
                PortugolValue val = s.value() != null ? evaluate(s.value(), env) : null;
                throw new ReturnException(val);
            }
            case FunctionCall fc -> callFunction(fc, env);
            case Block b -> executeBlock(b, env);
            default -> {}
        }
    }

    private void executeAssignment(Assignment a, Environment env) {
        PortugolValue val = evaluate(a.value(), env);
        if (a.isArrayAssignment()) {
            PortugolValue arr = env.get(a.variable());
            if (a.indices().size() == 1) {
                int idx = (int) evaluate(a.indices().get(0), env).asInteiro();
                arr.asVetor()[idx] = val;
            } else if (a.indices().size() == 2) {
                int r = (int) evaluate(a.indices().get(0), env).asInteiro();
                int c = (int) evaluate(a.indices().get(1), env).asInteiro();
                arr.asMatriz()[r][c] = val;
            }
        } else {
            env.set(a.variable(), val);
        }
    }

    private void executeIf(IfStatement s, Environment env) {
        if (evaluate(s.condition(), env).isTruthy()) {
            executeBlock(s.thenBlock(), env);
        } else if (s.elseBlock() != null) {
            executeBlock(s.elseBlock(), env);
        }
    }

    private void executeWhile(WhileStatement s, Environment env) {
        while (evaluate(s.condition(), env).isTruthy()) {
            checkTimeout();
            executeBlock(s.body(), env);
        }
    }

    private void executeFor(ForStatement s, Environment env) {
        PortugolValue startVal = evaluate(s.start(), env);
        PortugolValue endVal = evaluate(s.end(), env);
        PortugolValue stepVal = evaluate(s.step(), env);

        long start = startVal.asInteiro();
        long end = endVal.asInteiro();
        long step = stepVal.asInteiro();

        env.set(s.variable(), PortugolValue.ofInteiro(start));

        if (step > 0) {
            for (long i = start; i <= end; i += step) {
                checkTimeout();
                env.set(s.variable(), PortugolValue.ofInteiro(i));
                executeBlock(s.body(), env);
            }
        } else if (step < 0) {
            for (long i = start; i >= end; i += step) {
                checkTimeout();
                env.set(s.variable(), PortugolValue.ofInteiro(i));
                executeBlock(s.body(), env);
            }
        }
    }

    private void executeRepeat(RepeatStatement s, Environment env) {
        do {
            checkTimeout();
            executeBlock(s.body(), env);
        } while (!evaluate(s.condition(), env).isTruthy());
    }

    private void executeSwitch(SwitchStatement s, Environment env) {
        PortugolValue val = evaluate(s.expression(), env);
        boolean matched = false;
        for (var c : s.cases()) {
            for (var caseVal : c.values()) {
                if (evaluate(caseVal, env).toString().equals(val.toString())) {
                    executeBlock(c.body(), env);
                    matched = true;
                    break;
                }
            }
            if (matched) break;
        }
        if (!matched && s.defaultBlock() != null) {
            executeBlock(s.defaultBlock(), env);
        }
    }

    private void executeRead(ReadStatement s, Environment env) {
        int stmtLine = s.line();
        for (String var : s.variables()) {
            String raw = ioHandler.read("");
            PortugolValue current = env.get(var);
            env.set(var, parseLeiaValue(raw, current.type(), var, stmtLine));
        }
    }

    private static String leiaTipoHumanizado(PortugolType type) {
        return switch (type) {
            case INTEIRO -> "um numero inteiro (ex.: 10 ou -3, sem letras)";
            case REAL -> "um numero real (ex.: 3.14; use ponto como separador decimal)";
            case CARACTERE -> "texto (qualquer sequencia de caracteres)";
            case LOGICO -> "verdadeiro ou falso (ou v / f)";
            default -> "valor do tipo " + type.displayName();
        };
    }

    private static String amostraEntrada(String trimmed) {
        if (trimmed.isEmpty()) {
            return "(vazio)";
        }
        String s = trimmed.replace("\n", "\\n");
        if (s.length() > 28) {
            return s.substring(0, 26) + "..";
        }
        return s;
    }

    private PortugolValue parseLeiaValue(String raw, PortugolType type, String varName, int stmtLine) {
        String t = raw.trim();
        try {
            return switch (type) {
                case INTEIRO -> PortugolValue.ofInteiro(Long.parseLong(t));
                case REAL -> PortugolValue.ofReal(Double.parseDouble(t.replace(',', '.')));
                case CARACTERE -> PortugolValue.ofCaractere(raw);
                case LOGICO -> PortugolValue.ofLogico(
                        t.equalsIgnoreCase("verdadeiro") || t.equalsIgnoreCase("v"));
                default -> PortugolValue.ofCaractere(raw);
            };
        } catch (NumberFormatException e) {
            lastErrorLine = stmtLine;
            throw new RuntimeException(String.format(
                    "Entrada invalida em leia (linha %d), variavel '%s': \"%s\" nao e %s.",
                    stmtLine, varName, amostraEntrada(t), leiaTipoHumanizado(type)));
        }
    }

    /** VisualG: {@code : largura : casas}; usa ponto como separador decimal na saida. */
    private static String formatWriteArgument(PortugolValue v, WriteArgument wa) {
        if (!wa.hasFormat()) {
            return v.toString();
        }
        int decimals = wa.decimalPlaces();
        if (decimals < 0) {
            decimals = 0;
        }
        double d;
        if (v.type() == PortugolType.INTEIRO) {
            d = v.asInteiro();
        } else if (v.type() == PortugolType.REAL) {
            d = v.asReal();
        } else {
            return v.toString();
        }
        Integer fw = wa.fieldWidth();
        if (fw != null && fw > 0) {
            return String.format(Locale.US, "%" + fw + "." + decimals + "f", d);
        }
        return String.format(Locale.US, "%." + decimals + "f", d);
    }

    private void executeWrite(WriteStatement s, Environment env) {
        StringBuilder sb = new StringBuilder();
        for (WriteArgument wa : s.arguments()) {
            PortugolValue v = evaluate(wa.expression(), env);
            sb.append(formatWriteArgument(v, wa));
        }
        String text = sb.toString();
        if (s.newLine()) {
            ioHandler.writeln(text);
            consoleOutput.add(text);
        } else {
            ioHandler.write(text);
            if (!consoleOutput.isEmpty()) {
                int last = consoleOutput.size() - 1;
                consoleOutput.set(last, consoleOutput.get(last) + text);
            } else {
                consoleOutput.add(text);
            }
        }
    }

    private PortugolValue callFunction(FunctionCall fc, Environment env) {
        String name = fc.name();

        if (BuiltinFunctions.isBuiltin(name)) {
            List<PortugolValue> args = new ArrayList<>();
            for (var arg : fc.arguments()) {
                args.add(evaluate(arg, env));
            }
            return BuiltinFunctions.call(name, args, ioHandler);
        }

        FunctionDecl decl = functionTable.get(name);
        if (decl == null) throw new RuntimeException("Funcao nao encontrada: " + name);

        Environment funcEnv = new Environment(globalEnv);
        List<PortugolValue> argValues = new ArrayList<>();
        for (var arg : fc.arguments()) {
            argValues.add(evaluate(arg, env));
        }

        for (int i = 0; i < decl.parameters().size() && i < argValues.size(); i++) {
            funcEnv.define(decl.parameters().get(i).name(), argValues.get(i));
        }

        declareVariables(decl.localVars(), funcEnv);

        if (decl.returnType() != null) {
            funcEnv.define(name, decl.returnType());
        }

        callStack.add(name);
        try {
            executeBlock(decl.body(), funcEnv);
        } catch (ReturnException e) {
            callStack.remove(callStack.size() - 1);
            return e.value != null ? e.value : (decl.returnType() != null ? funcEnv.get(name) : null);
        }
        callStack.remove(callStack.size() - 1);
        return decl.returnType() != null ? funcEnv.get(name) : null;
    }

    public PortugolValue evaluate(Expression expr, Environment env) {
        checkTimeout();
        return switch (expr) {
            case Literal lit -> evaluateLiteral(lit);
            case VarRef ref -> env.get(ref.name());
            case ArrayAccess aa -> {
                PortugolValue arr = env.get(aa.name());
                if (aa.indices().size() == 1) {
                    int idx = (int) evaluate(aa.indices().get(0), env).asInteiro();
                    yield arr.asVetor()[idx];
                } else {
                    int r = (int) evaluate(aa.indices().get(0), env).asInteiro();
                    int c = (int) evaluate(aa.indices().get(1), env).asInteiro();
                    yield arr.asMatriz()[r][c];
                }
            }
            case BinaryExpr bin -> evaluateBinary(bin, env);
            case UnaryExpr un -> evaluateUnary(un, env);
            case FunctionCall fc -> {
                PortugolValue result = callFunction(fc, env);
                yield result != null ? result : PortugolValue.ofInteiro(0);
            }
        };
    }

    private PortugolValue evaluateLiteral(Literal lit) {
        Object v = lit.value();
        if (v instanceof Long l) return PortugolValue.ofInteiro(l);
        if (v instanceof Integer i) return PortugolValue.ofInteiro(i);
        if (v instanceof Double d) return PortugolValue.ofReal(d);
        if (v instanceof String s) return PortugolValue.ofCaractere(s);
        if (v instanceof Boolean b) return PortugolValue.ofLogico(b);
        return PortugolValue.ofInteiro(0);
    }

    private PortugolValue evaluateBinary(BinaryExpr bin, Environment env) {
        PortugolValue left = evaluate(bin.left(), env);
        PortugolValue right = evaluate(bin.right(), env);

        return switch (bin.operator()) {
            case "+" -> {
                if (left.type() == PortugolType.CARACTERE || right.type() == PortugolType.CARACTERE) {
                    yield PortugolValue.ofCaractere(left.toString() + right.toString());
                }
                if (left.type() == PortugolType.REAL || right.type() == PortugolType.REAL) {
                    yield PortugolValue.ofReal(left.toNumeric() + right.toNumeric());
                }
                yield PortugolValue.ofInteiro(left.asInteiro() + right.asInteiro());
            }
            case "-" -> {
                if (left.type() == PortugolType.REAL || right.type() == PortugolType.REAL)
                    yield PortugolValue.ofReal(left.toNumeric() - right.toNumeric());
                yield PortugolValue.ofInteiro(left.asInteiro() - right.asInteiro());
            }
            case "*" -> {
                if (left.type() == PortugolType.REAL || right.type() == PortugolType.REAL)
                    yield PortugolValue.ofReal(left.toNumeric() * right.toNumeric());
                yield PortugolValue.ofInteiro(left.asInteiro() * right.asInteiro());
            }
            case "/" -> PortugolValue.ofReal(left.toNumeric() / right.toNumeric());
            case "div" -> PortugolValue.ofInteiro(left.asInteiro() / right.asInteiro());
            case "%", "mod" -> PortugolValue.ofInteiro(left.asInteiro() % right.asInteiro());
            case "^" -> PortugolValue.ofReal(Math.pow(left.toNumeric(), right.toNumeric()));
            case "=", "==" -> PortugolValue.ofLogico(left.toString().equals(right.toString()));
            case "<>", "!=" -> PortugolValue.ofLogico(!left.toString().equals(right.toString()));
            case ">" -> PortugolValue.ofLogico(left.toNumeric() > right.toNumeric());
            case "<" -> PortugolValue.ofLogico(left.toNumeric() < right.toNumeric());
            case ">=" -> PortugolValue.ofLogico(left.toNumeric() >= right.toNumeric());
            case "<=" -> PortugolValue.ofLogico(left.toNumeric() <= right.toNumeric());
            case "e" -> PortugolValue.ofLogico(left.isTruthy() && right.isTruthy());
            case "ou" -> PortugolValue.ofLogico(left.isTruthy() || right.isTruthy());
            default -> throw new RuntimeException("Operador desconhecido: " + bin.operator());
        };
    }

    private PortugolValue evaluateUnary(UnaryExpr un, Environment env) {
        PortugolValue operand = evaluate(un.operand(), env);
        return switch (un.operator()) {
            case "-" -> {
                if (operand.type() == PortugolType.REAL) yield PortugolValue.ofReal(-operand.asReal());
                yield PortugolValue.ofInteiro(-operand.asInteiro());
            }
            case "nao", "!" -> PortugolValue.ofLogico(!operand.isTruthy());
            default -> operand;
        };
    }

    private void notifyStateChanged() {
        if (onStateChanged != null) onStateChanged.run();
    }

    private static class StopException extends RuntimeException {
        StopException() { super(null, null, true, false); }
    }
}
