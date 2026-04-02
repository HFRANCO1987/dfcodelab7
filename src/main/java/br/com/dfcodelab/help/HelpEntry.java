package br.com.dfcodelab.help;

public record HelpEntry(
        String name,
        String category,
        String description,
        String syntax,
        String example,
        String tips,
        String related
) {
}
