package eapli.aisafe.flight.parser;

import eapli.aisafe.flight.application.FlightErrorListener;
import org.antlr.v4.runtime.Parser;
import org.antlr.v4.runtime.tree.ParseTree;

import java.util.function.Supplier;

public final class FlightPlanParser<T extends Parser, R extends ParseTree> {
    private final T parser;
    private final FlightErrorListener errorListener;

    public FlightPlanParser(final T parser, final FlightErrorListener errorListener) {
        this.parser = parser;
        this.errorListener = errorListener;
    }

    public ParseResult<R> parse(final Supplier<R> rootRule) {
        parser.removeErrorListeners();
        parser.addErrorListener(errorListener);

        final R tree = rootRule.get();
        return new ParseResult<>(tree, parser, errorListener.getErrors());
    }
}
