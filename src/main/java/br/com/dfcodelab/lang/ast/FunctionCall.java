package br.com.dfcodelab.lang.ast;

import java.util.List;

public record FunctionCall(String name, List<Expression> arguments, int line)
        implements Expression {
}
