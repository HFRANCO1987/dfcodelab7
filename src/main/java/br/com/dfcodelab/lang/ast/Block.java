package br.com.dfcodelab.lang.ast;

import java.util.List;

public record Block(List<ASTNode> statements, int line) implements ASTNode {
}
