package br.com.dfcodelab.lang.ast;

import java.util.List;

public record ReadStatement(List<String> variables, int line) implements ASTNode {
}
