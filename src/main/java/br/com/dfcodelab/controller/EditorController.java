package br.com.dfcodelab.controller;

import br.com.dfcodelab.lang.parser.ParserFacade;

import java.util.*;
import java.util.ArrayDeque;
import java.util.Deque;

public class EditorController {

    private static final List<String> TEMPLATE_VISUALG = List.of(
            "algoritmo \"novo\"",
            "",
            "// =========================================",
            "// VARIAVEIS GLOBAIS",
            "// Sao acessiveis em TODO o programa",
            "// (dentro de funcoes, procedimentos e inicio).",
            "// Tipos disponiveis: inteiro, real, caractere, logico",
            "// =========================================",
            "var",
            "  // Declare suas variaveis globais aqui.",
            "  // Exemplo:",
            "  //   nome: caractere",
            "  //   idade: inteiro",
            "  //   media: real",
            "  //   aprovado: logico",
            "",
            "// =========================================",
            "// FUNCAO",
            "// Uma funcao RETORNA um valor.",
            "// Variaveis declaradas dentro de uma funcao",
            "// sao LOCAIS (so existem dentro dela).",
            "//",
            "// funcao soma(a: inteiro, b: inteiro): inteiro",
            "// var",
            "//   resultado: inteiro   <- variavel LOCAL",
            "// inicio",
            "//   resultado <- a + b",
            "//   retorne resultado",
            "// fimfuncao",
            "// =========================================",
            "",
            "// =========================================",
            "// PROCEDIMENTO",
            "// Um procedimento executa acoes mas NAO",
            "// retorna valor. Tambem pode ter variaveis",
            "// LOCAIS (so existem dentro dele).",
            "//",
            "// procedimento exibirMsg(msg: caractere)",
            "// inicio",
            "//   escreval(msg)",
            "// fimprocedimento",
            "// =========================================",
            "",
            "inicio",
            "  // Seu codigo principal vai aqui.",
            "  // Use as variaveis globais declaradas acima.",
            "  // Chame funcoes e procedimentos criados acima.",
            "",
            "fimalgoritmo"
    );

    private List<String> lines = new ArrayList<>(TEMPLATE_VISUALG);
    private int cursorLine = 0;
    private int cursorCol = 0;
    private String fileName = "novo.alg";
    private ParserFacade.Syntax syntax = ParserFacade.Syntax.VISUALG;
    private boolean dirty = false;
    private final Set<Integer> breakpoints = new HashSet<>();

    private String clipboard = "";
    private int selStartLine = -1;
    private int selStartCol = -1;
    private int selEndLine = -1;
    private int selEndCol = -1;
    private boolean selecting = false;

    private record UndoEntry(List<String> lines, int cursorLine, int cursorCol) {}
    private final Deque<UndoEntry> undoStack = new ArrayDeque<>();
    private final Deque<UndoEntry> redoStack = new ArrayDeque<>();
    private static final int MAX_UNDO = 200;

    public List<String> getLines() { return lines; }
    public int getCursorLine() { return cursorLine; }
    public int getCursorCol() { return cursorCol; }
    public String getFileName() { return fileName; }
    public ParserFacade.Syntax getSyntax() { return syntax; }
    public boolean isDirty() { return dirty; }
    public Set<Integer> getBreakpoints() { return breakpoints; }
    public String getClipboard() { return clipboard; }

    public boolean hasSelection() { return selStartLine >= 0 && (selStartLine != selEndLine || selStartCol != selEndCol); }
    public int getSelStartLine() { return selStartLine; }
    public int getSelStartCol() { return selStartCol; }
    public int getSelEndLine() { return selEndLine; }
    public int getSelEndCol() { return selEndCol; }

    public void setFileName(String name) {
        this.fileName = name;
        this.syntax = ParserFacade.detectSyntax("", name);
    }

    public void setSyntax(ParserFacade.Syntax syntax) { this.syntax = syntax; }

    public String getSourceCode() {
        return String.join("\n", lines);
    }

    public void setSourceCode(String code) {
        this.lines = new ArrayList<>(List.of(code.split("\n", -1)));
        this.dirty = false;
        this.cursorLine = 0;
        this.cursorCol = 0;
        breakpoints.clear();
        clearSelection();
    }

    private void saveUndo() {
        if (undoStack.size() >= MAX_UNDO) undoStack.removeLast();
        undoStack.push(new UndoEntry(new ArrayList<>(lines), cursorLine, cursorCol));
        redoStack.clear();
    }

    public void undo() {
        if (undoStack.isEmpty()) return;
        redoStack.push(new UndoEntry(new ArrayList<>(lines), cursorLine, cursorCol));
        UndoEntry entry = undoStack.pop();
        this.lines = new ArrayList<>(entry.lines());
        this.cursorLine = entry.cursorLine();
        this.cursorCol = entry.cursorCol();
        clearSelection();
        dirty = true;
    }

    public void redo() {
        if (redoStack.isEmpty()) return;
        undoStack.push(new UndoEntry(new ArrayList<>(lines), cursorLine, cursorCol));
        UndoEntry entry = redoStack.pop();
        this.lines = new ArrayList<>(entry.lines());
        this.cursorLine = entry.cursorLine();
        this.cursorCol = entry.cursorCol();
        clearSelection();
        dirty = true;
    }

    public void insertChar(char c) {
        saveUndo();
        if (hasSelection()) deleteSelection();
        String line = lines.get(cursorLine);
        int col = Math.min(cursorCol, line.length());
        lines.set(cursorLine, line.substring(0, col) + c + line.substring(col));
        cursorCol = col + 1;
        dirty = true;
    }

    public void insertTab() {
        saveUndo();
        if (hasSelection()) deleteSelection();
        String line = lines.get(cursorLine);
        int col = Math.min(cursorCol, line.length());
        String spaces = "    ";
        lines.set(cursorLine, line.substring(0, col) + spaces + line.substring(col));
        cursorCol = col + 4;
        dirty = true;
    }

    public void insertNewLine() {
        saveUndo();
        if (hasSelection()) deleteSelection();
        String line = lines.get(cursorLine);
        int col = Math.min(cursorCol, line.length());
        String before = line.substring(0, col);
        String after = line.substring(col);

        String indent = getIndentation(before);

        String lowerTrimmed = before.trim().toLowerCase();
        if (lowerTrimmed.endsWith("inicio") || lowerTrimmed.endsWith("entao") ||
                lowerTrimmed.endsWith("faca") || lowerTrimmed.endsWith("senao") ||
                lowerTrimmed.endsWith("repita") || lowerTrimmed.equals("var") ||
                lowerTrimmed.endsWith("{")) {
            indent += "    ";
        }

        lines.set(cursorLine, before);
        lines.add(cursorLine + 1, indent + after);
        cursorLine++;
        cursorCol = indent.length();
        dirty = true;
    }

    public void deleteChar() {
        saveUndo();
        if (hasSelection()) {
            deleteSelection();
            return;
        }
        String line = lines.get(cursorLine);
        if (cursorCol > 0 && cursorCol <= line.length()) {
            lines.set(cursorLine, line.substring(0, cursorCol - 1) + line.substring(cursorCol));
            cursorCol--;
            dirty = true;
        } else if (cursorCol == 0 && cursorLine > 0) {
            String prevLine = lines.get(cursorLine - 1);
            cursorCol = prevLine.length();
            lines.set(cursorLine - 1, prevLine + line);
            lines.remove(cursorLine);
            cursorLine--;
            dirty = true;
        }
    }

    public void deleteForward() {
        saveUndo();
        if (hasSelection()) {
            deleteSelection();
            return;
        }
        String line = lines.get(cursorLine);
        if (cursorCol < line.length()) {
            lines.set(cursorLine, line.substring(0, cursorCol) + line.substring(cursorCol + 1));
            dirty = true;
        } else if (cursorLine < lines.size() - 1) {
            lines.set(cursorLine, line + lines.get(cursorLine + 1));
            lines.remove(cursorLine + 1);
            dirty = true;
        }
    }

    public void moveUp() {
        clearSelection();
        if (cursorLine > 0) { cursorLine--; clampCol(); }
    }

    public void moveDown() {
        clearSelection();
        if (cursorLine < lines.size() - 1) { cursorLine++; clampCol(); }
    }

    public void moveLeft() {
        clearSelection();
        if (cursorCol > 0) cursorCol--;
        else if (cursorLine > 0) {
            cursorLine--;
            cursorCol = lines.get(cursorLine).length();
        }
    }

    public void moveRight() {
        clearSelection();
        String line = lines.get(cursorLine);
        if (cursorCol < line.length()) cursorCol++;
        else if (cursorLine < lines.size() - 1) {
            cursorLine++;
            cursorCol = 0;
        }
    }

    public void moveTo(int line, int col) {
        clearSelection();
        moveToNoClear(line, col);
    }

    /** Move cursor without limpar selecao (arrastar mouse no editor). */
    public void moveToNoClear(int line, int col) {
        cursorLine = Math.max(0, Math.min(line, lines.size() - 1));
        cursorCol = Math.max(0, Math.min(col, lines.get(cursorLine).length()));
    }

    /** Fim do arraste com mouse: mantem o intervalo, para de atualizar anchor. */
    public void endMouseSelection() {
        selecting = false;
    }

    public void moveHome() { clearSelection(); cursorCol = 0; }
    public void moveEnd() {
        clearSelection();
        cursorCol = lines.get(cursorLine).length();
    }

    // Selection

    public void startSelection() {
        selStartLine = cursorLine;
        selStartCol = cursorCol;
        selEndLine = cursorLine;
        selEndCol = cursorCol;
        selecting = true;
    }

    public void updateSelection() {
        if (selecting) {
            selEndLine = cursorLine;
            selEndCol = cursorCol;
        }
    }

    public void clearSelection() {
        selStartLine = -1;
        selStartCol = -1;
        selEndLine = -1;
        selEndCol = -1;
        selecting = false;
    }

    public void selectAll() {
        selStartLine = 0;
        selStartCol = 0;
        selEndLine = lines.size() - 1;
        selEndCol = lines.get(selEndLine).length();
        selecting = false;
        cursorLine = selEndLine;
        cursorCol = selEndCol;
    }

    public void selectLine() {
        selStartLine = cursorLine;
        selStartCol = 0;
        selEndLine = cursorLine;
        selEndCol = lines.get(cursorLine).length();
    }

    public String getSelectedText() {
        if (!hasSelection()) return "";
        int sLine = selStartLine, sCol = selStartCol, eLine = selEndLine, eCol = selEndCol;
        if (sLine > eLine || (sLine == eLine && sCol > eCol)) {
            sLine = selEndLine; sCol = selEndCol; eLine = selStartLine; eCol = selStartCol;
        }
        if (sLine == eLine) {
            return lines.get(sLine).substring(Math.min(sCol, lines.get(sLine).length()),
                    Math.min(eCol, lines.get(sLine).length()));
        }
        StringBuilder sb = new StringBuilder();
        sb.append(lines.get(sLine).substring(Math.min(sCol, lines.get(sLine).length())));
        for (int i = sLine + 1; i < eLine; i++) {
            sb.append("\n").append(lines.get(i));
        }
        sb.append("\n").append(lines.get(eLine).substring(0, Math.min(eCol, lines.get(eLine).length())));
        return sb.toString();
    }

    private void deleteSelection() {
        if (!hasSelection()) return;
        int sLine = selStartLine, sCol = selStartCol, eLine = selEndLine, eCol = selEndCol;
        if (sLine > eLine || (sLine == eLine && sCol > eCol)) {
            sLine = selEndLine; sCol = selEndCol; eLine = selStartLine; eCol = selStartCol;
        }
        sCol = Math.min(sCol, lines.get(sLine).length());
        eCol = Math.min(eCol, lines.get(eLine).length());

        String before = lines.get(sLine).substring(0, sCol);
        String after = lines.get(eLine).substring(eCol);
        lines.set(sLine, before + after);
        for (int i = eLine; i > sLine; i--) lines.remove(i);

        cursorLine = sLine;
        cursorCol = sCol;
        clearSelection();
        dirty = true;
    }

    // Clipboard

    public void copy() {
        if (hasSelection()) {
            clipboard = getSelectedText();
        } else {
            clipboard = lines.get(cursorLine) + "\n";
        }
    }

    public void cut() {
        saveUndo();
        if (hasSelection()) {
            clipboard = getSelectedText();
            deleteSelection();
        } else {
            clipboard = lines.get(cursorLine) + "\n";
            lines.remove(cursorLine);
            if (lines.isEmpty()) lines.add("");
            if (cursorLine >= lines.size()) cursorLine = lines.size() - 1;
            clampCol();
        }
        dirty = true;
    }

    public void paste() {
        if (clipboard.isEmpty()) return;
        saveUndo();
        if (hasSelection()) deleteSelection();

        String[] pasteLines = clipboard.split("\n", -1);
        if (pasteLines.length == 1 && !clipboard.endsWith("\n")) {
            String line = lines.get(cursorLine);
            int col = Math.min(cursorCol, line.length());
            lines.set(cursorLine, line.substring(0, col) + pasteLines[0] + line.substring(col));
            cursorCol = col + pasteLines[0].length();
        } else {
            String line = lines.get(cursorLine);
            int col = Math.min(cursorCol, line.length());
            String before = line.substring(0, col);
            String after = line.substring(col);
            lines.set(cursorLine, before + pasteLines[0]);
            for (int i = 1; i < pasteLines.length; i++) {
                lines.add(cursorLine + i, pasteLines[i]);
            }
            int lastPasteIdx = cursorLine + pasteLines.length - 1;
            lines.set(lastPasteIdx, lines.get(lastPasteIdx) + after);
            cursorLine = lastPasteIdx;
            cursorCol = lines.get(lastPasteIdx).length() - after.length();
        }
        dirty = true;
    }

    public void duplicateLine() {
        saveUndo();
        String line = lines.get(cursorLine);
        lines.add(cursorLine + 1, line);
        cursorLine++;
        dirty = true;
    }

    // Breakpoints and file

    public void toggleBreakpoint() {
        int line = cursorLine + 1;
        if (!breakpoints.remove(line)) breakpoints.add(line);
    }

    public String getWordAtCursor() {
        if (cursorLine >= lines.size()) return "";
        String line = lines.get(cursorLine);
        if (cursorCol >= line.length()) return "";
        int start = cursorCol, end = cursorCol;
        while (start > 0 && Character.isLetterOrDigit(line.charAt(start - 1))) start--;
        while (end < line.length() && Character.isLetterOrDigit(line.charAt(end))) end++;
        return line.substring(start, end);
    }

    public void newFile(String name, ParserFacade.Syntax syntax) {
        this.fileName = name;
        this.syntax = syntax;
        this.dirty = false;
        breakpoints.clear();
        clearSelection();
        cursorLine = 0;
        cursorCol = 0;
        if (syntax == ParserFacade.Syntax.VISUALG) {
            String baseName = name.replace(".alg", "").replace(".ptg", "");
            lines = new ArrayList<>(TEMPLATE_VISUALG);
            lines.set(0, "algoritmo \"" + baseName + "\"");
        } else {
            lines = new ArrayList<>(List.of(
                    "programa {", "  funcao inicio() {", "", "  }", "}"));
        }
    }

    private void clampCol() {
        cursorCol = Math.min(cursorCol, lines.get(cursorLine).length());
    }

    private String getIndentation(String line) {
        int i = 0;
        while (i < line.length() && (line.charAt(i) == ' ' || line.charAt(i) == '\t')) i++;
        return line.substring(0, i);
    }
}
