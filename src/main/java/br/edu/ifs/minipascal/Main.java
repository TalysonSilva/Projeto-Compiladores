package br.edu.ifs.minipascal;

import br.edu.ifs.minipascal.ast.AstPrinter;
import br.edu.ifs.minipascal.parser.MiniPascalParser;
import br.edu.ifs.minipascal.parser.CompilationException;
import br.edu.ifs.minipascal.lexer.LexerError;
import br.edu.ifs.minipascal.lexer.LexerErrorListener;
import br.edu.ifs.minipascal.lexer.MiniPascalLexer;
import org.antlr.v4.runtime.CharStreams;
import org.antlr.v4.runtime.CommonTokenStream;
import org.antlr.v4.runtime.Token;

import java.io.IOException;
import java.nio.file.Path;

/**
 * Fases 2 e 3: imprime tokens ou valida o programa e exibe a AST.
 */
public final class Main {

    private Main() {
    }

    public static void main(String[] args) {
        boolean tokensOnly = args.length == 2 && args[0].equals("--tokens");
        boolean astMode = args.length == 1 || (args.length == 2 && args[0].equals("--ast"));
        if (!tokensOnly && !astMode) {
            System.err.println("Uso: mini-pascal [--ast|--tokens] caminho/arquivo.pas");
            System.exit(1);
            return;
        }
        try {
            Path path = Path.of(args[args.length - 1]);
            if (tokensOnly) {
                scan(path);
            } else {
                var program = MiniPascalParser.parse(java.nio.file.Files.readString(path));
                System.out.println("Análise sintática concluída com sucesso.");
                System.out.print(AstPrinter.print(program));
            }
        } catch (CompilationException error) {
            System.err.println(error);
            System.exit(error.phase() == CompilationException.Phase.LEXICAL ? 2 : 3);
        } catch (IOException | java.nio.file.InvalidPathException error) {
            System.err.println("Não foi possível ler o arquivo: " + error.getMessage());
            System.exit(1);
        }
    }

    private static void scan(Path path) throws IOException {
        var source = CharStreams.fromPath(path);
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
            System.err.println("\nForam encontrados erros léxicos:");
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
