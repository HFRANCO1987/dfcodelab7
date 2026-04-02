package br.com.dfcodelab.lang.ast;

/**
 * Um argumento de {@link WriteStatement}. Em VisualG: {@code escreval(x : largura : casasDecimais)}.
 */
public record WriteArgument(Expression expression, Integer fieldWidth, Integer decimalPlaces) {

    public static WriteArgument plain(Expression expression) {
        return new WriteArgument(expression, null, null);
    }

    public boolean hasFormat() {
        return decimalPlaces != null;
    }
}
