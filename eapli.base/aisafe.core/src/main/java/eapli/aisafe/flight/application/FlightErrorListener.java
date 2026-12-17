package eapli.aisafe.flight.application;

import org.antlr.v4.runtime.BaseErrorListener;
import org.antlr.v4.runtime.Lexer;
import org.antlr.v4.runtime.RecognitionException;
import org.antlr.v4.runtime.Recognizer;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Custom error listener to capture lexical and syntactic errors during DSL validation.
 */
public class FlightErrorListener extends BaseErrorListener {

    private final List<String> errors = new ArrayList<>();

    @Override
    public void syntaxError(final Recognizer<?, ?> recognizer,
                            final Object offendingSymbol,
                            final int line,
                            final int charPositionInLine,
                            final String msg,
                            final RecognitionException e) {

        // Dynamically determine the specific error type (Lexical vs Syntactic)
        final String errorType = (recognizer instanceof Lexer) ? "Lexical Error" : "Syntax Error";

        // Format the message to include the error type and the exact line/column.
        final String errorMsg = String.format("[%s] at line %d:%d - %s", errorType, line, charPositionInLine, msg);

        this.errors.add(errorMsg);
    }

    /**
     * Checks whether the file was rejected due to structural errors.
     *
     * @return true if there are errors, false if the syntax is valid.
     */
    public boolean hasErrors() {
        return !this.errors.isEmpty();
    }

    /**
     * Returns the list of errors found during parsing.
     *
     * @return an unmodifiable view of the error list.
     */
    public List<String> getErrors() {
        return Collections.unmodifiableList(this.errors);
    }
}
