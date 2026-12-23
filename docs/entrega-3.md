# Entrega 3 — Análise sintática e AST — 23/12/2026

## Funcionamento

O arquivo fonte UTF-8 é transformado em tokens pelo scanner ANTLR. Antes da
análise sintática, qualquer erro léxico interrompe o processamento. O parser
consome todos os tokens, incluindo a exigência do fim do arquivo depois de `.`.
Cada método corresponde a uma produção da EBNF e constrói diretamente nós
Java da AST, sem uma árvore concreta intermediária.

A AST usa records imutáveis; listas são copiadas e cada nó guarda linha e coluna.
Há nós para programa, bloco, declaração, atribuição, leitura, escrita,
condicional, repetição, operação binária, unária, literal e referência a variável.
A alternativa ausente de uma condicional é representada por `null`.
Nomes preservam a grafia original; números preservam seu lexema para não
antecipar decisões de precisão e tipos. Strings decodificam `''` para `'`.

A associatividade à esquerda é implementada pelos laços de consumo dos operadores.
Assim, `x := 1 + 2 * 3` gera, resumidamente:

```text
Atribuicao
  Nome x
  Binaria +
    Literal INTEGER "1"
    Binaria *
      Literal INTEGER "2"
      Literal INTEGER "3"
```

## Demonstração

1. Execute `mvn clean test`: 50 casos devem passar.
2. Execute `mvn compile exec:java -Dexec.args="examples/exemplo.pas"`.
3. Mostre declarações, a condicional e o laço na AST com posições de origem.
4. Repita com `examples/entrada-logica.pas` para mostrar `nao`, `e` e `ou`.
5. Execute com `examples/invalidos/sem-ponto-e-virgula.pas`.
   O diagnóstico deve apontar linha 4, coluna 5, esperando o separador.
6. Execute com `examples/invalidos/sem-entao.pas`.
   O diagnóstico deve apontar linha 4, coluna 9, esperando `entao`.
7. Execute com `examples/invalidos/erro-lexico.pas`.
   O diagnóstico léxico deve apontar linha 3, coluna 12, sem gerar AST.

Os testes verificam a estrutura dos nós para precedência e associatividade,
todos os operadores relacionais, ligação do `senao`, blocos aninhados, posições,
rejeição de tokens extras e diagnósticos em entradas truncadas e inválidas.

## Limites e etapas seguintes

A análise interrompe no primeiro erro, exibindo um diagnóstico controlado, sem
stack trace no terminal. Não há recuperação para listar vários erros sintáticos.
O modo `--tokens` mantém disponível a demonstração da entrega léxica.

O parser segue a EBNF existente, inclusive seus limites: parênteses agrupam
apenas aritmética; `nao` ocorre no máximo uma vez por comparação; entrada e
saída recebem um argumento. O `senao` pertence ao `se` livre mais próximo.

Este módulo não executa o programa fonte. Não verifica declarações, escopos ou
tipos e não gera código intermediário. O enunciado mistura uma referência a
erros semânticos na entrega 3 com a entrega própria de 06/01/2027; a análise
semântica permanece explicitamente pendente nesta versão.

## Instalar a cópia entregue no Windows

O ZIP contém os fontes na raiz e exclui `.git/` e `target/`. Faça uma cópia
local do projeto antes de extrair e sobreponha os arquivos em
`E:\Projeto-Compiladores`. Preserve a pasta `.git` do clone existente.
Execute os testes pelo caminho completo de `mvn.cmd` documentado no README.
A extração não envia alterações ao GitHub.
