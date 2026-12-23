# Mini-Pascal — Gramática EBNF (Fase 1)

## 1. Objetivo e escopo

A Mini-Pascal é uma linguagem imperativa reduzida, inspirada na sintaxe Pascal.
O programa contém um bloco principal, declarações simples, comandos de entrada
e saída, expressões, condicionais e repetição `enquanto`.

Tipos primitivos: `inteiro`, `real` e `texto`.

Não fazem parte do escopo: funções, procedimentos, vetores, matrizes, registros,
classes, ponteiros e alocação dinâmica.

A linguagem não diferencia maiúsculas de minúsculas em palavras reservadas e
identificadores. Os identificadores preservam o texto original para exibição.

## 2. Convenções

- `{ X }` na notação EBNF significa zero ou mais repetições.
- `[ X ]` significa elemento opcional.
- `|` representa alternativa.
- Terminais são escritos entre aspas.
- Cada programa começa com `programa` e termina com `.`.
- Atribuição usa `:=`.
- Blocos usam `inicio` e `fim`.
- Declarações ficam após uma única seção `variaveis`.

As palavras reservadas são escritas em português, sem acentos. Os nomes
internos dos tokens Java permanecem em inglês. `real` mantém a mesma grafia;
as antigas palavras inglesas passam a ser identificadores comuns.

## 3. Gramática EBNF

```ebnf
programa              = "programa", identificador, ";", bloco, "." ;

bloco                 = [ secao_declaracoes ], "inicio",
                        [ lista_comandos ], "fim" ;

secao_declaracoes     = "variaveis", declaracao_variavel,
                        { declaracao_variavel } ;

declaracao_variavel   = lista_identificadores, ":", tipo, ";" ;

lista_identificadores = identificador, { ",", identificador } ;

tipo                  = "inteiro" | "real" | "texto" ;

lista_comandos        = comando, { ";", comando }, [ ";" ] ;

comando               = atribuicao
                      | entrada
                      | saida
                      | condicional
                      | repeticao
                      | bloco ;

atribuicao            = identificador, ":=", expressao ;

entrada               = "leia", "(", identificador, ")" ;

saida                 = "escreva", "(", expressao, ")" ;

condicional           = "se", expressao_logica, "entao", comando,
                        [ "senao", comando ] ;

repeticao             = "enquanto", expressao_logica, "faca", comando ;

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

expressao_or          = expressao_and, { "ou", expressao_and } ;

expressao_and         = expressao_not, { "e", expressao_not } ;

expressao_not         = [ "nao" ], expressao_relacional ;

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
de uma cadeia de texto, exceto quebra de linha e aspa simples isolada. Duas aspas simples
consecutivas (`''`) representam uma aspa dentro do texto.

## 4. Precedência e associatividade

Da maior para a menor precedência:

| Nível | Operadores | Associatividade |
|---|---|---|
| 1 | Parênteses | — |
| 2 | Unários `+` e `-` | Direita |
| 3 | `*`, `/` | Esquerda |
| 4 | `+`, `-` | Esquerda |
| 5 | `=`, `<>`, `>`, `<`, `>=`, `<=` | Não associativos |
| 6 | `nao` (uma ocorrência por comparação) | — |
| 7 | `e` | Esquerda |
| 8 | `ou` | Esquerda |

A gramática permite no máximo uma operação relacional em cada
`expressao_relacional`. Assim, expressões como `a < b < c` não são aceitas.

## 5. Exemplos válidos

### Declaração, atribuição e saída

```pascal
programa Exemplo;
variaveis
    idade: inteiro;
    altura: real;
    nome: texto;
inicio
    idade := 25;
    altura := 1.75;
    nome := 'Ana';
    escreva(idade);
    escreva(nome);
fim.
```

### Condicional e repetição

```pascal
programa Controle;
variaveis
    contador: inteiro;
inicio
    contador := 0;
    enquanto contador < 5 faca
    inicio
        se contador = 3 entao
            escreva('Tres')
        senao
            escreva(contador);
        contador := contador + 1;
    fim;
fim.
```

### Entrada

```pascal
programa Entrada;
variaveis
    numero: inteiro;
inicio
    leia(numero);
    escreva(numero * 2);
fim.
```

## 6. Exemplos inválidos

| Trecho | Motivo |
|---|---|
| `x = 10;` | A atribuição exige `:=`. |
| `x := ;` | Expressão ausente. |
| `se x > 0 escreva(x);` | Falta `entao`. |
| `enquanto x < 10 escreva(x);` | Falta `faca`. |
| `variaveis x inteiro;` | Falta `:` entre identificador e tipo. |
| `inicio x := 1;` | Bloco não foi encerrado com `fim`. |
| `a < b < c` | Mais de um operador relacional na mesma expressão. |

## 7. Decisões e limites da versão

- A declaração de variáveis aceita vários identificadores do mesmo tipo:
  `a, b, c: inteiro;`.
- Uma seção `variaveis` pode conter uma ou mais declarações.
- O bloco principal pode não ter declarações e pode estar vazio.
- `leia` recebe exatamente um identificador.
- `escreva` recebe exatamente uma expressão.
- Não há ponto e vírgula obrigatório imediatamente antes de `senao`.
- A compatibilidade de tipos será verificada na análise semântica, não na análise léxica.
- Divisão por zero e outras condições dependentes dos valores serão tratadas em etapa posterior, se necessário.

## 8. Regras confirmadas na entrega sintática

- A produção `expressao_not` aplica `nao` à comparação inteira:
  `nao a = b` gera `nao (a = b)` na AST. A tabela de precedência foi
  alinhada à EBNF, sem alterar essa produção.
- Conforme a EBNF, parênteses agrupam expressões aritméticas, como
  `(a + b) * c`. Agrupamento lógico `(a < b)` e `nao nao a` não fazem parte
  desta versão. Combinações como `nao a = b e c < d ou x <> y` são aceitas.
- O `senao` pertence ao `se` anterior mais próximo ainda sem alternativa.
  Para associar a alternativa a um `se` externo, delimite o ramo interno
  com `inicio` e `fim`.
- Não se coloca `;` entre o ramo `entao` e seu `senao`. O separador fica
  depois da condicional completa quando há outro comando no mesmo bloco.
- Declarações em blocos internos são aceitas conforme a produção `bloco`.
  As regras de escopo e comparação de identificadores serão implementadas
  na etapa semântica; a AST preserva a grafia original.
