package Parser;

import Scanner.TokenType;
import java.util.ArrayList;

class IRGenerator {
	ArrayList<Quadruple> instructions;

	int tempCounter;
	int labelCounter;

	IRGenerator() {
		instructions = new ArrayList<>();

		tempCounter = 1;
		labelCounter = 1;
	}	

	Operand newTemp(Type type) {
		return new Operand(OperandKind.TEMPORARY, "t" + tempCounter++, type);
	}
	
	Operand newLabel() {
		return new Operand(OperandKind.LABEL, "L" + labelCounter++, null);
	}

	void add(IROp operator, Operand arg1, Operand arg2, Operand result) {
		Quadruple quad = new Quadruple(operator);
		quad.arg1 = arg1;
		quad.arg2 = arg2;
		quad.result = result;

		instructions.add(quad);
	}

	IROp mapOperator(TokenType tokenType) {
		switch(tokenType) {
			case TokenType.ADD: return IROp.ADD;
			case TokenType.SUBTRACT: return IROp.SUBTRACT;
			case TokenType.MULTIPLY: return IROp.MULTIPLY;
			case TokenType.DIVIDE: return IROp.DIVIDE;
			case TokenType.AND: return IROp.AND;
			case TokenType.OR: return IROp.OR;
			case TokenType.NOT: return IROp.NOT;
			case TokenType.EQUAL: return IROp.EQUAL;
			case TokenType.NOT_EQUAL: return IROp.NOT_EQUAL;
			case TokenType.LESS_THAN: return IROp.LESS_THAN;
			case TokenType.LESS_EQUAL: return IROp.LESS_EQUAL;
			case TokenType.GREATER_THAN: return IROp.GREATER_THAN;
			case TokenType.GREATER_EQUAL: return IROp.GREATER_EQUAL;
		}
		return null;
	}

	Operand promoteOperand(Operand arg) {
		Operand result = newTemp(Type.DOUBLE);
		add(IROp.INT_TO_DOUBLE, arg, null, result);
		return result;
	}

	Operand generateExpression(Expression expression) {
		if (expression instanceof LiteralExpression) {
			LiteralExpression le = (LiteralExpression) expression;

			return new Operand(OperandKind.CONSTANT, le.value, le.type);
		} else if (expression instanceof IdentifierExpression) {
			IdentifierExpression ie = (IdentifierExpression) expression;

			return new Operand(OperandKind.VARIABLE, ie.name + "_" + ie.symbol.id, ie.symbol.type);
		} else if (expression instanceof BinaryExpression) {
			BinaryExpression be = (BinaryExpression) expression;

			if (be.operator == TokenType.AND) {
				return generateLogicalAnd(be);
			} else if (be.operator == TokenType.OR) {
				return generateLogicalOr(be);
			}

			Operand arg1 = generateExpression(be.left);
			Operand arg2 = generateExpression(be.right);

			if (arg1.type == Type.DOUBLE && arg2.type == Type.INT) {
				arg2 = promoteOperand(arg2);
			} else if (arg2.type == Type.DOUBLE && arg1.type == Type.INT) {
				arg1 = promoteOperand(arg1);
			}

			IROp operator = mapOperator(be.operator);

			Operand result = newTemp(be.type);

			add(operator, arg1, arg2, result);

			return result;

		} else if (expression instanceof UnaryExpression) {
			UnaryExpression ue = (UnaryExpression) expression;

			Operand operand = generateExpression(ue.operand);

			Operand temp = newTemp(operand.type);

			IROp irop = mapOperator(ue.operator);

			irop = irop == IROp.SUBTRACT ? IROp.NEGATE : irop;

			add(irop, operand, null, temp);
			return temp;
		} else if (expression instanceof AssignmentExpression) {
			AssignmentExpression ae = (AssignmentExpression) expression;

			Operand result = generateExpression(ae.target);
			Operand arg1 = generateExpression(ae.value);

			if (result.type == Type.DOUBLE && arg1.type == Type.INT) {
				arg1 = promoteOperand(arg1);
			}

			add(IROp.ASSIGN, arg1, null, result);

			return result;
		}

		throw new IllegalStateException("Unknown expression type: " + expression.type);
	}

	Operand generateLogicalAnd(BinaryExpression be) {
		Operand left = generateExpression(be.left);

		Operand falseValue = new Operand(OperandKind.CONSTANT, "false", Type.BOOLEAN);

		Operand result = newTemp(Type.BOOLEAN);

		Operand skip = newLabel();

		add(IROp.ASSIGN, falseValue, null, result);

		add(IROp.IF_FALSE, left, null, skip);

		Operand right =  generateExpression(be.right);

		add(IROp.ASSIGN, right, null, result);

		add(IROp.LABEL, null, null, skip);

		return result;
	}

	Operand generateLogicalOr(BinaryExpression be) {
		Operand left = generateExpression(be.left);

		Operand trueValue = new Operand(OperandKind.CONSTANT, "true", Type.BOOLEAN);

		Operand result = newTemp(Type.BOOLEAN);

		Operand ifFalse = newLabel();
		Operand ifTrue = newLabel();

		add(IROp.ASSIGN, trueValue, null, result);

		add(IROp.IF_FALSE, left, null, ifFalse);
		add(IROp.GOTO, null, null, ifTrue);

		add(IROp.LABEL, null, null, ifFalse);

		Operand right =  generateExpression(be.right);

		add(IROp.ASSIGN, right, null, result);

		add(IROp.LABEL, null, null, ifTrue);

		return result;
	}

	void generate(Program program) {
		for (Statement statement : program.statements) {
			generateStatement(statement);
		}
	}

	void generateStatement(Statement statement) {
		if (statement instanceof Declaration) {
			Declaration declaration = (Declaration) statement;

			Symbol variable = declaration.symbol;
			String name = variable.name;
			int id = variable.id;
			Type type = variable.type;

			Operand target = new Operand(OperandKind.VARIABLE, name + "_" + id, type);

			if (declaration.initializer != null) {
				Operand initializer = generateExpression(declaration.initializer);
				if (initializer.type == Type.INT && target.type == Type.DOUBLE) {
					initializer = promoteOperand(initializer);
				}
				add(IROp.ASSIGN, initializer, null, target);
			}

		} else if (statement instanceof ExpressionStatement) {
			ExpressionStatement es = (ExpressionStatement) statement;
			generateExpression(es.expression);

		} else if (statement instanceof PrintStatement) {
			PrintStatement ps = (PrintStatement) statement;
			Operand arg = generateExpression(ps.expression);

			add(IROp.PRINT, arg, null, null);

		} else if (statement instanceof BlockStatement) {
			BlockStatement bs = (BlockStatement) statement;

			for (Statement s : bs.statements) {
				generateStatement(s);
			}

		} else if (statement instanceof IfStatement) {
			IfStatement IF = (IfStatement) statement;


			Operand condition = generateExpression(IF.condition);

			Operand l1 = newLabel();
			Operand l2 = null;

			add(IROp.IF_FALSE, condition, null, l1);

			generateStatement(IF.body);

			if (IF.elseBody != null) {
				l2 = newLabel();
				add(IROp.GOTO, null, null, l2);
			}

			add(IROp.LABEL, null, null, l1);

			if (IF.elseBody != null) {
				generateStatement(IF.elseBody);
				add(IROp.LABEL, null, null, l2);
			}

		} else if (statement instanceof WhileStatement) {
			WhileStatement While = (WhileStatement) statement;

			Operand start = newLabel();

			add(IROp.LABEL, null, null, start);

			Operand end = newLabel();

			Operand condition = generateExpression(While.condition);

			add(IROp.IF_FALSE, condition, null, end);
			generateStatement(While.body);

			add(IROp.GOTO, null, null, start);

			add(IROp.LABEL, null, null, end);
		} else if (statement instanceof ForStatement) {
			ForStatement For = (ForStatement) statement;

			generateStatement(For.initializer);

			Operand start = newLabel();
			Operand end = newLabel();

			add(IROp.LABEL, null, null, start);

			Operand condition = generateExpression(For.condition);

			add(IROp.IF_FALSE, condition, null, end);

			generateStatement(For.body);
			generateStatement(For.update);

			add(IROp.GOTO, null, null, start);

			add(IROp.LABEL, null, null, end);

		}
	}
}
