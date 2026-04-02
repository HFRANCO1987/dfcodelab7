package br.com.dfcodelab.lang.ast;

public record BinaryExpr(Expression left, String operator, Expression right, int line)
        implements Expression {
}
