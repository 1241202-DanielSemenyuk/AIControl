package eapli.aisafe.flight.parser;

import org.antlr.v4.runtime.Parser;
import org.antlr.v4.runtime.tree.ParseTree;

import java.util.List;

public record ParseResult<R extends ParseTree>(R tree, Parser parser, List<String> errors) {
    public ParseResult {
        errors = List.copyOf(errors);
    }

    public boolean hasErrors() {
        return !errors.isEmpty();
    }
}
