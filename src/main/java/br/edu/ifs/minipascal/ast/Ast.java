package br.edu.ifs.minipascal.ast;

import java.util.List;

/** Nós imutáveis da árvore sintática, com posições baseadas em 1. */
public final class Ast {
    private Ast() { }

    public record Position(int line, int column) { }
    public interface Node { Position position(); }
    public interface Statement extends Node { }
    public interface Expression extends Node { }
    public enum Type { INTEGER, REAL, TEXT }
    public enum LiteralType { INTEGER, REAL, TEXT }

    public record Program(String name, Block block, Position position) implements Node { }
    public record Block(List<Declaration> declarations, List<Statement> statements,
                        Position position) implements Statement {
        public Block {
            declarations = List.copyOf(declarations);
            statements = List.copyOf(statements);
        }
    }
    public record Name(String text, Position position) implements Node { }
    public record Declaration(List<Name> names, Type type, Position position) implements Node {
        public Declaration { names = List.copyOf(names); }
    }
    public record Assignment(Name target, Expression value, Position position) implements Statement { }
    public record Read(Name target, Position position) implements Statement { }
    public record Write(Expression value, Position position) implements Statement { }
    /** elseBranch é null quando não há senao. */
    public record Conditional(Expression condition, Statement thenBranch, Statement elseBranch,
                              Position position) implements Statement { }
    public record While(Expression condition, Statement body, Position position) implements Statement { }
    public record Binary(String operator, Expression left, Expression right,
                         Position position) implements Expression { }
    public record Unary(String operator, Expression operand, Position position) implements Expression { }
    /** Números mantêm o lexema para evitar perda de precisão antes da análise semântica. */
    public record Literal(String value, LiteralType type, Position position) implements Expression { }
    public record Variable(Name name, Position position) implements Expression { }
}
