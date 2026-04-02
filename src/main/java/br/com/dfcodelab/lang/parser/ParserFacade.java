package br.com.dfcodelab.lang.parser;

import br.com.dfcodelab.lang.ast.Program;
import org.antlr.v4.runtime.*;

public class ParserFacade {

    public enum Syntax { VISUALG, PORTUGOL }

    public static Program parse(String source, Syntax syntax) {
        return switch (syntax) {
            case VISUALG -> parseVisuAlg(source);
            case PORTUGOL -> parsePortugol(source);
        };
    }

    public static Program parse(String source, String filename) {
        Syntax syntax = detectSyntax(source, filename);
        return parse(source, syntax);
    }

    public static Syntax detectSyntax(String source, String filename) {
        if (filename != null) {
            if (filename.endsWith(".alg")) return Syntax.VISUALG;
            if (filename.endsWith(".ptg")) return Syntax.PORTUGOL;
        }
        String lower = source.trim().toLowerCase();
        if (lower.startsWith("algoritmo")) return Syntax.VISUALG;
        if (lower.startsWith("programa")) return Syntax.PORTUGOL;
        return Syntax.VISUALG;
    }

    private static Program parseVisuAlg(String source) {
        if (!source.endsWith("\n")) source += "\n";
        CharStream input = CharStreams.fromString(source);
        VisuAlgLexer lexer = new VisuAlgLexer(input);
        lexer.removeErrorListeners();
        lexer.addErrorListener(ThrowingErrorListener.INSTANCE);

        CommonTokenStream tokens = new CommonTokenStream(lexer);
        VisuAlgParser parser = new VisuAlgParser(tokens);
        parser.removeErrorListeners();
        parser.addErrorListener(ThrowingErrorListener.INSTANCE);

        VisuAlgParser.ProgramaContext tree = parser.programa();
        VisuAlgTranslator translator = new VisuAlgTranslator();
        return translator.visitPrograma(tree);
    }

    private static Program parsePortugol(String source) {
        CharStream input = CharStreams.fromString(source);
        PortugolLexer lexer = new PortugolLexer(input);
        lexer.removeErrorListeners();
        lexer.addErrorListener(ThrowingErrorListener.INSTANCE);

        CommonTokenStream tokens = new CommonTokenStream(lexer);
        PortugolParser parser = new PortugolParser(tokens);
        parser.removeErrorListeners();
        parser.addErrorListener(ThrowingErrorListener.INSTANCE);

        PortugolParser.ProgramaContext tree = parser.programa();
        PortugolTranslator translator = new PortugolTranslator();
        return translator.visitPrograma(tree);
    }

    private static class ThrowingErrorListener extends BaseErrorListener {
        static final ThrowingErrorListener INSTANCE = new ThrowingErrorListener();

        @Override
        public void syntaxError(Recognizer<?, ?> recognizer, Object offendingSymbol,
                                int line, int charPositionInLine, String msg,
                                RecognitionException e) {
            throw new ParseException("Erro na linha " + line + ":" + charPositionInLine + " - " + msg, line);
        }
    }

    public static class ParseException extends RuntimeException {
        private final int line;

        public ParseException(String message, int line) {
            super(message);
            this.line = line;
        }

        public int getLine() {
            return line;
        }
    }
}
