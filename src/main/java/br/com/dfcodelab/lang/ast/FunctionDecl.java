package br.com.dfcodelab.lang.ast;

import br.com.dfcodelab.lang.types.PortugolType;
import java.util.List;

public record FunctionDecl(
        String name,
        List<Parameter> parameters,
        PortugolType returnType,
        List<VarDecl> localVars,
        Block body,
        int line
) implements ASTNode {

    public record Parameter(String name, PortugolType type, boolean byRef) {}

    public boolean isProcedure() {
        return returnType == null;
    }
}
