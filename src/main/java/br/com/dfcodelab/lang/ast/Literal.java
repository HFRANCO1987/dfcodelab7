package br.com.dfcodelab.lang.ast;

public record Literal(Object value, int line) implements Expression {
}
