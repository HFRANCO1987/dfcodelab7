parser grammar PortugolParser;

options { tokenVocab = PortugolLexer; }

programa
    : PROGRAMA LBRACE (funcDecl | globalVarDecl)* RBRACE EOF
    ;

globalVarDecl
    : tipo IDENTIFIER (LBRACKET expr RBRACKET (LBRACKET expr RBRACKET)?)? (COMMA IDENTIFIER (LBRACKET expr RBRACKET (LBRACKET expr RBRACKET)?)?)* SEMICOLON?
    ;

funcDecl
    : FUNCAO returnType IDENTIFIER LPAREN paramList? RPAREN LBRACE stmtBlock RBRACE
    ;

returnType
    : tipo
    | VAZIO
    ;

paramList
    : paramDecl (COMMA paramDecl)*
    ;

paramDecl
    : tipo AMP? IDENTIFIER (LBRACKET RBRACKET)*
    ;

tipo
    : TIPO_INTEIRO
    | TIPO_REAL
    | TIPO_CADEIA
    | TIPO_LOGICO
    | TIPO_CARACTER
    ;

stmtBlock
    : (varDecl | statement)*
    ;

varDecl
    : tipo IDENTIFIER (ASSIGN expr)? (COMMA IDENTIFIER (ASSIGN expr)?)* SEMICOLON?
    | tipo IDENTIFIER LBRACKET expr RBRACKET (LBRACKET expr RBRACKET)? SEMICOLON?
    ;

statement
    : assignStmt SEMICOLON?
    | ifStmt
    | forStmt
    | whileStmt
    | doWhileStmt
    | switchStmt
    | writeStmt SEMICOLON?
    | readStmt SEMICOLON?
    | returnStmt SEMICOLON?
    | breakStmt SEMICOLON?
    | funcCallStmt SEMICOLON?
    | clearStmt SEMICOLON?
    ;

assignStmt
    : target (ASSIGN | PLUS_ASSIGN | MINUS_ASSIGN | STAR_ASSIGN | SLASH_ASSIGN) expr
    | target (INCREMENT | DECREMENT)
    | (INCREMENT | DECREMENT) target
    ;

target
    : IDENTIFIER (LBRACKET expr RBRACKET (LBRACKET expr RBRACKET)?)?
    ;

ifStmt
    : SE LPAREN expr RPAREN LBRACE stmtBlock RBRACE (SENAO LBRACE stmtBlock RBRACE)?
    ;

forStmt
    : PARA LPAREN forInit SEMICOLON expr SEMICOLON forUpdate RPAREN LBRACE stmtBlock RBRACE
    ;

forInit
    : tipo? IDENTIFIER ASSIGN expr
    |
    ;

forUpdate
    : IDENTIFIER (ASSIGN expr | INCREMENT | DECREMENT)
    | (INCREMENT | DECREMENT) IDENTIFIER
    |
    ;

whileStmt
    : ENQUANTO LPAREN expr RPAREN LBRACE stmtBlock RBRACE
    ;

doWhileStmt
    : FACA LBRACE stmtBlock RBRACE ENQUANTO LPAREN expr RPAREN SEMICOLON?
    ;

switchStmt
    : ESCOLHA LPAREN expr RPAREN LBRACE caseBlock* defaultBlock? RBRACE
    ;

caseBlock
    : CASO expr COLON stmtBlock
    ;

defaultBlock
    : CONTRARIO COLON stmtBlock
    ;

writeStmt
    : ESCREVA LPAREN exprList RPAREN
    ;

readStmt
    : LEIA LPAREN IDENTIFIER (COMMA IDENTIFIER)* RPAREN
    ;

returnStmt
    : RETORNE expr?
    ;

breakStmt
    : PARE
    ;

funcCallStmt
    : IDENTIFIER LPAREN exprList? RPAREN
    ;

clearStmt
    : LIMPATELA
    ;

exprList
    : expr (COMMA expr)*
    ;

expr
    : orExpr
    ;

orExpr
    : andExpr ((OR | OU) andExpr)*
    ;

andExpr
    : notExpr ((AND | E_OP) notExpr)*
    ;

notExpr
    : (NOT | NAO) notExpr
    | compExpr
    ;

compExpr
    : addExpr ((EQEQ | NEQ | GT | LT | GTE | LTE) addExpr)?
    ;

addExpr
    : mulExpr ((PLUS | MINUS) mulExpr)*
    ;

mulExpr
    : powExpr ((STAR | SLASH | PERCENT) powExpr)*
    ;

powExpr
    : unaryExpr (CARET unaryExpr)*
    ;

unaryExpr
    : MINUS unaryExpr
    | PLUS unaryExpr
    | postfixExpr
    ;

postfixExpr
    : primary (INCREMENT | DECREMENT)?
    ;

primary
    : INTEGER
    | REAL_NUMBER
    | STRING
    | CHAR_LITERAL
    | VERDADEIRO
    | FALSO
    | IDENTIFIER LBRACKET expr RBRACKET (LBRACKET expr RBRACKET)?
    | IDENTIFIER LPAREN exprList? RPAREN
    | IDENTIFIER
    | LPAREN expr RPAREN
    ;
