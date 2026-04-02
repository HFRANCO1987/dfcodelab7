package br.com.dfcodelab.lang.ast;

public record RepeatStatement(Block body, Expression condition, int line)
        implements ASTNode {
}
