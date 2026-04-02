package br.com.dfcodelab.fx;

import br.com.dfcodelab.controller.EditorController;
import javafx.beans.property.BooleanProperty;
import javafx.beans.property.SimpleBooleanProperty;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;
import org.fxmisc.flowless.VirtualizedScrollPane;
import org.fxmisc.richtext.CodeArea;
import org.fxmisc.richtext.LineNumberFactory;
import org.fxmisc.richtext.model.StyleSpans;
import org.fxmisc.richtext.model.StyleSpansBuilder;

import java.util.Collection;
import java.util.Collections;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Editor de código com {@link CodeArea} (RichTextFX), números de linha e realce Portugol/VisualG.
 */
public class EditorPane extends VBox {

    private static final Set<String> KEYWORDS = Set.of(
            "algoritmo", "var", "inicio", "fimalgoritmo", "se", "entao", "senao", "fimse",
            "para", "de", "ate", "passo", "faca", "fimpara", "enquanto", "fimenquanto", "repita",
            "escolha", "caso", "outrocaso", "fimescolha", "funcao", "procedimento", "fimfuncao",
            "fimprocedimento", "retorne", "programa", "vazio", "const", "limpatela", "pare", "contrario"
    );

    private static final Set<String> TYPE_KEYWORDS = Set.of(
            "inteiro", "real", "caractere", "logico", "vetor", "cadeia", "caracter"
    );

    private static final Set<String> IO_KEYWORDS = Set.of("escreva", "escreval", "leia");

    private static final Set<String> LOGIC_KEYWORDS = Set.of(
            "e", "ou", "nao", "mod", "div", "verdadeiro", "falso"
    );

    private static final Pattern TOKEN_PATTERN = Pattern.compile(
            "(?<STRING>\"[^\"]*\")"
                    + "|(?<COMMENT>//.*$|\\{[^}]*\\})"
                    + "|(?<NUMBER>\\b\\d+\\.\\d+\\b|\\b\\d+\\b)"
                    + "|(?<OPERATOR><-|<>|>=|<=|\\+|\\-|\\*|/|\\^|=|<|>)"
                    + "|(?<WORD>\\b[a-zA-Z_][a-zA-Z0-9_]*\\b)",
            Pattern.MULTILINE
    );

    private final EditorController editorController;
    private final CodeArea codeArea;
    private final BooleanProperty applyingSyntax = new SimpleBooleanProperty(false);

    private int highlightedLine1Based = -1;

    public EditorPane(EditorController editorController) {
        this.editorController = editorController;
        String initial = editorController.getSourceCode();
        this.codeArea = new CodeArea(initial != null ? initial : "");

        codeArea.getStyleClass().add("editor-area");
        codeArea.setParagraphGraphicFactory(LineNumberFactory.get(codeArea));

        codeArea.richChanges()
                .suppressWhen(applyingSyntax)
                .subscribe(ignored -> refreshSyntaxHighlighting());

        VirtualizedScrollPane<CodeArea> scroll = new VirtualizedScrollPane<>(codeArea);
        VBox.setVgrow(scroll, Priority.ALWAYS);
        getChildren().add(scroll);

        refreshSyntaxHighlighting();
    }

    public EditorController getEditorController() {
        return editorController;
    }

    /** Recarrega o texto do {@link EditorController} no {@link CodeArea} (ex.: após novo arquivo). */
    public void refresh() {
        clearHighlight();
        String code = editorController.getSourceCode();
        codeArea.replaceText(code != null ? code : "");
    }

    public CodeArea getCodeArea() {
        return codeArea;
    }

    public String getSourceCode() {
        return codeArea.getText();
    }

    public void setSourceCode(String code) {
        String s = code != null ? code : "";
        codeArea.replaceText(s);
    }

    public void highlightLine(int line) {
        clearHighlight();
        if (line < 1) {
            return;
        }
        int para = line - 1;
        if (para >= codeArea.getParagraphs().size()) {
            return;
        }
        codeArea.setParagraphStyle(para, Collections.singletonList("exec-line"));
        highlightedLine1Based = line;
        codeArea.showParagraphInViewport(para);
    }

    public void clearHighlight() {
        if (highlightedLine1Based < 1) {
            return;
        }
        int para = highlightedLine1Based - 1;
        if (para < codeArea.getParagraphs().size()) {
            codeArea.setParagraphStyle(para, Collections.emptyList());
        }
        highlightedLine1Based = -1;
    }

    public void setEditable(boolean editable) {
        codeArea.setEditable(editable);
    }

    private void refreshSyntaxHighlighting() {
        String text = codeArea.getText();
        applyingSyntax.set(true);
        try {
            codeArea.setStyleSpans(0, computeHighlighting(text));
        } finally {
            applyingSyntax.set(false);
        }
    }

    private static StyleSpans<Collection<String>> computeHighlighting(String text) {
        if (text.isEmpty()) {
            return new StyleSpansBuilder<Collection<String>>()
                    .add(Collections.singleton("default-text"), 0)
                    .create();
        }

        StyleSpansBuilder<Collection<String>> spans = new StyleSpansBuilder<>();
        Matcher m = TOKEN_PATTERN.matcher(text);
        int last = 0;
        while (m.find()) {
            if (m.start() > last) {
                spans.add(Collections.singleton("default-text"), m.start() - last);
            }
            Collection<String> style = styleForMatch(m);
            spans.add(style, m.end() - m.start());
            last = m.end();
        }
        if (last < text.length()) {
            spans.add(Collections.singleton("default-text"), text.length() - last);
        }
        return spans.create();
    }

    private static Collection<String> styleForMatch(Matcher m) {
        if (m.group("STRING") != null) {
            return Collections.singleton("string");
        }
        if (m.group("COMMENT") != null) {
            return Collections.singleton("comment");
        }
        if (m.group("NUMBER") != null) {
            return Collections.singleton("number");
        }
        if (m.group("OPERATOR") != null) {
            return Collections.singleton("operator");
        }
        if (m.group("WORD") != null) {
            String w = m.group("WORD").toLowerCase();
            if (KEYWORDS.contains(w)) {
                return Collections.singleton("keyword");
            }
            if (TYPE_KEYWORDS.contains(w)) {
                return Collections.singleton("type-keyword");
            }
            if (IO_KEYWORDS.contains(w)) {
                return Collections.singleton("io-keyword");
            }
            if (LOGIC_KEYWORDS.contains(w)) {
                return Collections.singleton("logic-keyword");
            }
        }
        return Collections.singleton("default-text");
    }
}
