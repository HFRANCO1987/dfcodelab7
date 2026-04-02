package br.com.dfcodelab.lang.ast;

import java.util.List;

public record Program(
        String name,
        List<VarDecl> variables,
        List<FunctionDecl> functions,
        Block body,
        int line
) implements ASTNode {
}
