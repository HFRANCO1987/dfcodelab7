lexer grammar VisuAlgLexer;

// Keywords
ALGORITMO   : A L G O R I T M O ;
VAR         : V A R ;
INICIO      : I N I C I O ;
FIMALGORITMO: F I M A L G O R I T M O ;
SE          : S E ;
ENTAO       : E N T A O ;
SENAO       : S E N A O ;
FIMSE       : F I M S E ;
PARA        : P A R A ;
DE          : D E ;
ATE         : A T E ;
PASSO       : P A S S O ;
FACA        : F A C A ;
FIMPARA     : F I M P A R A ;
ENQUANTO    : E N Q U A N T O ;
FIMENQUANTO : F I M E N Q U A N T O ;
REPITA      : R E P I T A ;
ESCOLHA     : E S C O L H A ;
CASO        : C A S O ;
OUTROCASO   : O U T R O C A S O ;
FIMESCOLHA  : F I M E S C O L H A ;
FUNCAO      : F U N C A O ;
PROCEDIMENTO: P R O C E D I M E N T O ;
FIMFUNCAO   : F I M F U N C A O ;
FIMPROCEDIMENTO : F I M P R O C E D I M E N T O ;
RETORNE     : R E T O R N E ;
TIPO_INTEIRO: I N T E I R O ;
TIPO_REAL   : R E A L ;
TIPO_CARACTERE: C A R A C T E R E ;
TIPO_LOGICO : L O G I C O ;
VETOR       : V E T O R ;
REGISTRO    : R E G I S T R O ;
FIMREGISTRO : F I M R E G I S T R O ;
ESCREVA     : E S C R E V A ;
ESCREVAL    : E S C R E V A L ;
LEIA        : L E I A ;
LIMPATELA   : L I M P A T E L A ;

VERDADEIRO  : V E R D A D E I R O ;
FALSO       : F A L S O ;

// Logical operators (keywords)
E_OP        : E ;
OU          : O U ;
NAO         : N A O ;
MOD         : M O D ;
DIV         : D I V ;

// Operators
ASSIGN      : '<-' ;
PLUS        : '+' ;
MINUS       : '-' ;
STAR        : '*' ;
SLASH       : '/' ;
CARET       : '^' ;
PERCENT     : '%' ;
EQ          : '=' ;
NEQ         : '<>' ;
GT          : '>' ;
LT          : '<' ;
GTE         : '>=' ;
LTE         : '<=' ;

// Delimiters
LPAREN      : '(' ;
RPAREN      : ')' ;
LBRACKET    : '[' ;
RBRACKET    : ']' ;
COMMA       : ',' ;
COLON       : ':' ;
SEMICOLON   : ';' ;
DOTDOT      : '..' ;
DOT         : '.' ;

// Literals
REAL_NUMBER : DIGIT+ '.' DIGIT+ ;
INTEGER     : DIGIT+ ;
STRING      : '"' (~["\r\n])* '"' ;

// Identifier
IDENTIFIER  : LETTER (LETTER | DIGIT | '_')* ;

// Newline as statement separator
NL          : ('\r'? '\n')+ ;

// Comments
LINE_COMMENT : '//' ~[\r\n]* -> skip ;
BLOCK_COMMENT: '{' ~[}]* '}' -> skip ;

// Whitespace (not newlines)
WS          : [ \t]+ -> skip ;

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
