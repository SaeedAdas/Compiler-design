package Parser;

import Scanner.Lexer;
import Scanner.Token;
import java.io.BufferedReader;
import java.io.FileReader;
import java.io.IOException;
import java.util.ArrayList;

public class Main {
	public static void main(String[] args) {
		StringBuilder source = new StringBuilder();

        	try (BufferedReader reader = new BufferedReader(new FileReader("./Scanner/example.txt"))) {

                   	int c;

                   	while ((c = reader.read()) != -1) {
                           	source.append((char) c);
                    	}

            	} catch (IOException e) {
                   	System.err.println("Error reading file: " + e.getMessage());
                    	return;
            	}

	      	Lexer lexer = new Lexer(source.toString());

            	ArrayList<Token> tokens = lexer.tokenize();

			if (lexer.hasErrors()) {
				lexer.printErrors();
				return;
			}
		try {

		Parser parser = new Parser(tokens);

		Program AST = parser.parseProgram();

		SemanticAnalyzer analyzer = new SemanticAnalyzer();

		analyzer.analyze(AST);

		System.out.println("Semantic analysis successful.");

		ASTPrinter astprinter = new ASTPrinter();

		//astprinter.print(AST);
		
		//analyzer.symbolTable.dump();

			IRGenerator generator = new IRGenerator();

			generator.generate(AST);

			System.out.println("\n=== INTERMEDIATE CODE ===");

			for (Quadruple instruction : generator.instructions) {
				System.out.println(instruction);
			}

		} catch (ParserException | SemanticException e) {
			System.out.println(e.getMessage());
		}
	}
}
