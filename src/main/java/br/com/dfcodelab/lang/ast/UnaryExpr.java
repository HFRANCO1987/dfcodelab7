package br.com.dfcodelab.lang.ast;

public record UnaryExpr(String operator, Expression operand, int line)
        implements Expression {
}
