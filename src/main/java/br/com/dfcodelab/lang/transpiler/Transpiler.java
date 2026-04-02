package br.com.dfcodelab.lang.transpiler;

import br.com.dfcodelab.lang.ast.Program;

public interface Transpiler {
    String transpile(Program program);
    String getLanguageName();
}
