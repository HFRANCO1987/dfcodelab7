package br.com.dfcodelab.lang.ast;

public record ForStatement(
        String variable,
        Expression start,
        Expression end,
        Expression step,
        Block body,
        int line
) implements ASTNode {
}
