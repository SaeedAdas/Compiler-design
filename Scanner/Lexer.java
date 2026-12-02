package Scanner;

import java.io.BufferedReader;
import java.io.FileReader;
import java.io.IOException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.regex.Matcher;
import java.util.regex.Pattern;


class ErrorToken {
	String ErrorType;
	String error;
	int line;
	int column;
	 
	ErrorToken(String ErrorType, String error, int line, int column) {
		this.ErrorType = ErrorType;
		this.error = error;
		this.line = line;
		this.column = column;
	}

	@Override
	public String toString() {
		return "Lexical Error [Line " + line + ", Column " + column + "]" + "\n" + ErrorType + ": " + error;
	}
}

public class Lexer {
    int position = 0;
    String source;
    int length;

    int line = 1;
    int column = 1;

    HashMap<String, TokenType> keywords = new HashMap<>();
    HashMap<String, TokenType> symbols = new HashMap<>();

    public ArrayList<ErrorToken> errorTokens = new ArrayList<>();


    static final Pattern identifierPattern = Pattern.compile("[a-zA-Z_][a-zA-Z0-9_]*");
    static final Pattern whitespacePattern = Pattern.compile("\\s+");
    static final Pattern numberPattern = Pattern.compile("[0-9]+(\\.[0-9]+)?");
    static final Pattern symbolPattern = Pattern.compile("(\\+|-|==|=|\\*|/|<=|>=|<|>|;|!=|\\(|\\)|\\{|\\}|!|&&|\\|\\||\")");

    static final Pattern invalidVariable = Pattern.compile("[0-9]+[a-zA-Z_][a-zA-Z0-9_]*");


    public Lexer(String source) {
        this.source = source;
        this.length = source.length();

        keywords.put("if", TokenType.IF);
        keywords.put("while", TokenType.WHILE);
        keywords.put("for", TokenType.FOR);
        keywords.put("else", TokenType.ELSE);
        keywords.put("int", TokenType.INT);
        keywords.put("double", TokenType.DOUBLE);
        keywords.put("boolean", TokenType.BOOLEAN);
        keywords.put("true", TokenType.TRUE);
        keywords.put("false", TokenType.FALSE);
        keywords.put("print", TokenType.PRINT);

        symbols.put("+", TokenType.ADD);
        symbols.put("-", TokenType.SUBTRACT);
        symbols.put("*", TokenType.MULTIPLY);
        symbols.put("/", TokenType.DIVIDE);
        symbols.put("<", TokenType.LESS_THAN);
        symbols.put(">", TokenType.GREATER_THAN);
        symbols.put("==", TokenType.EQUAL);
        symbols.put("=", TokenType.ASSIGN);
        symbols.put("<=", TokenType.LESS_EQUAL);
        symbols.put(">=", TokenType.GREATER_EQUAL);
        symbols.put("!=", TokenType.NOT_EQUAL);
        symbols.put(";", TokenType.SEMICOLON);
        symbols.put("(", TokenType.LPAREN);
        symbols.put(")", TokenType.RPAREN);
        symbols.put("{", TokenType.LBRACE);
        symbols.put("}", TokenType.RBRACE);
        symbols.put("!", TokenType.NOT);
        symbols.put("&&", TokenType.AND);
        symbols.put("||", TokenType.OR);
        symbols.put("\"", TokenType.QUOTE);
    }

    Token matchIdentifier() {

        Matcher matcher = identifierPattern.matcher(source);

        matcher.region(position, source.length());

        if(!matcher.lookingAt()) return null;

        String word = matcher.group();

        TokenType wordType = getWordType(word);

        Token token = new Token(wordType, word, line, column);

        advance(word);

        return token;
    }

    ErrorToken matchInvalidVariable() {

        Matcher matcher = invalidVariable.matcher(source);

        matcher.region(position, source.length());

        if(!matcher.lookingAt()) return null;

        String word = matcher.group();

        ErrorToken errorToken = new ErrorToken("Invalid variable name", word, line, column);

        advance(word);

        return errorToken;
    }

    ErrorToken invalidCharacter() {
        String character = String.valueOf(source.charAt(position));

	ErrorToken invalidCharacter = new ErrorToken("Invalid character", character, line, column);

        advance(character);

        return invalidCharacter;
    }

    public boolean hasErrors() {
        return !errorTokens.isEmpty();
    }

    public void printErrors() {
        for (ErrorToken error : errorTokens) {
            System.err.println(error);
        }
    }

    Token matchNumber() {

        Matcher matcher = numberPattern.matcher(source);

        matcher.region(position, source.length());

        if(!matcher.lookingAt()) return null;

        String number = matcher.group();

        Token token = new Token(TokenType.NUMBER, number, line, column);

        advance(number);

        return token;
    }

    void skipWhitespace() {
        Matcher matcher = whitespacePattern.matcher(source);

        matcher.region(position, source.length());

        if(!matcher.lookingAt()) return;

	String match = matcher.group();

        advance(match);
    }

    TokenType getWordType(String word) {
        if (keywords.containsKey(word)) {
            return keywords.get(word);
        }

        return TokenType.IDENTIFIER;
    }

    Token matchSymbol() {
        Matcher matcher = symbolPattern.matcher(source);

        matcher.region(position, source.length());

        if(!matcher.lookingAt()) return null;

        String symbol = matcher.group();

        Token token = new Token(symbols.get(symbol), symbol, line, column);

        advance(symbol);

        return token;
    }

    public ArrayList<Token> tokenize() {
        ArrayList<Token> tokens = new ArrayList<>();

        while(position < length) {
            skipWhitespace();

	    // Checks for End of file
	    if(position >= length) {
		break;
	    }

            Token word = matchIdentifier();
            if (word != null) {
                tokens.add(word);
                continue;
            }

            Token symbol = matchSymbol();
            if (symbol != null) {
                tokens.add(symbol);
                continue;
            }

	    ErrorToken invalidVariable = matchInvalidVariable();
	    if (invalidVariable != null) {
		errorTokens.add(invalidVariable);
		continue;
            }

            Token number = matchNumber();
            if (number != null) {
                tokens.add(number);
                continue;
            }

	    ErrorToken input = invalidCharacter();

	    errorTokens.add(input);
        }

	Token endOfFile = new Token(TokenType.EOF, "", line, column);

	tokens.add(endOfFile);

        return tokens;
    }

    void advance(String match) {
	int length = match.length();

	for (int i = 0; i < length; i++) {
		char c = match.charAt(i);
		if (c == '\n') {
			// This is help from AI. Windows reads \r\n as new line. Linux: \n. Mac: \r
			boolean preceededByCR = i > 0 && match.charAt(i - 1) == '\r';
			if(!preceededByCR) {
				line++;
			}

			column = 1;
		} else if (c == '\r') {
			line++;
			column = 1;
		} else {
			column++;
		}
	}

	position += length;
    }
}

class Main {

    public static void main(String args[]) {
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

            System.out.println(tokens.toString());
	        System.out.println(lexer.errorTokens);
    }
}
