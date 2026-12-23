# Mini-Pascal — Compilador acadêmico

Projeto de Talyson, Italo e Diogo para a disciplina de Compiladores do
IFS Campus Itabaiana.

## Entregas implementadas

- Gramática EBNF em português, com exemplos válidos e inválidos.
- Scanner ANTLR: tokens, comentários, espaços e diagnósticos léxicos.
- Entrega de 23/12/2026: parser descendente recursivo, AST imutável,
  posições de origem e diagnósticos sintáticos em português.

Análise semântica (06/01/2027) e código intermediário (13/01/2027) são as
próximas etapas. O parser aceita construções sintaticamente corretas mesmo
quando envolvem variáveis não declaradas ou tipos incompatíveis.

## Requisitos e testes

JDK 21 ou superior, Maven 3.9+ e acesso à internet na primeira execução para
baixar ANTLR 4.13.2, JUnit 5 e plugins. O projeto compila para Java 21.

```sh
java -version
mvn -version
mvn clean test
```

A suíte contém 50 casos: 10 léxicos e 40 sintáticos, incluindo precedência,
associatividade, estrutura da AST, entrada/saída, laços, condicionais, blocos,
erros e posições. O Maven regenera o scanner a partir de `MiniPascalLexer.g4`.

## Executar

Na raiz do projeto, valide o programa e imprima a AST:

```sh
mvn compile exec:java -Dexec.args="examples/exemplo.pas"
```

O modo explícito `--ast` produz o mesmo resultado. Para listar somente tokens:

```sh
mvn compile exec:java -Dexec.args="--tokens examples/exemplo.pas"
```

No PowerShell, com o Maven instalado no caminho usado durante a validação:

```powershell
cd E:\Projeto-Compiladores
& "F:\Downloads\maven-pronto\apache-maven-3.10.3\bin\mvn.cmd" clean test
& "F:\Downloads\maven-pronto\apache-maven-3.10.3\bin\mvn.cmd" compile exec:java "-Dexec.args=examples/exemplo.pas"
& "F:\Downloads\maven-pronto\apache-maven-3.10.3\bin\mvn.cmd" compile exec:java "-Dexec.args=--tokens examples/exemplo.pas"
```

No IntelliJ, importe `pom.xml`, selecione JDK 21 e execute
`br.edu.ifs.minipascal.Main` com o argumento `examples/exemplo.pas`.

O parser para no primeiro erro e não devolve AST parcial. Os diagnósticos
informam linha e coluna baseadas em 1, o elemento esperado e o encontrado.
A posição de um item ausente corresponde ao próximo token ou ao fim do arquivo.
Códigos de saída da aplicação: 0 para sucesso, 1 para uso/arquivo inválido,
2 para erro léxico e 3 para erro sintático. O Maven pode apresentar seu próprio
código de falha ao envolver a aplicação.

## Exemplos para demonstração

- `examples/exemplo.pas`: declarações, atribuições, condicional e laço.
- `examples/entrada-logica.pas`: entrada, texto e operadores lógicos.
- `examples/invalidos/sem-ponto-e-virgula.pas`: falta de separador.
- `examples/invalidos/sem-entao.pas`: falta de palavra reservada.
- `examples/invalidos/erro-lexico.pas`: caractere inválido.

`leia` e `escreva` são analisados e representados na AST; esta entrega não
executa os comandos do programa fonte. A referência completa da linguagem
está em [docs/gramatica-ebnf.md](docs/gramatica-ebnf.md).
O roteiro da entrega está em [docs/entrega-3.md](docs/entrega-3.md).

## Organização

- `src/main/antlr4/.../lexer/MiniPascalLexer.g4`: regras do scanner.
- `src/main/java/.../lexer/`: diagnósticos léxicos.
- `src/main/java/.../parser/`: parser e exceção de compilação.
- `src/main/java/.../ast/`: nós e impressão da AST.
- `src/main/java/.../Main.java`: interface de terminal.
- `src/test/java/`: testes JUnit.

As palavras reservadas são `programa variaveis inteiro real texto inicio fim
se entao senao enquanto faca leia escreva e ou nao`, sem acentos e sem distinção
entre maiúsculas e minúsculas. Tokens internos como `PROGRAM` mantêm os nomes
em inglês. Atribuição usa `:=` e o programa termina com `fim.`.

A pasta `target/` contém arquivos gerados pelo Maven e não deve ser editada
manualmente. O repositório original a versiona; ao preparar commits, selecione
os fontes, exemplos, documentação e `pom.xml`, evitando incluir relatórios e
arquivos compilados específicos da máquina.
