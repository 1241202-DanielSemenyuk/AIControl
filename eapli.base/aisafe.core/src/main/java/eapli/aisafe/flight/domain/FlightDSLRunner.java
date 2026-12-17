package eapli.aisafe.flight.domain;

import eapli.aisafe.flight.application.FlightErrorListener;
import eapli.aisafe.flight.parser.FlightPlanParser;
import eapli.aisafe.flight.parser.ParseResult;
import org.antlr.v4.gui.TreeViewer;
import org.antlr.v4.runtime.CharStream;
import org.antlr.v4.runtime.CharStreams;
import org.antlr.v4.runtime.CommonTokenStream;
import org.antlr.v4.runtime.Parser;
import org.antlr.v4.runtime.tree.ParseTree;
import output.FlightLexer;
import output.FlightParser_JSON;
import output.FlightParser_XML;

import java.awt.AWTError;
import java.awt.GraphicsEnvironment;
import java.io.IOException;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Arrays;
import java.util.Scanner;

/**
 * Flight DSL Runner supporting JSON and XML formats.
 */
public class FlightDSLRunner {

    private static final String DEFAULT_JSON_PATH = "eapli.base/aisafe.core/DSL/Flight_Plan_v0c.flight";
    private static final String DEFAULT_XML_PATH = "eapli.base/aisafe.core/DSL/Flight_Plan_v0c.xml";

    public static void main(String[] args) {
        try {
            Path filePath = resolveInputPath(args);
            System.out.println("[INFO] File: " + filePath);

            String fileFormat = detectFileFormat(filePath);
            System.out.println("[INFO] Format: " + fileFormat.toUpperCase());

            // Create parser
            ParseResult<? extends ParseTree> result = createParseResult(filePath, fileFormat);
            if (result == null || result.hasErrors()) {
                if (result != null) {
                    for (String error : result.errors()) {
                        System.out.println("- " + error);
                    }
                }
                return;
            }

            // Lexical + Syntax validation
            System.out.println("[INFO] Performing lexical and syntax validation...");
            ParseTree tree = result.tree();
            if (tree == null) {
                System.out.println("Parsing failed. File rejected.");
                return;
            }

            System.out.println("[INFO] Lexical and Syntactic validation passed!");
            openParseTreeViewer(result.parser(), tree);

        } catch (IOException e) {
            System.out.println("[ERROR] I/O Error: " + e.getMessage());
        } catch (Exception e) {
            System.out.println("[ERROR] Unexpected error: " + e.getMessage());
        }
    }

    /**
     * Detect file format based on file extension
     */
    private static String detectFileFormat(Path filePath) throws IOException {
        String fileName = filePath.getFileName().toString().toLowerCase();

        if (fileName.endsWith(".xml")) {
            return "xml";
        } else if (fileName.endsWith(".flight")) {
            return "json";
        }

        throw new IllegalArgumentException("Unsupported file format: " + fileName);
    }

    /**
     * Create appropriate parser based on file format
     */
    private static ParseResult<? extends ParseTree> createParseResult(Path filePath, String fileFormat) throws IOException {
        CharStream input = CharStreams.fromPath(filePath);
        FlightErrorListener errorListener = new FlightErrorListener();
        FlightLexer lexer = new FlightLexer(input);
        lexer.removeErrorListeners();
        lexer.addErrorListener(errorListener);
        CommonTokenStream tokens = new CommonTokenStream(lexer);

        return switch (fileFormat.toLowerCase()) {
            case "json" -> {
                FlightParser_JSON parser = new FlightParser_JSON(tokens);
                yield new FlightPlanParser<FlightParser_JSON, FlightParser_JSON.ProgContext>(parser, errorListener).parse(parser::prog);
            }
            case "xml" -> {
                FlightParser_XML parser = new FlightParser_XML(tokens);
                yield new FlightPlanParser<FlightParser_XML, FlightParser_XML.ProgContext>(parser, errorListener).parse(parser::prog);
            }
            default -> throw new IllegalArgumentException("Unsupported format: " + fileFormat);
        };
    }

    private static void openParseTreeViewer(Parser parser, ParseTree tree) {
        if (parser == null || tree == null) {
            return;
        }

        if (GraphicsEnvironment.isHeadless()) {
            // System.out.println(" Parse tree visualization skipped: graphical environment not available.");
            return;
        }

        try {
            TreeViewer treeViewer = new TreeViewer(Arrays.asList(parser.getRuleNames()), tree);
            treeViewer.open();
        } catch (AWTError e) {
            System.out.println("Parse tree visualization skipped: " + e.getMessage());
        }
    }

    /**
     * Resolve input file path from command line args or user input
     */
    private static Path resolveInputPath(String[] args) {
        // If provided path through args use it
        if (args != null && args.length > 0 && !args[0].isBlank()) {
            return Paths.get(args[0]);
        }

        Scanner scanner = new Scanner(System.in);
        System.out.print("Input the path to the flight plan you want to use (ENTER to use default plan): ");
        String input = scanner.nextLine().trim();

        if (input.isBlank()) {
            System.out.println("Using default path: " + DEFAULT_JSON_PATH);
            return Paths.get(DEFAULT_JSON_PATH);
        }
        return Paths.get(input);

    }
}
