package br.com.dfcodelab.lang.ast;

public sealed interface ASTNode
        permits Program, VarDecl, FunctionDecl, Assignment, IfStatement,
                WhileStatement, ForStatement, RepeatStatement, SwitchStatement,
                ReturnStatement, ReadStatement, WriteStatement, Block,
                Expression {

    int line();
}
