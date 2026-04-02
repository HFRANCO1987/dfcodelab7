package br.com.dfcodelab.lang.ast;

import br.com.dfcodelab.lang.types.PortugolType;
import java.util.List;

public record VarDecl(
        List<String> names,
        PortugolType type,
        PortugolType elementType,
        List<Integer> dimensions,
        int line
) implements ASTNode {

    public VarDecl(List<String> names, PortugolType type, int line) {
        this(names, type, null, List.of(), line);
    }
}
