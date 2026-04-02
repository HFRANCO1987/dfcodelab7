package br.com.dfcodelab.lang.ast;

public record WhileStatement(Expression condition, Block body, int line)
        implements ASTNode {
}
