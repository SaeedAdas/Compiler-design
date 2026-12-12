package Parser;

class SemanticException extends RuntimeException {

    SemanticException(String message) {
        super("Semantic Error: " + message);
    }
}