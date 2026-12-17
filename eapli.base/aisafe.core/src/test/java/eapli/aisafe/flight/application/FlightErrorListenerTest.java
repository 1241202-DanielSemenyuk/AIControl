package eapli.aisafe.flight.application;

import org.antlr.v4.runtime.Lexer;
import org.antlr.v4.runtime.Parser;
import org.antlr.v4.runtime.Recognizer;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.mock;

public class FlightErrorListenerTest {

    @Test
    public void ensureRecordsLexicalErrorWhenRecognizerIsLexer() {
        // Arrange
        FlightErrorListener listener = new FlightErrorListener();
        Lexer lexerMock = mock(Lexer.class);
        String msg = "token recognition error at: '@'";

        // Act
        listener.syntaxError(lexerMock, null, 1, 5, msg, null);

        // Assert
        assertTrue(listener.hasErrors());
        List<String> errors = listener.getErrors();
        assertEquals(1, errors.size());
        assertEquals("[Lexical Error] at line 1:5 - token recognition error at: '@'", errors.get(0));
    }

    @Test
    public void ensureRecordsSyntaxErrorWhenRecognizerIsNotLexer() {
        // Arrange
        FlightErrorListener listener = new FlightErrorListener();
        Parser parserMock = mock(Parser.class);
        String msg = "mismatched input 'regular' expecting QUOTE";

        // Act
        listener.syntaxError(parserMock, null, 10, 12, msg, null);

        // Assert
        assertTrue(listener.hasErrors());
        List<String> errors = listener.getErrors();
        assertEquals(1, errors.size());
        assertEquals("[Syntax Error] at line 10:12 - mismatched input 'regular' expecting QUOTE", errors.get(0));
    }

    @Test
    public void ensureRecordsSyntaxErrorWhenRecognizerIsGeneric() {
        // Arrange
        FlightErrorListener listener = new FlightErrorListener();
        Recognizer<?, ?> genericMock = mock(Recognizer.class);
        String msg = "generic error";

        // Act
        listener.syntaxError(genericMock, null, 3, 4, msg, null);

        // Assert
        assertTrue(listener.hasErrors());
        List<String> errors = listener.getErrors();
        assertEquals("[Syntax Error] at line 3:4 - generic error", errors.get(0));
    }

    @Test
    public void ensureInitiallyHasNoErrors() {
        // Arrange & Act
        FlightErrorListener listener = new FlightErrorListener();

        // Assert
        assertFalse(listener.hasErrors());
        assertTrue(listener.getErrors().isEmpty());
    }

    @Test
    public void ensureErrorsListIsUnmodifiable() {
        // Arrange
        FlightErrorListener listener = new FlightErrorListener();
        listener.syntaxError(null, null, 1, 1, "error", null);

        // Act & Assert
        List<String> errors = listener.getErrors();
        assertThrows(UnsupportedOperationException.class, () -> errors.add("new error"));
    }
}
