package br.edu.ifs.minipascal.parser;

import br.edu.ifs.minipascal.ast.Ast.Position;

/** Diagnóstico controlado; não representa uma falha interna do compilador. */
public final class CompilationException extends RuntimeException {
    public enum Phase { LEXICAL, SYNTACTIC }
    private final Phase phase;
    private final Position position;

    public CompilationException(Phase phase, Position position, String message) {
        super(message);
        this.phase = phase;
        this.position = position;
    }

    public Phase phase() { return phase; }
    public Position position() { return position; }

    @Override
    public String toString() {
        return "Erro " + (phase == Phase.LEXICAL ? "léxico" : "sintático")
                + " na linha " + position.line() + ", coluna " + position.column() + ": " + getMessage();
    }
}
