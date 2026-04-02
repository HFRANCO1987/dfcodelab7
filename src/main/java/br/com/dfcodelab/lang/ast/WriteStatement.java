package br.com.dfcodelab.lang.ast;

import java.util.List;

public record WriteStatement(List<WriteArgument> arguments, boolean newLine, int line)
        implements ASTNode {
}
