package Parser;

import java.util.HashMap;

class Quadruple {
	static HashMap<IROp, String> codeToString;

	IROp operator;

	Operand arg1;
	Operand arg2;
	Operand result;

	static {
		codeToString = new HashMap();

		codeToString.put(IROp.ASSIGN, "=");
		codeToString.put(IROp.ADD, "+");
		codeToString.put(IROp.SUBTRACT, "-");
		codeToString.put(IROp.MULTIPLY, "*");
		codeToString.put(IROp.DIVIDE, "/");
		codeToString.put(IROp.AND, "&&");
		codeToString.put(IROp.OR, "||");
		codeToString.put(IROp.EQUAL, "==");
		codeToString.put(IROp.NOT_EQUAL, "!=");
		codeToString.put(IROp.LESS_THAN, "<");
		codeToString.put(IROp.GREATER_THAN, ">");
		codeToString.put(IROp.LESS_EQUAL, "<=");
		codeToString.put(IROp.GREATER_EQUAL, ">=");
	}

	Quadruple(IROp operator) {
		this.operator = operator;
	}

	@Override
	public String toString() {
		switch(operator) {
			case IROp.ASSIGN:
				return result + " = " + arg1;
			case IROp.INT_TO_DOUBLE:
				return result + " = INT_TO_DOUBLE " + arg1;
			case IROp.NEGATE:
				return result + " = -" + arg1;
			case IROp.NOT:
				return result + " = !" + arg1;
            case IROp.IF_FALSE:
				return "IF_FALSE " + arg1 + " GOTO " + result;
			case IROp.PRINT:
				return "PRINT " + arg1;
			case IROp.LABEL: 
				return "LABEL " + result;
			case IROp.GOTO: 
				return " GOTO " + result;
			default:
				// binary operators 
				return result + " = " + arg1 + " " + codeToString.get(operator) + " " + arg2;
		}
	}
}
