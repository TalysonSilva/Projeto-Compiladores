lexer grammar MiniPascalLexer;

options {
    caseInsensitive = true;
}

// Palavras reservadas
PROGRAM : 'program';
VAR     : 'var';
INTEGER : 'integer';
REAL    : 'real';
STRING  : 'string';
BEGIN   : 'begin';
END     : 'end';
IF      : 'if';
THEN    : 'then';
ELSE    : 'else';
WHILE   : 'while';
DO      : 'do';
READ    : 'read';
WRITE   : 'write';
AND     : 'and';
OR      : 'or';
NOT     : 'not';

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
