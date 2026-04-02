package br.com.dfcodelab.fx;

import java.util.Set;

/**
 * Formata/indenta código Portugol/VisualG automaticamente.
 */
public final class PortugolFormatter {

    private static final String INDENT = "  ";

    private static final Set<String> DEDENT_BEFORE = Set.of(
            "var", "const", "inicio",
            "fimalgoritmo", "fimfuncao", "fimprocedimento",
            "fimse", "fimpara", "fimenquanto", "fimescolha",
            "senao", "ate", "caso", "outrocaso"
    );

    private static final Set<String> INDENT_AFTER_FIRST = Set.of(
            "var", "const", "inicio",
            "senao", "caso", "outrocaso", "repita"
    );

    private static final Set<String> INDENT_AFTER_LAST = Set.of(
            "entao", "faca"
    );

    private PortugolFormatter() {}

    public static String format(String source) {
        if (source == null || source.isBlank()) return source;

        String[] lines = source.split("\n", -1);
        StringBuilder sb = new StringBuilder();
        int level = 0;

        for (int i = 0; i < lines.length; i++) {
            String trimmed = lines[i].trim();

            if (trimmed.isEmpty()) {
                sb.append("\n");
                continue;
            }

            String lower = trimmed.toLowerCase();
            String firstWord = firstWord(lower);
            String lastWord = lastWord(lower);

            if (DEDENT_BEFORE.contains(firstWord)) {
                level = Math.max(0, level - 1);
            }

            sb.append(INDENT.repeat(level)).append(trimmed);

            if (i < lines.length - 1 || !trimmed.isEmpty()) {
                sb.append("\n");
            }

            if (INDENT_AFTER_FIRST.contains(firstWord) || INDENT_AFTER_LAST.contains(lastWord)) {
                level++;
            }
        }

        if (sb.length() > 0 && sb.charAt(sb.length() - 1) == '\n') {
            sb.setLength(sb.length() - 1);
        }

        return sb.toString();
    }

    private static String firstWord(String lower) {
        int end = 0;
        while (end < lower.length() && !Character.isWhitespace(lower.charAt(end))
                && lower.charAt(end) != '(' && lower.charAt(end) != '"') {
            end++;
        }
        return lower.substring(0, end);
    }

    private static String lastWord(String lower) {
        String cleaned = lower;
        int commentIdx = cleaned.indexOf("//");
        if (commentIdx >= 0) cleaned = cleaned.substring(0, commentIdx);
        cleaned = cleaned.trim();
        if (cleaned.isEmpty()) return "";

        int start = cleaned.length() - 1;
        while (start > 0 && !Character.isWhitespace(cleaned.charAt(start - 1))) {
            start--;
        }
        return cleaned.substring(start);
    }
}
