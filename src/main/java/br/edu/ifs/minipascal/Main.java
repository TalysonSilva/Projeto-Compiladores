package br.edu.ifs.minipascal;

import br.edu.ifs.minipascal.lexer.LexerError;
import br.edu.ifs.minipascal.lexer.LexerErrorListener;
import br.edu.ifs.minipascal.lexer.MiniPascalLexer;
import org.antlr.v4.runtime.CharStreams;
import org.antlr.v4.runtime.CommonTokenStream;
import org.antlr.v4.runtime.Token;

import java.io.IOException;
import java.nio.file.Path;

/**
 * Fase 2: lê um arquivo Mini-Pascal e imprime os tokens.
 */
public final class Main {

    private Main() {
    }

    public static void main(String[] args) throws IOException {
        if (args.length != 1) {
            System.err.println("Uso: mvn exec:java -Dexec.args=\"caminho/arquivo.pas\"");
            System.exit(1);
        }

        var source = CharStreams.fromPath(Path.of(args[0]));
        var lexer = new MiniPascalLexer(source);
        var errorListener = new LexerErrorListener();

        lexer.removeErrorListeners();
        lexer.addErrorListener(errorListener);

        var tokenStream = new CommonTokenStream(lexer);
        tokenStream.fill();

        System.out.printf("%-20s %-20s %s%n", "TOKEN", "LEXEMA", "POSIÇÃO");
        for (Token token : tokenStream.getTokens()) {
            if (token.getType() == Token.EOF) {
                continue;
            }

            String tokenName = lexer.getVocabulary().getSymbolicName(token.getType());
            System.out.printf(
                    "%-20s %-20s linha %d, coluna %d%n",
                    tokenName,
                    token.getText(),
                    token.getLine(),
                    token.getCharPositionInLine() + 1
            );
        }

        if (errorListener.hasErrors()) {
            System.err.println("\\nForam encontrados erros léxicos:");
            for (LexerError error : errorListener.getErrors()) {
                System.err.printf(
                        "Linha %d, coluna %d: %s%n",
                        error.line(),
                        error.column(),
                        error.message()
                );
            }
            System.exit(2);
        }
    }
}
