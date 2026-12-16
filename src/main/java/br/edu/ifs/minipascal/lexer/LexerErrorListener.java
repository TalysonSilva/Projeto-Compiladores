package br.edu.ifs.minipascal.lexer;

import org.antlr.v4.runtime.BaseErrorListener;
import org.antlr.v4.runtime.RecognitionException;
import org.antlr.v4.runtime.Recognizer;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Captura erros léxicos do ANTLR para que a aplicação possa exibi-los
 * de maneira controlada, incluindo linha e coluna.
 */
public final class LexerErrorListener extends BaseErrorListener {

    private final List<LexerError> errors = new ArrayList<>();

    @Override
    public void syntaxError(
            Recognizer<?, ?> recognizer,
            Object offendingSymbol,
            int line,
            int charPositionInLine,
            String msg,
            RecognitionException exception) {

        errors.add(new LexerError(line, charPositionInLine + 1, msg));
    }

    public List<LexerError> getErrors() {
        return Collections.unmodifiableList(errors);
    }

    public boolean hasErrors() {
        return !errors.isEmpty();
    }
}
