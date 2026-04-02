lexer grammar PortugolLexer;

// Keywords
PROGRAMA    : P R O G R A M A ;
FUNCAO      : F U N C A O ;
VAZIO       : V A Z I O ;
TIPO_INTEIRO: I N T E I R O ;
TIPO_REAL   : R E A L ;
TIPO_CADEIA : C A D E I A ;
TIPO_LOGICO : L O G I C O ;
TIPO_CARACTER: C A R A C T E R ;
SE          : S E ;
SENAO       : S E N A O ;
PARA        : P A R A ;
ENQUANTO    : E N Q U A N T O ;
FACA        : F A C A ;
ESCOLHA     : E S C O L H A ;
CASO        : C A S O ;
CONTRARIO   : C O N T R A R I O ;
PARE        : P A R E ;
RETORNE     : R E T O R N E ;
CONST       : C O N S T ;
INCLUA      : I N C L U A ;
BIBLIOTECA  : B I B L I O T E C A ;
ESCREVA     : E S C R E V A ;
LEIA        : L E I A ;
LIMPATELA   : L I M P A T E L A ;

VERDADEIRO  : V E R D A D E I R O ;
FALSO       : F A L S O ;

// Logical operators as keywords
E_OP        : E ;
OU          : O U ;
NAO         : N A O ;

// Compound operators
INCREMENT   : '++' ;
DECREMENT   : '--' ;
PLUS_ASSIGN : '+=' ;
MINUS_ASSIGN: '-=' ;
STAR_ASSIGN : '*=' ;
SLASH_ASSIGN: '/=' ;
EQEQ        : '==' ;
NEQ         : '!=' ;
GTE         : '>=' ;
LTE         : '<=' ;
AND         : '&&' ;
OR          : '||' ;
NOT         : '!' ;

// Single-char operators
ASSIGN      : '=' ;
PLUS        : '+' ;
MINUS       : '-' ;
STAR        : '*' ;
SLASH       : '/' ;
CARET       : '^' ;
PERCENT     : '%' ;
GT          : '>' ;
LT          : '<' ;
AMP         : '&' ;

// Delimiters
LBRACE      : '{' ;
RBRACE      : '}' ;
LPAREN      : '(' ;
RPAREN      : ')' ;
LBRACKET    : '[' ;
RBRACKET    : ']' ;
COMMA       : ',' ;
COLON       : ':' ;
SEMICOLON   : ';' ;
DOT         : '.' ;

// Literals
REAL_NUMBER : DIGIT+ '.' DIGIT+ ;
INTEGER     : DIGIT+ ;
STRING      : '"' (~["\r\n\\] | '\\' .)* '"' ;
CHAR_LITERAL: '\'' (~['\r\n\\] | '\\' .) '\'' ;

// Identifier
IDENTIFIER  : LETTER (LETTER | DIGIT | '_')* ;

// Comments
LINE_COMMENT : '//' ~[\r\n]* -> skip ;
BLOCK_COMMENT: '/*' .*? '*/' -> skip ;

// Whitespace (including newlines - Portugol uses braces)
WS          : [ \t\r\n]+ -> skip ;

// Case-insensitive fragments
fragment A : [aA] ; fragment B : [bB] ; fragment C : [cC] ; fragment D : [dD] ;
fragment E : [eE] ; fragment F : [fF] ; fragment G : [gG] ; fragment H : [hH] ;
fragment I : [iI] ; fragment J : [jJ] ; fragment K : [kK] ; fragment L : [lL] ;
fragment M : [mM] ; fragment N : [nN] ; fragment O : [oO] ; fragment P : [pP] ;
fragment Q : [qQ] ; fragment R : [rR] ; fragment S : [sS] ; fragment T : [tT] ;
fragment U : [uU] ; fragment V : [vV] ; fragment W : [wW] ; fragment X : [xX] ;
fragment Y : [yY] ; fragment Z : [zZ] ;

fragment DIGIT  : [0-9] ;
fragment LETTER : [a-zA-Z_] ;
