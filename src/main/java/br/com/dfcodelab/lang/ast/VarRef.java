package br.com.dfcodelab.lang.ast;

public record VarRef(String name, int line) implements Expression {
}
