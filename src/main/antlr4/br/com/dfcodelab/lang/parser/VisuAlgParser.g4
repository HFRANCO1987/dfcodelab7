parser grammar VisuAlgParser;

options { tokenVocab = VisuAlgLexer; }

programa
    : nl? ALGORITMO STRING nl varBlock? subPrograms? INICIO nl commandBlock FIMALGORITMO nl? EOF
    ;

nl : NL+ ;

varBlock
    : VAR nl (varDecl nl)*
    ;

varDecl
    : IDENTIFIER (COMMA IDENTIFIER)* COLON tipo
    ;

tipo
    : TIPO_INTEIRO
    | TIPO_REAL
    | TIPO_CARACTERE
    | TIPO_LOGICO
    | vectorType
    ;

vectorType
    : VETOR LBRACKET expr DOTDOT expr (COMMA expr DOTDOT expr)? RBRACKET DE tipoBase
    ;

tipoBase
    : TIPO_INTEIRO
    | TIPO_REAL
    | TIPO_CARACTERE
    | TIPO_LOGICO
    ;

subPrograms
    : (functionDecl | procedureDecl)+
    ;

functionDecl
    : FUNCAO IDENTIFIER LPAREN paramList? RPAREN COLON tipoBase nl varBlock? INICIO nl commandBlock FIMFUNCAO nl
    ;

procedureDecl
    : PROCEDIMENTO IDENTIFIER LPAREN paramList? RPAREN nl varBlock? INICIO nl commandBlock FIMPROCEDIMENTO nl
    ;

paramList
    : paramDecl (SEMICOLON paramDecl)*
    ;

paramDecl
    : VAR? IDENTIFIER (COMMA IDENTIFIER)* COLON tipo
    ;

commandBlock
    : (command nl)*
    ;

command
    : assignment
    | ifCmd
    | forCmd
    | whileCmd
    | repeatCmd
    | switchCmd
    | writeCmd
    | writelnCmd
    | readCmd
    | returnCmd
    | funcCallCmd
    | clearCmd
    ;

assignment
    : IDENTIFIER ASSIGN expr
    | arrayAccess ASSIGN expr
    ;

ifCmd
    : SE expr ENTAO nl commandBlock (SENAO nl commandBlock)? FIMSE
    ;

forCmd
    : PARA IDENTIFIER DE expr ATE expr (PASSO expr)? FACA nl commandBlock FIMPARA
    ;

whileCmd
    : ENQUANTO expr FACA nl commandBlock FIMENQUANTO
    ;

repeatCmd
    : REPITA nl commandBlock ATE expr
    ;

switchCmd
    : ESCOLHA expr nl caseBlock* outroCase? FIMESCOLHA
    ;

caseBlock
    : CASO expr (COMMA expr)* nl commandBlock
    ;

outroCase
    : OUTROCASO nl commandBlock
    ;

writeCmd
    : ESCREVA LPAREN writeExprList RPAREN
    ;

writelnCmd
    : ESCREVAL LPAREN writeExprList RPAREN
    ;

writeExprList
    : writeArg (COMMA writeArg)*
    ;

writeArg
    : expr formatSpec?
    ;

formatSpec
    : COLON INTEGER (COLON INTEGER)?
    ;

readCmd
    : LEIA LPAREN IDENTIFIER (COMMA IDENTIFIER)* RPAREN
    ;

returnCmd
    : RETORNE expr
    ;

funcCallCmd
    : IDENTIFIER LPAREN exprList? RPAREN
    ;

clearCmd
    : LIMPATELA
    ;

exprList
    : expr (COMMA expr)*
    ;

arrayAccess
    : IDENTIFIER LBRACKET expr (COMMA expr)* RBRACKET
    ;

expr
    : orExpr
    ;

orExpr
    : andExpr (OU andExpr)*
    ;

andExpr
    : notExpr (E_OP notExpr)*
    ;

notExpr
    : NAO notExpr
    | compExpr
    ;

compExpr
    : addExpr ((EQ | NEQ | GT | LT | GTE | LTE) addExpr)?
    ;

addExpr
    : mulExpr ((PLUS | MINUS) mulExpr)*
    ;

mulExpr
    : powExpr ((STAR | SLASH | MOD | DIV | PERCENT) powExpr)*
    ;

powExpr
    : unaryExpr (CARET unaryExpr)*
    ;

unaryExpr
    : MINUS unaryExpr
    | PLUS unaryExpr
    | primary
    ;

primary
    : INTEGER
    | REAL_NUMBER
    | STRING
    | VERDADEIRO
    | FALSO
    | arrayAccess
    | funcCall
    | IDENTIFIER
    | LPAREN expr RPAREN
    ;

funcCall
    : IDENTIFIER LPAREN exprList? RPAREN
    ;
