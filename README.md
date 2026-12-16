# Mini-Pascal — Compilador acadêmico

Projeto da disciplina de Compiladores - IFS Campus Itabaiana.

## Stack

- Java 26
- ANTLR 4.13.2
- Maven
- JUnit 5
- IntelliJ IDEA

## Escopo concluído nesta versão

- Fase 1: gramática EBNF documentada em `docs/gramatica-ebnf.md`.
- Fase 2: Scanner ANTLR em `MiniPascalLexer.g4`, com testes unitários.
- Parser, AST, análise semântica e código intermediário serão desenvolvidos nas próximas fases.

## Requisitos

Instale um JDK 21 e Maven 3.9+ (ou use o Maven Wrapper, caso seja adicionado ao repositório).

Verifique:

```bash
java -version
mvn -version
```

## Executar os testes

Na raiz do projeto:

```bash
mvn clean test
```

O plugin ANTLR gera as classes Java durante a fase `generate-sources`.

## Executar o Scanner

Compile:

```bash
mvn clean package
```

Execute a classe `br.edu.ifs.minipascal.Main` passando o caminho do arquivo `.pas`.
No IntelliJ, configure o argumento do programa como:

```text
examples/exemplo.pas
```

Ou adicione temporariamente o plugin `exec-maven-plugin` ao `pom.xml` e execute:

```bash
mvn exec:java -Dexec.mainClass=br.edu.ifs.minipascal.Main -Dexec.args="examples/exemplo.pas"
```

## Organização

```text
mini-pascal/
├── docs/
│   └── gramatica-ebnf.md
├── examples/
│   └── exemplo.pas
├── src/
│   ├── main/
│   │   ├── antlr4/br/edu/ifs/minipascal/lexer/
│   │   │   └── MiniPascalLexer.g4
│   │   └── java/br/edu/ifs/minipascal/
│   │       ├── Main.java
│   │       └── lexer/
│   │           ├── LexerError.java
│   │           └── LexerErrorListener.java
│   └── test/java/br/edu/ifs/minipascal/lexer/
│       └── MiniPascalLexerTest.java
└── pom.xml
```

## Observações

O Scanner reconhece palavras reservadas sem diferenciar maiúsculas de minúsculas.
Espaços em branco, comentários `{ ... }`, `(* ... *)` e `// ...` são descartados.
Erros de caracteres não reconhecidos são capturados com linha e coluna.
