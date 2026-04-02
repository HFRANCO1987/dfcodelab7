package br.com.dfcodelab.lang.ast;

public sealed interface Expression extends ASTNode
        permits BinaryExpr, UnaryExpr, Literal, VarRef, ArrayAccess, FunctionCall {
}
