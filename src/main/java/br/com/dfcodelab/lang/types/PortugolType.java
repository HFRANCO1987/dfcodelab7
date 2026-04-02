package br.com.dfcodelab.lang.types;

public enum PortugolType {
    INTEIRO,
    REAL,
    CARACTERE,
    LOGICO,
    VETOR,
    MATRIZ;

    public String displayName() {
        return name().toLowerCase();
    }

    public static PortugolType fromString(String name) {
        return switch (name.toLowerCase()) {
            case "inteiro" -> INTEIRO;
            case "real" -> REAL;
            case "caractere", "cadeia", "literal" -> CARACTERE;
            case "logico" -> LOGICO;
            case "vetor" -> VETOR;
            case "matriz" -> MATRIZ;
            default -> throw new IllegalArgumentException("Tipo desconhecido: " + name);
        };
    }

    public String toJavaType() {
        return switch (this) {
            case INTEIRO -> "int";
            case REAL -> "double";
            case CARACTERE -> "String";
            case LOGICO -> "boolean";
            case VETOR, MATRIZ -> "Object[]";
        };
    }
}
