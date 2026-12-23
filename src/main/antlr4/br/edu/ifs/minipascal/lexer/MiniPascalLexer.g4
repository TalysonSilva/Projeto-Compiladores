lexer grammar MiniPascalLexer;

options {
    caseInsensitive = true;
}

// Palavras reservadas
PROGRAM : 'programa';
VAR     : 'variaveis';
INTEGER : 'inteiro';
REAL    : 'real';
STRING  : 'texto';
BEGIN   : 'inicio';
END     : 'fim';
IF      : 'se';
THEN    : 'entao';
ELSE    : 'senao';
WHILE   : 'enquanto';
DO      : 'faca';
READ    : 'leia';
WRITE   : 'escreva';
AND     : 'e';
OR      : 'ou';
NOT     : 'nao';

// Operadores relacionais (os maiores precisam vir antes dos menores)
ASSIGN      : ':=';
GREATER_EQ  : '>=';
LESS_EQ     : '<=';
NOT_EQUAL   : '<>';
EQUAL       : '=';
GREATER     : '>';
LESS        : '<';

// Operadores aritméticos
PLUS    : '+';
MINUS   : '-';
STAR    : '*';
SLASH   : '/';

// Delimitadores e pontuação
COLON           : ':';
SEMICOLON       : ';';
COMMA           : ',';
DOT             : '.';
LEFT_PAREN      : '(';
RIGHT_PAREN     : ')';

// Literais
REAL_LITERAL
    : DIGIT+ '.' DIGIT+
    ;

INTEGER_LITERAL
    : DIGIT+
    ;

// Pascal permite aspas simples; duas aspas simples representam uma aspa dentro da string.
STRING_LITERAL
    : '\'' ( '\'\'' | ~['\r\n] )* '\''
    ;

// Identificadores
IDENTIFIER
    : LETTER (LETTER | DIGIT | '_')*
    ;

// Comentários e espaços são descartados pelo Scanner.
BRACE_COMMENT
    : '{' .*? '}' -> skip
    ;

PAREN_COMMENT
    : '(*' .*? '*)' -> skip
    ;

LINE_COMMENT
    : '//' ~[\r\n]* -> skip
    ;

WHITESPACE
    : [ \t\r\n]+ -> skip
    ;

fragment LETTER : [a-z];
fragment DIGIT  : [0-9];
