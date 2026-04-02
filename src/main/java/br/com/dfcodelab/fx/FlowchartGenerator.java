package br.com.dfcodelab.fx;

import br.com.dfcodelab.lang.ast.*;
import br.com.dfcodelab.lang.ast.SwitchStatement.Case;
import br.com.dfcodelab.lang.parser.ParserFacade;

/**
 * Gera uma representação textual (ASCII art) do fluxograma do algoritmo.
 */
public final class FlowchartGenerator {

    private static final String BOX_H = "─";
    private static final String BOX_V = "│";
    private static final String CORNER_TL = "┌";
    private static final String CORNER_TR = "┐";
    private static final String CORNER_BL = "└";
    private static final String CORNER_BR = "┘";
    private static final String ARROW_DOWN = "▼";
    private static final String DIAMOND_L = "◇";

    private FlowchartGenerator() {}

    public static String generate(String source, ParserFacade.Syntax syntax) {
        if (source == null || source.isBlank()) {
            return "(codigo vazio)";
        }
        try {
            Program program = ParserFacade.parse(source, syntax);
            StringBuilder sb = new StringBuilder();
            sb.append(box("INICIO")).append("\n");
            sb.append(arrow()).append("\n");

            if (program.variables() != null && !program.variables().isEmpty()) {
                StringBuilder vars = new StringBuilder();
                for (VarDecl v : program.variables()) {
                    vars.append(String.join(", ", v.names()))
                        .append(": ").append(v.type().displayName()).append("\n");
                }
                sb.append(box("VAR\n" + vars.toString().trim())).append("\n");
                sb.append(arrow()).append("\n");
            }

            processBlock(program.body(), sb, 0);

            sb.append(box("FIM")).append("\n");
            return sb.toString();
        } catch (Exception e) {
            return "(erro ao gerar fluxograma)\n" + e.getMessage();
        }
    }

    private static void processBlock(Block block, StringBuilder sb, int depth) {
        if (block == null || block.statements() == null) return;
        for (ASTNode node : block.statements()) {
            processNode(node, sb, depth);
        }
    }

    private static void processNode(ASTNode node, StringBuilder sb, int depth) {
        String indent = "  ".repeat(depth);

        switch (node) {
            case Assignment a -> {
                String text = a.variable() + " <- ...";
                sb.append(indent).append(box(text)).append("\n");
                sb.append(indent).append(arrow()).append("\n");
            }
            case WriteStatement w -> {
                String label = w.newLine() ? "ESCREVAL(...)" : "ESCREVA(...)";
                sb.append(indent).append(parallelogram(label)).append("\n");
                sb.append(indent).append(arrow()).append("\n");
            }
            case ReadStatement r -> {
                String vars = String.join(", ", r.variables());
                sb.append(indent).append(parallelogram("LEIA(" + vars + ")")).append("\n");
                sb.append(indent).append(arrow()).append("\n");
            }
            case IfStatement ifStmt -> {
                sb.append(indent).append(diamond("SE ...?")).append("\n");
                sb.append(indent).append("  ├── [SIM]").append("\n");
                processBlock(ifStmt.thenBlock(), sb, depth + 2);
                if (ifStmt.elseBlock() != null) {
                    sb.append(indent).append("  └── [NAO]").append("\n");
                    processBlock(ifStmt.elseBlock(), sb, depth + 2);
                } else {
                    sb.append(indent).append("  └── [NAO] → continua").append("\n");
                }
                sb.append(indent).append(arrow()).append("\n");
            }
            case WhileStatement ws -> {
                sb.append(indent).append(diamond("ENQUANTO ...?")).append("\n");
                sb.append(indent).append("  ├── [loop]").append("\n");
                processBlock(ws.body(), sb, depth + 2);
                sb.append(indent).append("  └── [fim loop]").append("\n");
                sb.append(indent).append(arrow()).append("\n");
            }
            case ForStatement fs -> {
                sb.append(indent).append(diamond("PARA " + fs.variable() + " DE ... ATE ...")).append("\n");
                sb.append(indent).append("  ├── [loop]").append("\n");
                processBlock(fs.body(), sb, depth + 2);
                sb.append(indent).append("  └── [fim loop]").append("\n");
                sb.append(indent).append(arrow()).append("\n");
            }
            case RepeatStatement rs -> {
                sb.append(indent).append("┌── REPITA").append("\n");
                processBlock(rs.body(), sb, depth + 1);
                sb.append(indent).append(diamond("ATE ...?")).append("\n");
                sb.append(indent).append(arrow()).append("\n");
            }
            case SwitchStatement sw -> {
                sb.append(indent).append(diamond("ESCOLHA ...")).append("\n");
                for (int i = 0; i < sw.cases().size(); i++) {
                    Case c = sw.cases().get(i);
                    sb.append(indent).append("  ├── [CASO ").append(i + 1).append("]").append("\n");
                    processBlock(c.body(), sb, depth + 2);
                }
                if (sw.defaultBlock() != null) {
                    sb.append(indent).append("  └── [OUTROCASO]").append("\n");
                    processBlock(sw.defaultBlock(), sb, depth + 2);
                }
                sb.append(indent).append(arrow()).append("\n");
            }
            case FunctionCall fc -> {
                sb.append(indent).append(box(fc.name() + "(...)")).append("\n");
                sb.append(indent).append(arrow()).append("\n");
            }
            case ReturnStatement rs -> {
                sb.append(indent).append(box("RETORNE")).append("\n");
                sb.append(indent).append(arrow()).append("\n");
            }
            case Block b -> processBlock(b, sb, depth);
            default -> {}
        }
    }

    private static String box(String text) {
        String[] lines = text.split("\n");
        int maxLen = 0;
        for (String l : lines) maxLen = Math.max(maxLen, l.length());
        int width = maxLen + 4;

        StringBuilder sb = new StringBuilder();
        sb.append(CORNER_TL).append(BOX_H.repeat(width)).append(CORNER_TR).append("\n");
        for (String l : lines) {
            sb.append(BOX_V).append("  ").append(l)
              .append(" ".repeat(maxLen - l.length())).append("  ").append(BOX_V).append("\n");
        }
        sb.append(CORNER_BL).append(BOX_H.repeat(width)).append(CORNER_BR);
        return sb.toString();
    }

    private static String parallelogram(String text) {
        return "/ " + text + " /";
    }

    private static String diamond(String text) {
        return DIAMOND_L + " " + text;
    }

    private static String arrow() {
        return "    " + ARROW_DOWN;
    }
}
