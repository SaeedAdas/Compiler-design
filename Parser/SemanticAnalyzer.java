package Parser;

import Scanner.TokenType;
import java.util.HashMap;
import java.util.HashSet;


public class SemanticAnalyzer {

	SymbolTable symbolTable;
	HashSet<TokenType> numericTypes;
	HashSet<TokenType> booleanTypes;
	HashSet<TokenType> returnNumeric;


	SemanticAnalyzer() {
		symbolTable = new SymbolTable();
		numericTypes = new HashSet<>();
		returnNumeric = new HashSet<>();
		booleanTypes = new HashSet<>();

		numericTypes.add(TokenType.ADD);
		numericTypes.add(TokenType.SUBTRACT);
		numericTypes.add(TokenType.DIVIDE);
		numericTypes.add(TokenType.MULTIPLY);
		numericTypes.add(TokenType.LESS_THAN);
		numericTypes.add(TokenType.LESS_EQUAL);
		numericTypes.add(TokenType.GREATER_THAN);
		numericTypes.add(TokenType.GREATER_EQUAL);

		returnNumeric.add(TokenType.ADD);
		returnNumeric.add(TokenType.SUBTRACT);
		returnNumeric.add(TokenType.DIVIDE);
		returnNumeric.add(TokenType.MULTIPLY);

		booleanTypes.add(TokenType.AND);
		booleanTypes.add(TokenType.OR);
	}

	void analyze(Program program) {
		// Pass 1: Name resolution
    		for (Statement statement : program.statements) {
        		resolveStatement(statement);
    		}

    		// Pass 2: Type checking
    		for (Statement statement : program.statements) {
        		typeCheckStatement(statement);
    		}
	}

	void resolveStatement(Statement statement) {
		if (statement instanceof Declaration) {
			Declaration declaration = (Declaration) statement;

			String name = declaration.name;
			Type type = declaration.type;

			if (symbolTable.isDeclaredLocally(name)) {
				throw new SemanticException("Variable: " + name + " was declared more than once");
			}

			if (declaration.initializer != null) {
				resolveExpression(declaration.initializer);
			}

			declaration.symbol = symbolTable.declare(name, type);

		} else if (statement instanceof ExpressionStatement) {
			ExpressionStatement es = (ExpressionStatement) statement;
			resolveExpression(es.expression);
		} else if (statement instanceof PrintStatement) {
			PrintStatement ps = (PrintStatement) statement;
			resolveExpression(ps.expression);
		} else if (statement instanceof BlockStatement) {
			BlockStatement bs = (BlockStatement) statement;

			symbolTable.enterScope();

			for (Statement s : bs.statements) {
				resolveStatement(s);	
			}
			
			symbolTable.exitScope();
			
		} else if (statement instanceof IfStatement) {
			IfStatement IF = (IfStatement) statement;

			// IF.condition and body can never be null
			resolveExpression(IF.condition);

			resolveStatement(IF.body);

			if (IF.elseBody != null) {
				resolveStatement(IF.elseBody);
			}
		} else if (statement instanceof WhileStatement) {
			WhileStatement While = (WhileStatement) statement;

			resolveExpression(While.condition);

			resolveStatement(While.body);
		} else if (statement instanceof ForStatement) {
			ForStatement For = (ForStatement) statement;

			symbolTable.enterScope();
			resolveStatement(For.initializer);


			resolveExpression(For.condition);
			resolveStatement(For.update);
			resolveStatement(For.body);
			symbolTable.exitScope();
		}
	}

	void resolveExpression(Expression expression) {
		if (expression instanceof IdentifierExpression) {
			IdentifierExpression ie = (IdentifierExpression) expression;

			ie.symbol = symbolTable.resolve(ie.name);
		} else if (expression instanceof BinaryExpression) {
			BinaryExpression be = (BinaryExpression) expression;

			resolveExpression(be.left);
			resolveExpression(be.right);
		} else if (expression instanceof UnaryExpression) {
			UnaryExpression ue = (UnaryExpression) expression;

			resolveExpression(ue.operand);
		} else if (expression instanceof AssignmentExpression) {
			AssignmentExpression ae = (AssignmentExpression) expression;

			resolveExpression(ae.target);

			if (ae.value != null) {
				resolveExpression(ae.value);
			}
		}
	}

	Type typeCheckExpression(Expression expression) {
		Type type = null;
		if (expression instanceof LiteralExpression) {
			LiteralExpression le = (LiteralExpression) expression;
			if (le.literalType == TokenType.TRUE || le.literalType == TokenType.FALSE) {
				type = Type.BOOLEAN;
			} else if (le.literalType == TokenType.NUMBER) {
				type = le.value.contains(".") ? Type.DOUBLE : Type.INT;
			} else {
				throw new SemanticException("Expected a literal type. Found " + le.literalType);
			}
		} else if (expression instanceof IdentifierExpression) {
			IdentifierExpression ie = (IdentifierExpression) expression;

			type = ie.symbol.type;
		} else if (expression instanceof UnaryExpression) {
			UnaryExpression ue = (UnaryExpression) expression;

			Type operandType = typeCheckExpression(ue.operand);

			if (ue.operator == TokenType.NOT && operandType != Type.BOOLEAN) {
				// there's binary operator ~ which flips every bit. But is different from !
				throw new SemanticException("Cannot assign NOT to " + operandType);
			} else if (ue.operator == TokenType.SUBTRACT && (operandType != Type.INT && operandType != Type.DOUBLE)) {
				throw new SemanticException("Cannot assign negative sign to " + operandType);
			}

			type = operandType;
		} else if (expression instanceof BinaryExpression) {
			BinaryExpression be = (BinaryExpression) expression;

			Type left = typeCheckExpression(be.left);
			Type right = typeCheckExpression(be.right);

			TokenType operator = be.operator;

			if (numericTypes.contains(operator)) {
				if (!isNumeric(left) || !isNumeric(right)) {
					throw new SemanticException("Left and right operands must be numeric");
				}

				if (returnNumeric.contains(operator)) {
					type = promoteNumeric(left, right);
				} else {
					type = Type.BOOLEAN;
				}
			} else if (booleanTypes.contains(operator)){
				if (!isBoolean(left) || !isBoolean(right)) {
					throw new SemanticException("Left and right operands must be boolean");
				}

				type = Type.BOOLEAN;
			} else if (operator == TokenType.EQUAL || operator == TokenType.NOT_EQUAL) {
				if (!(isNumeric(left) && isNumeric(right)) && !(isBoolean(left) && isBoolean(right))) {
					throw new SemanticException("Cannot compare " + left + " with " + right);
				}

				type = Type.BOOLEAN;
			}

		} else if (expression instanceof AssignmentExpression) {
			AssignmentExpression ae = (AssignmentExpression) expression;

			Type target = typeCheckExpression(ae.target);
			Type value = typeCheckExpression(ae.value);

			Type assignedType = assign(target, value);

			if (assignedType == null) {
				throw new SemanticException("Target and value have different types");
			}

			type = assignedType;
		}

		if (type == null) {
			throw new SemanticException("Unsupported expression or operator");
		}

		expression.type = type;
		return type;
	}

	void typeCheckStatement(Statement statement) {
		if (statement instanceof Declaration) {
			Declaration declaration = (Declaration) statement;
			
			Type decType = declaration.type;
			Expression initializer = declaration.initializer;

			if (initializer == null) return;
			Type expType = typeCheckExpression(initializer);
			
			if (assign(decType, expType) == null) throw new SemanticException("Cannot assign " + expType + " expression to " + decType);

		} else if (statement instanceof IfStatement) {
			IfStatement If = (IfStatement) statement;
			
			Expression condition = If.condition;
			Statement body = If.body;
			Statement elseBody = If.elseBody;
			
			Type conditionType = typeCheckExpression(condition);
		
			if (conditionType != Type.BOOLEAN) throw new SemanticException("Cannot assign " + conditionType + " expression to boolean");

			typeCheckStatement(body);
			
			if (elseBody != null) typeCheckStatement(elseBody);
			
		} else if (statement instanceof WhileStatement) {
			WhileStatement While = (WhileStatement) statement;
			
			Expression condition = While.condition;
			Statement body = While.body;
				
			Type conditionType = typeCheckExpression(condition);
		
			if (conditionType != Type.BOOLEAN) throw new SemanticException("Cannot assign " + conditionType + " expression to boolean");
			
			typeCheckStatement(body);
			
		} else if (statement instanceof ExpressionStatement) {
			typeCheckExpression(((ExpressionStatement) statement).expression);
		} else if (statement instanceof PrintStatement) {
			typeCheckExpression(((PrintStatement) statement).expression);
		} else if (statement instanceof ForStatement) {
			ForStatement For = (ForStatement) statement;
			
			Expression condition = For.condition;
			Statement body = For.body;
			Statement initializer = For.initializer;
			Statement update = For.update;
			
			typeCheckStatement(initializer);

			Type conditionType = typeCheckExpression(condition);
			
			if (conditionType != Type.BOOLEAN) throw new SemanticException("Cannot assign " + conditionType + " expression to boolean");

			typeCheckStatement(update);
			typeCheckStatement(body);
			
		} else if (statement instanceof BlockStatement) {
			for (Statement s : ((BlockStatement) statement).statements) {
				typeCheckStatement(s);
			}
		}
	}

	Type promoteNumeric(Type numeric1, Type numeric2) {
		return (numeric1 == Type.DOUBLE || numeric2 == Type.DOUBLE) ? Type.DOUBLE : Type.INT;
	}

	boolean isNumeric(Type number) {
		return number == Type.INT || number == Type.DOUBLE;
	}

	boolean isBoolean(Type number) {
		return number == Type.BOOLEAN;
	}

	Type assign(Type target, Type value) {
		if (target == Type.INT && value == Type.INT) return Type.INT;
		if (target == Type.DOUBLE && (value == Type.DOUBLE || value == Type.INT)) return Type.DOUBLE;
		if (target == Type.BOOLEAN && value == Type.BOOLEAN) return Type.BOOLEAN;
		return null;
	}
}


