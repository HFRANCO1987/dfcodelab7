package br.com.dfcodelab.lang.types;

import java.util.Arrays;

public class PortugolValue {

    private final PortugolType type;
    private Object value;

    public PortugolValue(PortugolType type, Object value) {
        this.type = type;
        this.value = value;
    }

    public static PortugolValue ofInteiro(long v) {
        return new PortugolValue(PortugolType.INTEIRO, v);
    }

    public static PortugolValue ofReal(double v) {
        return new PortugolValue(PortugolType.REAL, v);
    }

    public static PortugolValue ofCaractere(String v) {
        return new PortugolValue(PortugolType.CARACTERE, v);
    }

    public static PortugolValue ofLogico(boolean v) {
        return new PortugolValue(PortugolType.LOGICO, v);
    }

    public static PortugolValue ofVetor(PortugolType elementType, int size) {
        var arr = new PortugolValue[size];
        for (int i = 0; i < size; i++) {
            arr[i] = defaultValue(elementType);
        }
        return new PortugolValue(PortugolType.VETOR, arr);
    }

    public static PortugolValue ofMatriz(PortugolType elementType, int rows, int cols) {
        var mat = new PortugolValue[rows][cols];
        for (int r = 0; r < rows; r++) {
            for (int c = 0; c < cols; c++) {
                mat[r][c] = defaultValue(elementType);
            }
        }
        return new PortugolValue(PortugolType.MATRIZ, mat);
    }

    public static PortugolValue defaultValue(PortugolType type) {
        return switch (type) {
            case INTEIRO -> ofInteiro(0);
            case REAL -> ofReal(0.0);
            case CARACTERE -> ofCaractere("");
            case LOGICO -> ofLogico(false);
            case VETOR, MATRIZ -> throw new IllegalArgumentException("Use ofVetor/ofMatriz");
        };
    }

    public PortugolType type() {
        return type;
    }

    public Object rawValue() {
        return value;
    }

    public void setValue(Object value) {
        this.value = value;
    }

    public long asInteiro() {
        if (value instanceof Long l) return l;
        if (value instanceof Double d) return d.longValue();
        throw new RuntimeException("Valor nao e inteiro: " + value);
    }

    public double asReal() {
        if (value instanceof Double d) return d;
        if (value instanceof Long l) return l.doubleValue();
        throw new RuntimeException("Valor nao e real: " + value);
    }

    public String asCaractere() {
        return String.valueOf(value);
    }

    public boolean asLogico() {
        if (value instanceof Boolean b) return b;
        throw new RuntimeException("Valor nao e logico: " + value);
    }

    public PortugolValue[] asVetor() {
        if (value instanceof PortugolValue[] arr) return arr;
        throw new RuntimeException("Valor nao e vetor");
    }

    public PortugolValue[][] asMatriz() {
        if (value instanceof PortugolValue[][] mat) return mat;
        throw new RuntimeException("Valor nao e matriz");
    }

    public PortugolValue deepCopy() {
        return switch (type) {
            case INTEIRO, REAL, CARACTERE, LOGICO -> new PortugolValue(type, value);
            case VETOR -> {
                var src = asVetor();
                var copy = new PortugolValue[src.length];
                for (int i = 0; i < src.length; i++) {
                    copy[i] = src[i].deepCopy();
                }
                yield new PortugolValue(PortugolType.VETOR, copy);
            }
            case MATRIZ -> {
                var src = asMatriz();
                var copy = new PortugolValue[src.length][];
                for (int r = 0; r < src.length; r++) {
                    copy[r] = new PortugolValue[src[r].length];
                    for (int c = 0; c < src[r].length; c++) {
                        copy[r][c] = src[r][c].deepCopy();
                    }
                }
                yield new PortugolValue(PortugolType.MATRIZ, copy);
            }
        };
    }

    public double toNumeric() {
        return switch (type) {
            case INTEIRO -> asInteiro();
            case REAL -> asReal();
            default -> throw new RuntimeException("Tipo nao numerico: " + type);
        };
    }

    public boolean isTruthy() {
        return switch (type) {
            case LOGICO -> asLogico();
            case INTEIRO -> asInteiro() != 0;
            case REAL -> asReal() != 0.0;
            case CARACTERE -> !asCaractere().isEmpty();
            default -> true;
        };
    }

    @Override
    public String toString() {
        return switch (type) {
            case INTEIRO -> String.valueOf(asInteiro());
            case REAL -> {
                double d = asReal();
                yield d == Math.floor(d) ? String.format("%.1f", d) : String.valueOf(d);
            }
            case CARACTERE -> asCaractere();
            case LOGICO -> asLogico() ? "VERDADEIRO" : "FALSO";
            case VETOR -> Arrays.toString(asVetor());
            case MATRIZ -> Arrays.deepToString(asMatriz());
        };
    }
}
