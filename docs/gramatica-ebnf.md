# Mini-Pascal — Gramática EBNF (Fase 1)

## 1. Objetivo e escopo

A Mini-Pascal é uma linguagem imperativa reduzida, inspirada na sintaxe Pascal.
O programa contém um bloco principal, declarações simples, comandos de entrada
e saída, expressões, condicionais e repetição `while`.

Tipos primitivos: `integer`, `real` e `string`.

Não fazem parte do escopo: funções, procedimentos, vetores, matrizes, registros,
classes, ponteiros e alocação dinâmica.

A linguagem não diferencia maiúsculas de minúsculas em palavras reservadas e
identificadores. Os identificadores preservam o texto original para exibição.

## 2. Convenções

- `{ X }` na notação EBNF significa zero ou mais repetições.
- `[ X ]` significa elemento opcional.
- `|` representa alternativa.
- Terminais são escritos entre aspas.
- Cada programa começa com `program` e termina com `.`.
- Atribuição usa `:=`.
- Blocos usam `begin` e `end`.
- Declarações ficam após uma única seção `var`.

## 3. Gramática EBNF

```ebnf
programa              = "program", identificador, ";", bloco, "." ;

bloco                 = [ secao_declaracoes ], "begin",
                        [ lista_comandos ], "end" ;

secao_declaracoes     = "var", declaracao_variavel,
                        { declaracao_variavel } ;

declaracao_variavel   = lista_identificadores, ":", tipo, ";" ;

lista_identificadores = identificador, { ",", identificador } ;

tipo                  = "integer" | "real" | "string" ;

lista_comandos        = comando, { ";", comando }, [ ";" ] ;

comando               = atribuicao
                      | entrada
                      | saida
                      | condicional
                      | repeticao
                      | bloco ;

atribuicao            = identificador, ":=", expressao ;

entrada               = "read", "(", identificador, ")" ;

saida                 = "write", "(", expressao, ")" ;

condicional           = "if", expressao_logica, "then", comando,
                        [ "else", comando ] ;

repeticao             = "while", expressao_logica, "do", comando ;

expressao             = expressao_aditiva ;

expressao_aditiva     = expressao_multiplicativa,
                        { ("+" | "-"), expressao_multiplicativa } ;

expressao_multiplicativa
                      = fator, { ("*" | "/"), fator } ;

fator                 = numero
                      | cadeia
                      | identificador
                      | "(", expressao, ")"
                      | ("+" | "-"), fator ;

expressao_logica      = expressao_or ;

expressao_or          = expressao_and, { "or", expressao_and } ;

expressao_and         = expressao_not, { "and", expressao_not } ;

expressao_not         = [ "not" ], expressao_relacional ;

expressao_relacional  = expressao,
                        [ operador_relacional, expressao ] ;

operador_relacional   = "=" | "<>" | ">" | "<" | ">=" | "<=" ;

identificador         = letra, { letra | digito | "_" } ;

numero                = digito, { digito },
                        [ ".", digito, { digito } ] ;

cadeia                = "'", { caractere_de_cadeia | "''" }, "'" ;

letra                 = "A".."Z" | "a".."z" ;
digito                = "0".."9" ;
```

Observação: `caractere_de_cadeia` representa qualquer caractere permitido dentro
de uma string, exceto quebra de linha e aspa simples isolada. Duas aspas simples
consecutivas (`''`) representam uma aspa dentro do texto.

## 4. Precedência e associatividade

Da maior para a menor precedência:

| Nível | Operadores | Associatividade |
|---|---|---|
| 1 | Parênteses | — |
| 2 | `not`, unários `+` e `-` | Direita |
| 3 | `*`, `/` | Esquerda |
| 4 | `+`, `-` | Esquerda |
| 5 | `=`, `<>`, `>`, `<`, `>=`, `<=` | Não associativos |
| 6 | `and` | Esquerda |
| 7 | `or` | Esquerda |

A gramática permite no máximo uma operação relacional em cada
`expressao_relacional`. Assim, expressões como `a < b < c` não são aceitas.

## 5. Exemplos válidos

### Declaração, atribuição e saída

```pascal
program Exemplo;
var
    idade: integer;
    altura: real;
    nome: string;
begin
    idade := 25;
    altura := 1.75;
    nome := 'Ana';
    write(idade);
    write(nome);
end.
```

### Condicional e repetição

```pascal
program Controle;
var
    contador: integer;
begin
    contador := 0;
    while contador < 5 do
    begin
        if contador = 3 then
            write('Tres')
        else
            write(contador);
        contador := contador + 1;
    end;
end.
```

### Entrada

```pascal
program Entrada;
var
    numero: integer;
begin
    read(numero);
    write(numero * 2);
end.
```

## 6. Exemplos inválidos

| Trecho | Motivo |
|---|---|
| `x = 10;` | A atribuição exige `:=`. |
| `x := ;` | Expressão ausente. |
| `if x > 0 write(x);` | Falta `then`. |
| `while x < 10 write(x);` | Falta `do`. |
| `var x integer;` | Falta `:` entre identificador e tipo. |
| `begin x := 1;` | Bloco não foi encerrado com `end`. |
| `a < b < c` | Mais de um operador relacional na mesma expressão. |

## 7. Decisões e limites da versão

- A declaração de variáveis aceita vários identificadores do mesmo tipo:
  `a, b, c: integer;`.
- Uma seção `var` pode conter uma ou mais declarações.
- O bloco principal pode não ter declarações e pode estar vazio.
- `read` recebe exatamente um identificador.
- `write` recebe exatamente uma expressão.
- Não há ponto e vírgula obrigatório imediatamente antes de `else`.
- A compatibilidade de tipos será verificada na análise semântica, não na análise léxica.
- Divisão por zero e outras condições dependentes dos valores serão tratadas em etapa posterior, se necessário.
