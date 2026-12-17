package eapli.aisafe.flight.imports.importers;

import eapli.aisafe.flight.application.FlightErrorListener;
import eapli.aisafe.flight.imports.dto.FlightPlanDTO;
import eapli.aisafe.flight.imports.visitor.JsonFlightPlanImportVisitor;
import eapli.aisafe.flight.parser.FlightPlanParser;
import eapli.aisafe.flight.parser.ParseResult;
import org.antlr.v4.runtime.CharStream;
import org.antlr.v4.runtime.CharStreams;
import org.antlr.v4.runtime.CommonTokenStream;
import org.antlr.v4.runtime.tree.ParseTree;
import output.FlightLexer;
import output.FlightParser_JSON;

public class JsonFlightPlanImporter implements FlightPlanImporter {

    @Override
    public FlightPlanDTO importPlan(String fileContent) {
        CharStream input = CharStreams.fromString(fileContent);
        FlightErrorListener errorListener = new FlightErrorListener();
        FlightLexer lexer = new FlightLexer(input);
        lexer.removeErrorListeners();
        lexer.addErrorListener(errorListener);

        CommonTokenStream tokens = new CommonTokenStream(lexer);
        FlightParser_JSON parser = new FlightParser_JSON(tokens);

        ParseResult<FlightParser_JSON.ProgContext> result = new FlightPlanParser<FlightParser_JSON, FlightParser_JSON.ProgContext>(parser, errorListener).parse(parser::prog);

        if (result.hasErrors()) {
            throw new IllegalArgumentException("Lexical/Syntactic errors: " + String.join(", ", result.errors()));
        }

        ParseTree tree = result.tree();
        if (tree == null) {
            throw new IllegalArgumentException("Parsing failed. Could not generate parse tree.");
        }

        JsonFlightPlanImportVisitor visitor = new JsonFlightPlanImportVisitor();
        return (FlightPlanDTO) visitor.visit(tree);
    }
}
