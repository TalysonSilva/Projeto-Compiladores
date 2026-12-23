package br.edu.ifs.minipascal.lexer;

import org.antlr.v4.runtime.CharStreams;
import org.antlr.v4.runtime.CommonTokenStream;
import org.antlr.v4.runtime.Token;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class MiniPascalLexerTest {

    private record LexResult(List<Token> tokens, LexerErrorListener errors) {
    }

    private LexResult lex(String source) {
        var lexer = new MiniPascalLexer(CharStreams.fromString(source));
        var errors = new LexerErrorListener();

        lexer.removeErrorListeners();
        lexer.addErrorListener(errors);

        var stream = new CommonTokenStream(lexer);
        stream.fill();

        return new LexResult(
                stream.getTokens().stream()
                        .filter(token -> token.getType() != Token.EOF)
                        .toList(),
                errors
        );
    }

    @Test
    void shouldRecognizeReservedWordsAndIdentifier() {
        var result = lex("programa variaveis inteiro real texto inicio fim se entao senao enquanto faca leia escreva e ou nao");

        assertFalse(result.errors().hasErrors());
        assertEquals(
                List.of("PROGRAM", "VAR", "INTEGER", "REAL", "STRING",
                        "BEGIN", "END", "IF", "THEN", "ELSE", "WHILE",
                        "DO", "READ", "WRITE", "AND", "OR", "NOT"),
                result.tokens().stream()
                        .map(token -> MiniPascalLexer.VOCABULARY.getSymbolicName(token.getType()))
                        .toList()
        );
    }

    @Test
    void shouldRecognizeIdentifiersAndNumbers() {
        var result = lex("contador_1 123 45.67");

        assertFalse(result.errors().hasErrors());
        assertEquals(
                List.of("IDENTIFIER", "INTEGER_LITERAL", "REAL_LITERAL"),
                result.tokens().stream()
                        .map(token -> MiniPascalLexer.VOCABULARY.getSymbolicName(token.getType()))
                        .toList()
        );
    }

    @Test
    void shouldRecognizeOperatorsAndPunctuation() {
        var result = lex(":= + - * / = <> > < >= <= : ; , . ( )");

        assertFalse(result.errors().hasErrors());
        assertEquals(
                List.of("ASSIGN", "PLUS", "MINUS", "STAR", "SLASH",
                        "EQUAL", "NOT_EQUAL", "GREATER", "LESS",
                        "GREATER_EQ", "LESS_EQ", "COLON", "SEMICOLON",
                        "COMMA", "DOT", "LEFT_PAREN", "RIGHT_PAREN"),
                result.tokens().stream()
                        .map(token -> MiniPascalLexer.VOCABULARY.getSymbolicName(token.getType()))
                        .toList()
        );
    }

    @Test
    void shouldRecognizeStringsIncludingEscapedQuote() {
        var result = lex("'Ola mundo' 'D''agua'");

        assertFalse(result.errors().hasErrors());
        assertEquals(2, result.tokens().size());
        assertEquals("'Ola mundo'", result.tokens().get(0).getText());
        assertEquals("'D''agua'", result.tokens().get(1).getText());
    }

    @Test
    void shouldIgnoreWhitespaceAndComments() {
        var result = lex("""
                variaveis { comentario de linha única }
                x: inteiro; (* comentário
                em várias linhas *)
                // comentário de linha
                x := 10;
                """);

        assertFalse(result.errors().hasErrors());
        assertEquals(
                List.of("VAR", "IDENTIFIER", "COLON", "INTEGER", "SEMICOLON",
                        "IDENTIFIER", "ASSIGN", "INTEGER_LITERAL", "SEMICOLON"),
                result.tokens().stream()
                        .map(token -> MiniPascalLexer.VOCABULARY.getSymbolicName(token.getType()))
                        .toList()
        );
    }

    @Test
    void shouldTreatReservedWordsWithoutCaseSensitivity() {
        var result = lex("PROGRAMA Programa programa");

        assertFalse(result.errors().hasErrors());
        assertEquals(3, result.tokens().size());
        assertTrue(result.tokens().stream()
                .allMatch(token -> token.getType() == MiniPascalLexer.PROGRAM));
    }

    @Test
    void shouldReportInvalidCharacterWithLineAndColumn() {
        var result = lex("""
                variaveis x: inteiro;
                x := 10 @ 2;
                """);

        assertTrue(result.errors().hasErrors());
        assertEquals(2, result.errors().getErrors().get(0).line());
        assertEquals(9, result.errors().getErrors().get(0).column());
    }

    @Test
    void shouldTreatEnglishKeywordsAsIdentifiers() {
        var result = lex("program var integer string begin end if then else while do read write and or not");

        assertFalse(result.errors().hasErrors());
        assertEquals(16, result.tokens().size());
        assertTrue(result.tokens().stream()
                .allMatch(token -> token.getType() == MiniPascalLexer.IDENTIFIER));
    }

    @Test
    void shouldKeepIdentifiersWithKeywordPrefixes() {
        var result = lex("programa1 inteiro_total inicio_bloco enquanto2 escreva_nome senao1 e2 ou3 nao4");

        assertFalse(result.errors().hasErrors());
        assertEquals(9, result.tokens().size());
        assertTrue(result.tokens().stream()
                .allMatch(token -> token.getType() == MiniPascalLexer.IDENTIFIER));
    }

    @Test
    void shouldTokenizePortugueseExampleFile() throws java.io.IOException {
        var source = java.nio.file.Files.readString(java.nio.file.Path.of("examples/exemplo.pas"));
        var result = lex(source);

        assertFalse(result.errors().hasErrors());
        assertEquals(MiniPascalLexer.PROGRAM, result.tokens().get(0).getType());
        assertEquals(MiniPascalLexer.DOT, result.tokens().get(result.tokens().size() - 1).getType());
        assertTrue(result.tokens().stream().anyMatch(token -> token.getType() == MiniPascalLexer.IF));
        assertTrue(result.tokens().stream().anyMatch(token -> token.getType() == MiniPascalLexer.WHILE));
    }
}
