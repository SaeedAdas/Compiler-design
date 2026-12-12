package Parser;

enum OperandKind {
	CONSTANT,
	VARIABLE,
	TEMPORARY,
	LABEL
}

class Operand {
	final OperandKind kind;
	final String value;
	final Type type;

	Operand(OperandKind kind, String value, Type type) {
		this.kind = kind;
		this.value = value;
		this.type = type;
	}

	@Override
	public String toString() {
		if (this.kind == OperandKind.TEMPORARY) {
			return "%" + value;
		}
		return value;
	}
}
