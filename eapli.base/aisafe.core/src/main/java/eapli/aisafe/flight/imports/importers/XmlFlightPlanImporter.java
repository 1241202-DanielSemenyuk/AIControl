package eapli.aisafe.flight.imports.importers;

import eapli.aisafe.flight.application.FlightErrorListener;
import eapli.aisafe.flight.imports.dto.FlightPlanDTO;
import eapli.aisafe.flight.imports.visitor.XMLFlightPlanImportVisitor;
import eapli.aisafe.flight.parser.FlightPlanParser;
import eapli.aisafe.flight.parser.ParseResult;
import org.antlr.v4.runtime.CharStream;
import org.antlr.v4.runtime.CharStreams;
import org.antlr.v4.runtime.CommonTokenStream;
import org.antlr.v4.runtime.tree.ParseTree;
import output.FlightLexer;
import output.FlightParser_XML;

public class XmlFlightPlanImporter implements FlightPlanImporter {

    @Override
    public FlightPlanDTO importPlan(String fileContent) {
        CharStream input = CharStreams.fromString(fileContent);
        FlightErrorListener errorListener = new FlightErrorListener();
        FlightLexer lexer = new FlightLexer(input);
        lexer.removeErrorListeners();
        lexer.addErrorListener(errorListener);

        CommonTokenStream tokens = new CommonTokenStream(lexer);
        FlightParser_XML parser = new FlightParser_XML(tokens);

        ParseResult<FlightParser_XML.ProgContext> result = new FlightPlanParser<FlightParser_XML, FlightParser_XML.ProgContext>(parser, errorListener).parse(parser::prog);

        if (result.hasErrors()) {
            throw new IllegalArgumentException("Lexical/Syntactic errors in XML: " + String.join(", ", result.errors()));
        }

        ParseTree tree = result.tree();
        if (tree == null) {
            throw new IllegalArgumentException("XML Parsing failed. Could not generate parse tree.");
        }

        XMLFlightPlanImportVisitor visitor = new XMLFlightPlanImportVisitor();
        return (FlightPlanDTO) visitor.visit(tree);
    }
}
