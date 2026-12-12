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
			case TokenType.LESS_THAN: return IROp.LESS_THAN;
			case TokenType.LESS_EQUAL: return IROp.LESS_EQUAL;
			case TokenType.GREATER_THAN: return IROp.GREATER_THAN;
			case TokenType.GREATER_EQUAL: return IROp.GREATER_EQUAL;
		}
		return null;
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

			Operand arg1 = generateExpression(left);	
			Operand arg2 = generateExpression(right);	


		} else if (expression instanceof UnaryExpression) {
			UnaryExpression ue = (UnaryExpression) expression;

			Operand operand = generateExpression(ue.expression);

			// make sure if it's operand.type or ue.type
			Operand temp = newTemp(operand.type);

			IROp irop = mapOperator(ue.operator);

			irop = irop == IROp.SUBTRACT ? IROp.NEGATE : irop;

			add(irop, operand, null, temp);

			return temp;
		} else if (expression instanceof AssignmentExpression) {
			AssignmentExpression ae = (AssignmentExpression) expression;

			Operand operand = generateExpression(ae.target);

			if (ae.value != null) {
				resolveExpression(ae.value);
			}
		}
	}
}
