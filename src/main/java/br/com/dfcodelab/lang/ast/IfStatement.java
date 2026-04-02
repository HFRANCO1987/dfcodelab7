package br.com.dfcodelab.lang.ast;

public record IfStatement(
        Expression condition,
        Block thenBlock,
        Block elseBlock,
        int line
) implements ASTNode {
}
