package br.edu.ifs.minipascal.parser;

import br.edu.ifs.minipascal.ast.Ast.*;
import br.edu.ifs.minipascal.ast.AstPrinter;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.ValueSource;
import java.nio.file.Files;
import java.nio.file.Path;

import static br.edu.ifs.minipascal.parser.CompilationException.Phase.*;
import static org.junit.jupiter.api.Assertions.*;

class MiniPascalParserTest {
    private Program parseBody(String body) {
        return MiniPascalParser.parse("programa Teste; inicio " + body + " fim.");
    }
    private Expression assignmentValue(String text) {
        return ((Assignment) parseBody("x := " + text).block().statements().get(0)).value();
    }

    @Test void parsesEmptyProgram() {
        var tree = MiniPascalParser.parse("PROGRAMA Teste; INICIO FIM.");
        assertEquals("Teste", tree.name());
        assertTrue(tree.block().statements().isEmpty());
        assertEquals(new Position(1, 1), tree.position());
    }
    @Test void parsesDeclarationsAndIo() {
        var tree = MiniPascalParser.parse("""
                programa Tipos;
                variaveis a, b: inteiro; r: real; nome: texto;
                inicio leia(a); r := 1.5; nome := 'D''agua'; escreva(nome); fim.
                """);
        assertEquals(3, tree.block().declarations().size());
        assertEquals(Type.INTEGER, tree.block().declarations().get(0).type());
        assertEquals("b", tree.block().declarations().get(0).names().get(1).text());
        assertEquals(Type.REAL, tree.block().declarations().get(1).type());
        assertEquals(Type.TEXT, tree.block().declarations().get(2).type());
        assertInstanceOf(Read.class, tree.block().statements().get(0));
        var text = (Literal) ((Assignment) tree.block().statements().get(2)).value();
        assertEquals("D'agua", text.value());
        assertEquals(LiteralType.TEXT, text.type());
        assertInstanceOf(Write.class, tree.block().statements().get(3));
    }
    @Test void respectsArithmeticPrecedenceAndParentheses() {
        var sum = (Binary) assignmentValue("1 + 2 * 3");
        assertEquals("+", sum.operator());
        assertEquals("*", ((Binary) sum.right()).operator());
        var product = (Binary) assignmentValue("(1 + 2) * 3");
        assertEquals("*", product.operator());
        assertEquals("+", ((Binary) product.left()).operator());
    }
    @Test void respectsLeftAssociativityAndUnaryOperators() {
        var difference = (Binary) assignmentValue("10 - 3 - 2");
        assertEquals("-", ((Binary) difference.left()).operator());
        assertEquals("2", ((Literal) difference.right()).value());
        var division = (Binary) assignmentValue("12 / 3 / 2");
        assertEquals("/", ((Binary) division.left()).operator());
        var minus = (Unary) assignmentValue("-+2");
        assertEquals("-", minus.operator());
        assertEquals("+", ((Unary) minus.operand()).operator());
    }
    @Test void respectsLogicalPrecedenceDefinedByEbnf() {
        var conditional = (Conditional) parseBody("se nao a = b e c < d ou e1 <> f entao escreva(1)")
                .block().statements().get(0);
        var or = (Binary) conditional.condition();
        assertEquals("ou", or.operator());
        var and = (Binary) or.left();
        assertEquals("e", and.operator());
        var not = (Unary) and.left();
        assertEquals("nao", not.operator());
        assertEquals("=", ((Binary) not.operand()).operator());
    }
    @ParameterizedTest
    @ValueSource(strings = {"=", "<>", ">", "<", ">=", "<="})
    void acceptsEachRelationalOperator(String operator) {
        var conditional = (Conditional) parseBody("se a " + operator + " b entao escreva(1)")
                .block().statements().get(0);
        assertEquals(operator, ((Binary) conditional.condition()).operator());
    }
    @Test void bindsElseToNearestIf() {
        var outer = (Conditional) parseBody("se a > 0 entao se b > 0 entao escreva(1) senao escreva(2)")
                .block().statements().get(0);
        assertNull(outer.elseBranch());
        assertNotNull(((Conditional) outer.thenBranch()).elseBranch());
    }
    @Test void parsesLoopAndNestedBlock() {
        var loop = (While) parseBody("enquanto x < 10 faca inicio x := x + 1; fim;")
                .block().statements().get(0);
        assertEquals("<", ((Binary) loop.condition()).operator());
        assertInstanceOf(Assignment.class, ((Block) loop.body()).statements().get(0));
        var nested = (Block) parseBody("variaveis local: inteiro; inicio leia(local) fim")
                .block().statements().get(0);
        assertEquals("local", nested.declarations().get(0).names().get(0).text());
    }
    @Test void parsesRepositoryExampleAndPrintsAst() throws Exception {
        var tree = MiniPascalParser.parse(Files.readString(Path.of("examples/exemplo.pas")));
        assertEquals("Exemplo", tree.name());
        assertEquals(3, tree.block().declarations().size());
        assertEquals(5, tree.block().statements().size());
        String printed = AstPrinter.print(tree);
        assertTrue(printed.contains("Programa Exemplo [1:1]"));
        assertTrue(printed.contains("Enquanto"));
        assertTrue(printed.contains("Senao"));
    }
    @ParameterizedTest
    @CsvSource(delimiter = '|', value = {
            "programa P inicio fim.|;",
            "programa P; variaveis x inteiro; inicio fim.|:",
            "programa P; variaveis x: desconhecido; inicio fim.|tipo",
            "programa P; variaveis inicio fim.|identificador",
            "programa P; inicio x = 1 fim.|:=",
            "programa P; inicio x := ; fim.|expressão",
            "programa P; inicio x := 1 escreva(x) fim.|;",
            "programa P; inicio se x > 0 escreva(x) fim.|entao",
            "programa P; inicio enquanto x < 10 escreva(x) fim.|faca",
            "programa P; inicio leia(1) fim.|identificador",
            "programa P; inicio escreva(1 fim.|)",
            "programa P; inicio se a < b < c entao escreva(1) fim.|apenas um",
            "programa P; inicio se a entao escreva(1); senao escreva(2) fim.|comando",
            "programa P; inicio ; fim.|comando",
            "programa P; inicio x := 1|fim",
            "programa P; inicio fim|.",
            "programa P; inicio fim. lixo|fim do arquivo",
            "program P; begin end.|programa",
            "programa P; inicio se (a < b) entao escreva(1) fim.|)",
            "programa P; inicio se nao nao a entao escreva(1) fim.|expressão"
    })
    void reportsInvalidSyntax(String source, String expected) {
        var error = assertThrows(CompilationException.class, () -> MiniPascalParser.parse(source));
        assertEquals(SYNTACTIC, error.phase());
        assertTrue(error.getMessage().contains(expected), error.getMessage());
        assertTrue(error.position().line() >= 1);
        assertTrue(error.position().column() >= 1);
    }
    @Test void reportsExactErrorPositionAndCanParseAgain() {
        var error = assertThrows(CompilationException.class,
                () -> MiniPascalParser.parse("programa P;\ninicio\nx := ;\nfim."));
        assertEquals(new Position(3, 6), error.position());
        assertTrue(error.toString().contains("Erro sintático na linha 3, coluna 6"));
        assertNotNull(parseBody(""));
    }
    @ParameterizedTest
    @ValueSource(strings = {"x := 1 @ 2", "escreva('sem fechamento)", "{ comentario aberto"})
    void rejectsLexicalErrorsBeforeProducingAst(String body) {
        var error = assertThrows(CompilationException.class, () -> parseBody(body));
        assertEquals(LEXICAL, error.phase());
    }
    @Test void emptyInputProducesControlledError() {
        var error = assertThrows(CompilationException.class, () -> MiniPascalParser.parse(""));
        assertEquals(new Position(1, 1), error.position());
        assertTrue(error.getMessage().contains("fim do arquivo"));
    }
    @Test void preservesSpellingAndDefersSemanticValidation() {
        var tree = parseBody("Nome := 1 + 'texto'; escreva(NOME)");
        assertEquals("Nome", ((Assignment) tree.block().statements().get(0)).target().text());
        assertEquals("NOME", ((Variable) ((Write) tree.block().statements().get(1)).value()).name().text());
    }
}
