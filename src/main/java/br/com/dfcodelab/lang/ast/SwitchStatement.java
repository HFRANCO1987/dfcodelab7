package br.com.dfcodelab.lang.ast;

import java.util.List;

public record SwitchStatement(
        Expression expression,
        List<Case> cases,
        Block defaultBlock,
        int line
) implements ASTNode {

    public record Case(List<Expression> values, Block body, int line) {}
}
