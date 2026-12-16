package br.edu.ifs.minipascal.lexer;

/**
 * Representa um erro léxico com sua posição no arquivo-fonte.
 */
public record LexerError(int line, int column, String message) {
}
