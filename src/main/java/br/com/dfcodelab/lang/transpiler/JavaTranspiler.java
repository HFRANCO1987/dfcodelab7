package br.com.dfcodelab.lang.transpiler;

import br.com.dfcodelab.lang.ast.*;
import br.com.dfcodelab.lang.types.PortugolType;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

public class JavaTranspiler implements Transpiler {

    private int indent = 0;

    @Override
    public String getLanguageName() { return "Java"; }

    @Override
    public String transpile(Program program) {
        indent = 0;
        StringBuilder sb = new StringBuilder();
        sb.append("import java.util.Scanner;\n\n");

        String className = capitalize(program.name().replaceAll("[^a-zA-Z0-9]", ""));
        if (className.isEmpty()) className = "Programa";

        sb.append("public class ").append(className).append(" {\n");
        indent++;

        for (var func : program.functions()) {
            sb.append("\n");
            transpileFunction(sb, func);
        }

        sb.append("\n");
        sb.append(ind()).append("public static void main(String[] args) {\n");
        indent++;
        sb.append(ind()).append("Scanner sc = new Scanner(System.in);\n");

        for (var v : program.variables()) {
            transpileVarDecl(sb, v);
        }
        if (!program.variables().isEmpty()) sb.append("\n");

        transpileBlock(sb, program.body());

        sb.append(ind()).append("sc.close();\n");
        indent--;
        sb.append(ind()).append("}\n");

        indent--;
        sb.append("}\n");
        return sb.toString();
    }

    private void transpileFunction(StringBuilder sb, FunctionDecl func) {
        String returnType = func.returnType() != null ? javaType(func.returnType()) : "void";
        String params = func.parameters().stream()
                .map(p -> javaType(p.type()) + " " + p.name())
                .collect(Collectors.joining(", "));
        sb.append(ind()).append("public static ").append(returnType).append(" ")
                .append(func.name()).append("(").append(params).append(") {\n");
        indent++;
        for (var v : func.localVars()) transpileVarDecl(sb, v);
        transpileBlock(sb, func.body());
        indent--;
        sb.append(ind()).append("}\n");
    }

    private void transpileVarDecl(StringBuilder sb, VarDecl decl) {
        String type = javaType(decl.type());
        if (decl.type() == PortugolType.VETOR && !decl.dimensions().isEmpty()) {
            String elemType = decl.elementType() != null ? javaType(decl.elementType()) : "int";
            for (String name : decl.names()) {
                sb.append(ind()).append(elemType).append("[] ").append(name)
                        .append(" = new ").append(elemType).append("[").append(decl.dimensions().get(0)).append("];\n");
            }
        } else if (decl.type() == PortugolType.MATRIZ && decl.dimensions().size() >= 2) {
            String elemType = decl.elementType() != null ? javaType(decl.elementType()) : "int";
            for (String name : decl.names()) {
                sb.append(ind()).append(elemType).append("[][] ").append(name)
                        .append(" = new ").append(elemType).append("[").append(decl.dimensions().get(0))
                        .append("][").append(decl.dimensions().get(1)).append("];\n");
            }
        } else {
            String names = String.join(", ", decl.names());
            sb.append(ind()).append(type).append(" ").append(names).append(";\n");
        }
    }

    private void transpileBlock(StringBuilder sb, Block block) {
        for (var stmt : block.statements()) {
            transpileStatement(sb, stmt);
        }
    }

    private void transpileStatement(StringBuilder sb, ASTNode node) {
        switch (node) {
            case Assignment a -> {
                sb.append(ind());
                if (a.isArrayAssignment()) {
                    sb.append(a.variable());
                    for (var idx : a.indices()) sb.append("[").append(transpileExpr(idx)).append("]");
                } else {
                    sb.append(a.variable());
                }
                sb.append(" = ").append(transpileExpr(a.value())).append(";\n");
            }
            case IfStatement s -> {
                sb.append(ind()).append("if (").append(transpileExpr(s.condition())).append(") {\n");
                indent++;
                transpileBlock(sb, s.thenBlock());
                indent--;
                if (s.elseBlock() != null) {
                    sb.append(ind()).append("} else {\n");
                    indent++;
                    transpileBlock(sb, s.elseBlock());
                    indent--;
                }
                sb.append(ind()).append("}\n");
            }
            case ForStatement s -> {
                sb.append(ind()).append("for (int ").append(s.variable()).append(" = ").append(transpileExpr(s.start()))
                        .append("; ").append(s.variable()).append(" <= ").append(transpileExpr(s.end()))
                        .append("; ").append(s.variable()).append("++) {\n");
                indent++;
                transpileBlock(sb, s.body());
                indent--;
                sb.append(ind()).append("}\n");
            }
            case WhileStatement s -> {
                sb.append(ind()).append("while (").append(transpileExpr(s.condition())).append(") {\n");
                indent++;
                transpileBlock(sb, s.body());
                indent--;
                sb.append(ind()).append("}\n");
            }
            case RepeatStatement s -> {
                sb.append(ind()).append("do {\n");
                indent++;
                transpileBlock(sb, s.body());
                indent--;
                sb.append(ind()).append("} while (!(").append(transpileExpr(s.condition())).append("));\n");
            }
            case WriteStatement s -> {
                List<String> parts = new ArrayList<>();
                for (WriteArgument wa : s.arguments()) {
                    String e = transpileExpr(wa.expression());
                    if (wa.hasFormat()) {
                        int dec = wa.decimalPlaces();
                        String fmt = wa.fieldWidth() != null && wa.fieldWidth() > 0
                                ? "%" + wa.fieldWidth() + "." + dec + "f"
                                : "%." + dec + "f";
                        parts.add("String.format(java.util.Locale.US, \"" + fmt + "\", (double)(" + e + "))");
                    } else {
                        parts.add(e);
                    }
                }
                String args = parts.stream().collect(Collectors.joining(" + "));
                if (args.isEmpty()) args = "\"\"";
                sb.append(ind()).append(s.newLine() ? "System.out.println" : "System.out.print")
                        .append("(").append(args).append(");\n");
            }
            case ReadStatement s -> {
                for (String var : s.variables()) {
                    sb.append(ind()).append(var).append(" = sc.nextLine();\n");
                }
            }
            case ReturnStatement s -> {
                sb.append(ind()).append("return");
                if (s.value() != null) sb.append(" ").append(transpileExpr(s.value()));
                sb.append(";\n");
            }
            case FunctionCall fc -> sb.append(ind()).append(fc.name()).append("(")
                    .append(fc.arguments().stream().map(this::transpileExpr).collect(Collectors.joining(", ")))
                    .append(");\n");
            case Block b -> transpileBlock(sb, b);
            default -> {}
        }
    }

    private String transpileExpr(Expression expr) {
        return switch (expr) {
            case Literal lit -> {
                Object v = lit.value();
                if (v instanceof String s) yield "\"" + s + "\"";
                if (v instanceof Boolean b) yield b.toString();
                yield v.toString();
            }
            case VarRef ref -> ref.name();
            case ArrayAccess aa -> aa.name() + aa.indices().stream()
                    .map(e -> "[" + transpileExpr(e) + "]").collect(Collectors.joining());
            case BinaryExpr bin -> {
                String op = switch (bin.operator()) {
                    case "=" -> "==";
                    case "<>" -> "!=";
                    case "e" -> "&&";
                    case "ou" -> "||";
                    case "^" -> "Math.pow";
                    case "mod", "%" -> "%";
                    case "div" -> "/";
                    default -> bin.operator();
                };
                if (op.equals("Math.pow")) {
                    yield "Math.pow(" + transpileExpr(bin.left()) + ", " + transpileExpr(bin.right()) + ")";
                }
                yield "(" + transpileExpr(bin.left()) + " " + op + " " + transpileExpr(bin.right()) + ")";
            }
            case UnaryExpr un -> {
                String op = un.operator().equals("nao") ? "!" : un.operator();
                yield op + transpileExpr(un.operand());
            }
            case FunctionCall fc -> {
                String name = mapFunctionName(fc.name());
                String args = fc.arguments().stream().map(this::transpileExpr).collect(Collectors.joining(", "));
                yield name + "(" + args + ")";
            }
        };
    }

    private String mapFunctionName(String name) {
        return switch (name) {
            case "raiz" -> "Math.sqrt";
            case "pot" -> "Math.pow";
            case "abs" -> "Math.abs";
            case "arred" -> "Math.round";
            case "escreva", "escreval" -> "System.out.println";
            default -> name;
        };
    }

    private String javaType(PortugolType type) {
        return switch (type) {
            case INTEIRO -> "int";
            case REAL -> "double";
            case CARACTERE -> "String";
            case LOGICO -> "boolean";
            case VETOR -> "int[]";
            case MATRIZ -> "int[][]";
        };
    }

    private String ind() { return "    ".repeat(indent); }

    private String capitalize(String s) {
        if (s == null || s.isEmpty()) return "Programa";
        return Character.toUpperCase(s.charAt(0)) + s.substring(1);
    }
}
