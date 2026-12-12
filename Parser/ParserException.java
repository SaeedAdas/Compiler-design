package Parser;

import Scanner.Token;

public class ParserException extends RuntimeException {

    public ParserException(Token token, String message) {
        super("Syntax Error [Line: " + token.getLine() + ", Column: " + token.getColumn() + "]: " + message);
    }
}