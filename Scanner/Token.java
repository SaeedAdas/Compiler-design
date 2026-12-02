package Scanner;

public class Token {
	TokenType type;
	String lexeme;
	int line;
	int column;

	Token(TokenType type, String lexeme, int line, int column) {
		this.type = type;
		this.lexeme = lexeme;
		this.line = line;
		this.column = column;
	}

    	public TokenType getType() {
    		return type;
    	}

    	public int getLine() {
    		return line;
    	}

    	public int getColumn() {
    		return column;
    	}
    	public String getLexeme() {
    		return lexeme;
    	}

        @Override
        public String toString() {
            if (type == TokenType.IDENTIFIER || type == TokenType.NUMBER) {
                return type + "(" + lexeme + ")";
            }
            return type.toString();
        }
}
