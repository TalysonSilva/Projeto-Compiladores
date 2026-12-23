package br.edu.ifs.minipascal.parser;

import br.edu.ifs.minipascal.ast.Ast.*;
import br.edu.ifs.minipascal.lexer.LexerErrorListener;
import br.edu.ifs.minipascal.lexer.MiniPascalLexer;
import org.antlr.v4.runtime.CharStreams;
import org.antlr.v4.runtime.CommonTokenStream;
import org.antlr.v4.runtime.Token;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

import static br.edu.ifs.minipascal.lexer.MiniPascalLexer.*;
import static br.edu.ifs.minipascal.parser.CompilationException.Phase.*;

/** Parser descendente recursivo correspondente a docs/gramatica-ebnf.md.
 * Cada chamada a parse cria um estado independente. Para no primeiro erro.
 */
public final class MiniPascalParser {
    private final List<Token> tokens;
    private int cursor;

    private MiniPascalParser(List<Token> tokens) { this.tokens = tokens; }

    public static Program parse(String source) {
        var lexer = new MiniPascalLexer(CharStreams.fromString(source));
        var errors = new LexerErrorListener();
        lexer.removeErrorListeners();
        lexer.addErrorListener(errors);
        var stream = new CommonTokenStream(lexer);
        stream.fill();
        if (errors.hasErrors()) {
            var first = errors.getErrors().get(0);
            throw new CompilationException(LEXICAL, new Position(first.line(), first.column()),
                    "Caractere ou literal inválido. Detalhe do scanner: " + first.message());
        }
        return new MiniPascalParser(stream.getTokens()).program();
    }

    private Program program() {
        Token start = expect(PROGRAM, "'programa'");
        Name name = name();
        expect(SEMICOLON, "';' após o nome do programa");
        Block block = block();
        expect(DOT, "'.' após o fim do programa");
        expect(Token.EOF, "fim do arquivo");
        return new Program(name.text(), block, position(start));
    }

    private Block block() {
        Position start = position(current());
        var declarations = new ArrayList<Declaration>();
        if (match(VAR)) {
            do {
                Position declarationStart = position(current());
                var names = new ArrayList<Name>();
                names.add(name());
                while (match(COMMA)) names.add(name());
                expect(COLON, "':' entre os nomes e o tipo");
                Type type = switch (current().getType()) {
                    case INTEGER -> Type.INTEGER;
                    case REAL -> Type.REAL;
                    case STRING -> Type.TEXT;
                    default -> throw error("tipo 'inteiro', 'real' ou 'texto'");
                };
                advance();
                expect(SEMICOLON, "';' após a declaração");
                declarations.add(new Declaration(names, type, declarationStart));
            } while (at(IDENTIFIER));
        }
        expect(BEGIN, "'inicio'");
        var statements = new ArrayList<Statement>();
        if (!at(END)) {
            statements.add(statement());
            while (!at(END)) {
                expect(SEMICOLON, "';' entre comandos ou 'fim' para encerrar o bloco");
                if (at(END)) break;
                statements.add(statement());
            }
        }
        expect(END, "'fim'");
        return new Block(declarations, statements, start);
    }

    private Statement statement() {
        Token start = current();
        Position pos = position(start);
        return switch (start.getType()) {
            case IDENTIFIER -> {
                Name target = name();
                expect(ASSIGN, "':=' na atribuição");
                yield new Assignment(target, expression(), pos);
            }
            case READ -> {
                advance();
                expect(LEFT_PAREN, "'(' após leia");
                Name target = name();
                expect(RIGHT_PAREN, "')' após o identificador");
                yield new Read(target, pos);
            }
            case WRITE -> {
                advance();
                expect(LEFT_PAREN, "'(' após escreva");
                Expression value = expression();
                expect(RIGHT_PAREN, "')' após a expressão");
                yield new Write(value, pos);
            }
            case IF -> {
                advance();
                Expression condition = logicalOr();
                expect(THEN, "'entao' após a condição");
                Statement thenBranch = statement();
                Statement elseBranch = match(ELSE) ? statement() : null;
                yield new Conditional(condition, thenBranch, elseBranch, pos);
            }
            case WHILE -> {
                advance();
                Expression condition = logicalOr();
                expect(DO, "'faca' após a condição");
                yield new While(condition, statement(), pos);
            }
            case BEGIN, VAR -> block();
            default -> throw error("comando (atribuição, leia, escreva, se, enquanto ou bloco)");
        };
    }

    private Expression logicalOr() {
        Expression left = logicalAnd();
        while (at(OR)) { Token op = advance(); left = binary(op, left, logicalAnd()); }
        return left;
    }
    private Expression logicalAnd() {
        Expression left = logicalNot();
        while (at(AND)) { Token op = advance(); left = binary(op, left, logicalNot()); }
        return left;
    }
    private Expression logicalNot() {
        if (at(NOT)) {
            Token op = advance();
            return new Unary("nao", relational(), position(op));
        }
        return relational();
    }
    private Expression relational() {
        Expression left = expression();
        if (isRelational()) {
            Token op = advance();
            left = binary(op, left, expression());
            if (isRelational()) throw error("apenas um operador relacional por comparação");
        }
        return left;
    }
    private boolean isRelational() {
        return switch (current().getType()) {
            case EQUAL, NOT_EQUAL, GREATER, LESS, GREATER_EQ, LESS_EQ -> true;
            default -> false;
        };
    }
    private Expression expression() {
        Expression left = product();
        while (at(PLUS) || at(MINUS)) { Token op = advance(); left = binary(op, left, product()); }
        return left;
    }
    private Expression product() {
        Expression left = factor();
        while (at(STAR) || at(SLASH)) { Token op = advance(); left = binary(op, left, factor()); }
        return left;
    }
    private Expression factor() {
        Token token = current();
        Position pos = position(token);
        switch (token.getType()) {
            case INTEGER_LITERAL, REAL_LITERAL, STRING_LITERAL:
                advance();
                LiteralType type = switch (token.getType()) {
                    case INTEGER_LITERAL -> LiteralType.INTEGER;
                    case REAL_LITERAL -> LiteralType.REAL;
                    default -> LiteralType.TEXT;
                };
                String value = token.getText();
                if (type == LiteralType.TEXT) value = value.substring(1, value.length() - 1).replace("''", "'");
                return new Literal(value, type, pos);
            case IDENTIFIER:
                return new Variable(name(), pos);
            case LEFT_PAREN:
                advance();
                Expression valueInParens = expression();
                expect(RIGHT_PAREN, "')' após a expressão aritmética");
                return valueInParens;
            case PLUS, MINUS:
                advance();
                return new Unary(token.getText(), factor(), pos);
            default:
                throw error("expressão (número, texto, identificador ou parênteses)");
        }
    }
    private Binary binary(Token op, Expression left, Expression right) {
        return new Binary(op.getText().toLowerCase(Locale.ROOT), left, right, position(op));
    }
    private Name name() {
        Token token = expect(IDENTIFIER, "identificador");
        return new Name(token.getText(), position(token));
    }
    private Token current() { return tokens.get(cursor); }
    private boolean at(int type) { return current().getType() == type; }
    private Token advance() {
        Token token = current();
        if (token.getType() != Token.EOF) cursor++;
        return token;
    }
    private boolean match(int type) {
        if (!at(type)) return false;
        advance();
        return true;
    }
    private Token expect(int type, String expected) {
        if (!at(type)) throw error(expected);
        return advance();
    }
    private CompilationException error(String expected) {
        String found = at(Token.EOF) ? "fim do arquivo" : "'" + current().getText() + "'";
        return new CompilationException(SYNTACTIC, position(current()),
                "Esperado " + expected + "; encontrado " + found + ".");
    }
    private static Position position(Token token) {
        return new Position(token.getLine(), token.getCharPositionInLine() + 1);
    }
}
