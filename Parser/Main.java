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

		//Parser parser = new Parser(tokens);

		//Program AST = parser.parseProgram();

		//SemanticAnalyzer analyzer = new SemanticAnalyzer();

		//analyzer.analyze(AST);

		//System.out.println("Semantic analysis successful.");

		//ASTPrinter astprinter = new ASTPrinter();

		//astprinter.print(AST);
		
		//analyzer.symbolTable.dump();

			Quadruple quadruple1 = new Quadruple(IROp.ASSIGN);
			quadruple1.arg1 = new Operand(OperandKind.CONSTANT, "5", Type.INT);
			quadruple1.result = new Operand(OperandKind.VARIABLE, "x", Type.INT);

			Quadruple quadruple2 = new Quadruple(IROp.ADD);
			quadruple2.arg1 = new Operand(OperandKind.VARIABLE, "x", Type.INT);
			quadruple2.arg2 = new Operand(OperandKind.CONSTANT, "3", Type.INT);
			quadruple2.result = new Operand(OperandKind.TEMPORARY, "t1", Type.INT);

			Quadruple quadruple3 = new Quadruple(IROp.GREATER_THAN);
			quadruple3.arg1 = new Operand(OperandKind.TEMPORARY, "t1", Type.INT);
			quadruple3.arg2 = new Operand(OperandKind.CONSTANT, "5", Type.INT);
			quadruple3.result = new Operand(OperandKind.TEMPORARY, "t2", Type.BOOLEAN);

			Quadruple if_false = new Quadruple(IROp.IF_FALSE);
			if_false.arg1 = new Operand(OperandKind.TEMPORARY, "t2", Type.BOOLEAN);
			if_false.result = new Operand(OperandKind.LABEL, "L1", Type.BOOLEAN);

			Quadruple print =  new Quadruple(IROp.PRINT);
			print.arg1 = new Operand(OperandKind.TEMPORARY, "t1", Type.INT);

			Quadruple l1 = new Quadruple(IROp.LABEL);
			l1.result = new Operand(OperandKind.LABEL, "L1", null);

			System.out.println(quadruple1);
			System.out.println(quadruple2);
			System.out.println(quadruple3);
			System.out.println(if_false);

			System.out.println(print);
			System.out.println(l1);

		} catch (ParserException | SemanticException e) {
			System.out.println(e.getMessage());
		}
	}
}
