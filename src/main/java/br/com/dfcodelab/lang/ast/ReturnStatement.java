package br.com.dfcodelab.lang.ast;

public record ReturnStatement(Expression value, int line) implements ASTNode {
}
