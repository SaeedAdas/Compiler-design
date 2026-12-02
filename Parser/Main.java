package Parser;

import Scanner.Lexer;
import Scanner.Token;
import Scanner.TokenType;
import java.io.BufferedReader;
import java.io.FileReader;
import java.io.IOException;
import java.util.ArrayList;
import java.util.HashMap;


enum Type {
	INT,
	DOUBLE,
	BOOLEAN
}

class Program extends ASTNode {
	ArrayList<Statement> statements;

	Program() {
		statements = new ArrayList<>();
	}
}

abstract class ASTNode {

}

abstract class Expression extends ASTNode {
	Type type;
}

class LiteralExpression extends Expression {
	String value;	
	TokenType literalType;

	LiteralExpression(String value, TokenType literalType) {
		this.value = value;
		this.literalType = literalType;
	}

	@Override
	public String toString() {
		return "(value=" + value + ", literalType=" + literalType +")";
	}
}

class BinaryExpression extends Expression {
	Expression left;
	Expression right;
	TokenType operator;

	BinaryExpression(Expression left, Expression right, TokenType operator) {
		this.left = left;
		this.right = right;
		this.operator = operator;
	}
	@Override
	public String toString() {
		return left.toString() + " " + operator.toString() + " " + right.toString();
	}
}

class IdentifierExpression extends Expression {
	String name;
	Symbol symbol;

	IdentifierExpression(String name) {
		this.name = name;
	}
}

class UnaryExpression extends Expression {
	Expression operand;
	TokenType operator; // ! or - (negative numbers)

	UnaryExpression(Expression operand, TokenType operator) {
		this.operand = operand;
		this.operator = operator;
	}

}

class AssignmentExpression extends Expression {
	IdentifierExpression target;
	Expression value;

	AssignmentExpression(Expression value, IdentifierExpression target) {
		this.value = value;
		this.target = target;
	}
}

abstract class Statement extends ASTNode {
	
}

class IfStatement extends Statement {
	Expression condition;
	Statement body;
	Statement elseBody;

	IfStatement(Expression condition, Statement body, Statement elseBody) {
		this.condition = condition;
		this.body = body;
		this.elseBody = elseBody;
	}
}

class WhileStatement extends Statement {
	Expression condition;
	Statement body;

	WhileStatement(Expression condition, Statement body) {
		this.condition = condition;
		this.body = body;
	}
}

class BlockStatement extends Statement {
	ArrayList<Statement> statements;

	BlockStatement() {
		this.statements = new ArrayList<>();
	}

}

class ForStatement extends Statement {
	Statement initializer;
	Expression condition;
	Statement update;
	Statement body;

    ForStatement(Statement initializer, Expression condition, Statement update, Statement body) {
		this.initializer = initializer;
		this.condition = condition;
		this.update = update;
		this.body = body;
    }

}

class PrintStatement extends Statement {
	Expression expression;

	PrintStatement(Expression expression) {
		this.expression = expression;
	}
}

class ExpressionStatement extends Statement {
	Expression expression;

	ExpressionStatement(Expression expression) {
		this.expression = expression;
	}
}

class Declaration extends Statement {
	Type type;	
	String name;
	Symbol symbol;
	Expression initializer;

	Declaration(Type type, String name, Expression initializer) {
		this.type = type;
		this.name = name;
		this.initializer = initializer;
	}

	@Override
	public String toString() {
		return "{type: " + type + ", name: " + name + ", initializer: " + initializer + "}";
	}
}

class Parser {
	ArrayList<Token> tokens;
	int current;
	
	HashMap<TokenType, Type> types;

	Parser(ArrayList<Token> tokens) {
		this.tokens = tokens;	
		this.current = 0;

		types = new HashMap<>();

		types.put(TokenType.INT, Type.INT);
		types.put(TokenType.BOOLEAN, Type.BOOLEAN);
		types.put(TokenType.DOUBLE, Type.DOUBLE);
	}

	Token peek() {
		return tokens.get(current);
	} 

	Token advance() {
		Token token = peek();
		if(!isAtEnd()) current++;
		return token;
	}

	boolean check(TokenType type) {
		return peek().getType() == type;
	}

	// match for optional types like assignment operator
	boolean match(TokenType type) {
		if(check(type)) {
			advance();	
			return true;
		}
		return false;
	}

	// expect for mandatory types
	Token expect(TokenType type) {
		Token peek = peek();
		if (!check(type)) {
			throw new ParserException(peek, "Found " + peek.getType() + ", Expected: " + type);
		}
		advance();
		return peek;
	}

	boolean isAtEnd() {
		return peek().getType() == TokenType.EOF;
	}

	Type parseType() {
		TokenType tokenType = peek().getType();					

		if (types.containsKey(tokenType)) {
			advance();
			return types.get(tokenType);
		}

		throw new ParserException(peek(), "Expected (int, boolean, double), Found: " + tokenType);
	}

	Expression parsePrimary() {
		Token current = peek();
		TokenType tokenType = current.getType();
		if (tokenType == TokenType.NUMBER || tokenType == TokenType.TRUE || tokenType == TokenType.FALSE) {
			String lexeme = current.getLexeme();
			LiteralExpression expression = new LiteralExpression(lexeme, tokenType);
			advance();
			return expression;
		}
		
		if (tokenType == TokenType.IDENTIFIER) {
			String lexeme = current.getLexeme();
			IdentifierExpression expression = new IdentifierExpression(lexeme);
			advance();
			return expression;
		}	

		if (tokenType == TokenType.LPAREN) {
			advance();
			Expression expression = parseExpression();
			expect(TokenType.RPAREN);
			return expression;	
		}

		throw new ParserException(current, "Found " + current.getType() + ", Expected primary expression");
	}

	Expression parseUnary() {
		TokenType type = peek().getType();
		if (type == TokenType.NOT || type == TokenType.SUBTRACT) {
			advance();

			Expression operand = parseUnary();

			return new UnaryExpression(operand, type);
		}

		return parsePrimary();
	}

	Expression parseFactor() {
		Expression left = parseUnary();

		while (check(TokenType.MULTIPLY) || check(TokenType.DIVIDE)) {
			Token operator = advance();	

			Expression right = parseUnary();

			left = new BinaryExpression(left, right, operator.getType());
		}

		return left;
	}

	Expression parseTerm() {
		Expression left = parseFactor();

		while (check(TokenType.ADD) || check(TokenType.SUBTRACT)) {
			Token operator = advance();	

			Expression right = parseFactor();

			left = new BinaryExpression(left, right, operator.getType());
		}

		return left;
	}

	Expression parseComparison() {
		Expression left = parseTerm();

		while (check(TokenType.LESS_THAN) || check(TokenType.GREATER_THAN) || check(TokenType.GREATER_EQUAL) || check(TokenType.LESS_EQUAL)) {
			Token operator = advance();	

			Expression right = parseTerm();

			left = new BinaryExpression(left, right, operator.getType());
		}

		return left;
	}

	Expression parseEquality() {
		Expression left = parseComparison();

		while (check(TokenType.EQUAL) || check(TokenType.NOT_EQUAL)) {
			Token operator = advance();	

			Expression right = parseComparison();

			left = new BinaryExpression(left, right, operator.getType());
		}

		return left;
	}

	Expression parseAnd() {
		Expression left = parseEquality();

		while (check(TokenType.AND)) {
			Token operator = advance();	

			Expression right = parseEquality();

			left = new BinaryExpression(left, right, operator.getType());
		}

		return left;
	}

	Expression parseOr() {
		Expression left = parseAnd();

		while (check(TokenType.OR)) {
			Token operator = advance();	

			Expression right = parseAnd();

			left = new BinaryExpression(left, right, operator.getType());
		}

		return left;
	}

	Expression parseExpression() {
		return parseOr();
	}

	Statement parseAssignmentStatement(boolean requireSemicolon) {
		Token token = expect(TokenType.IDENTIFIER);

		expect(TokenType.ASSIGN);

		Expression expression = parseExpression();

		if (requireSemicolon) expect(TokenType.SEMICOLON);

		IdentifierExpression ident_expression = new IdentifierExpression(token.getLexeme());

		return new ExpressionStatement(new AssignmentExpression(expression, ident_expression));
	}

	Statement parseBlock() {
		advance(); // consume Left brace {
		BlockStatement block = new BlockStatement();
		ArrayList<Statement> statements = block.statements;

		while(!check(TokenType.RBRACE) && !isAtEnd()) {
			Statement statement = parseStatement();
			statements.add(statement);
		}

		expect(TokenType.RBRACE);

		return block;
	}

	Statement parseIf() {
		advance();

		expect(TokenType.LPAREN);

		Expression condition = parseExpression();	

		expect(TokenType.RPAREN);

		Statement body = parseStatement();
		Statement elseBody = null;

		if (match(TokenType.ELSE)) {
			elseBody = parseStatement();
		}

		return new IfStatement(condition, body, elseBody);
	}

	Statement parseWhile() {
		advance();
		expect(TokenType.LPAREN);

		Expression condition = parseExpression();	

		expect(TokenType.RPAREN);

		Statement body = parseStatement();

		return new WhileStatement(condition, body);
	}

	Statement parsePrint() {
		advance();
		expect(TokenType.LPAREN);

		Expression printStatement = parseExpression();	

		expect(TokenType.RPAREN);
		expect(TokenType.SEMICOLON);

		return new PrintStatement(printStatement);
	}

	Statement parseFor() {
		advance(); // consume for
		
		expect(TokenType.LPAREN);

		Statement statement = parseStatement();
		Expression condition = parseExpression();

		expect(TokenType.SEMICOLON);

		Statement update = parseAssignmentStatement(false);

		expect(TokenType.RPAREN);

		Statement body = parseStatement();

		return new ForStatement(statement, condition, update, body);
	}

	Statement parseStatement() {
		Token token = peek();
		TokenType tokenType = token.getType();
		if (types.containsKey(tokenType)) {
			return parseDeclaration();
		}

		if (tokenType == TokenType.IDENTIFIER) {
			return parseAssignmentStatement(true);
		}

		if (tokenType == TokenType.IF) {
			return parseIf();
		}

		if (tokenType == TokenType.LBRACE) {
			return parseBlock();
		}

		if (tokenType == TokenType.WHILE) {
			return parseWhile();
		}

		if (tokenType == TokenType.PRINT) {
			return parsePrint();
		}

		if (tokenType == TokenType.FOR) {
			return parseFor();
		}

		throw new ParserException(token, "Found " + token.getType() + ", Expected valid statement");
	}

	Declaration parseDeclaration() {
		Type type = parseType();
		
		Token identifier = expect(TokenType.IDENTIFIER);

		String variable_name = identifier.getLexeme();

		Expression initializer = null;

		if (match(TokenType.ASSIGN)) {
			initializer = parseExpression();
		}

		expect(TokenType.SEMICOLON);

		return new Declaration(type, variable_name, initializer);
	}
	
	Program parseProgram() {
		Program program = new Program();		
		ArrayList<Statement> statements = program.statements;

		Token current = peek();

		while(current.getType() != TokenType.EOF) {
			Statement statement = parseStatement();
			current = peek();
			statements.add(statement);
		}

		return program;
	}	
}

class Main {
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

			for (Statement statement : AST.statements) {

				if (statement instanceof PrintStatement) {
					PrintStatement ps = (PrintStatement) statement;

					System.out.println(
							analyzer.typeCheckExpression(ps.expression)
					);
				}

				if (statement instanceof ExpressionStatement) {
					ExpressionStatement es = (ExpressionStatement) statement;

					System.out.println(
							analyzer.typeCheckExpression(es.expression)
					);
				}
			}

		//ASTPrinter astprinter = new ASTPrinter();

		//astprinter.print(AST);

		} catch (ParserException e) {
			System.out.println(e.getMessage());
		}
	}
}
