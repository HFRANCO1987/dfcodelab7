package br.com.dfcodelab.lang.ast;

import java.util.List;

public record Assignment(
        String variable,
        List<Expression> indices,
        Expression value,
        int line
) implements ASTNode {

    public Assignment(String variable, Expression value, int line) {
        this(variable, List.of(), value, line);
    }

    public boolean isArrayAssignment() {
        return !indices.isEmpty();
    }
}
