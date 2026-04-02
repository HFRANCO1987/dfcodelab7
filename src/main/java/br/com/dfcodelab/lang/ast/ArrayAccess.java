package br.com.dfcodelab.lang.ast;

import java.util.List;

public record ArrayAccess(String name, List<Expression> indices, int line)
        implements Expression {
}
