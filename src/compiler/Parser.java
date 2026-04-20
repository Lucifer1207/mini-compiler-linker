package compiler;

import java.util.List;

public class Parser {

    private List<Token> tokens;
    private int pos = 0;

    public Parser(List<Token> tokens) {
        this.tokens = tokens;
    }

    private Token currentToken() {
        if (pos < tokens.size()) return tokens.get(pos);
        return null;
    }

    private void eat(TokenType type) {
        if (currentToken() != null && currentToken().type == type) {
            pos++;
        } else {
            throw new RuntimeException("Unexpected token: " + currentToken());
        }
    }

    // assignment → IDENTIFIER '=' expression
    public ASTNode parse() {
        ASTNode left = new ASTNode(currentToken().value);
        eat(TokenType.IDENTIFIER);

        eat(TokenType.ASSIGN);

        ASTNode right = expression();

        ASTNode root = new ASTNode("=");
        root.left = left;
        root.right = right;

        return root;
    }

    // expression → term ((+ | -) term)*
    private ASTNode expression() {
        ASTNode node = term();

        while (currentToken() != null &&
                (currentToken().type == TokenType.PLUS ||
                        currentToken().type == TokenType.MINUS)) {

            String op = currentToken().value;
            eat(currentToken().type);

            ASTNode newNode = new ASTNode(op);
            newNode.left = node;
            newNode.right = term();

            node = newNode;
        }

        return node;
    }

    // term → factor ((* | /) factor)*
    private ASTNode term() {
        ASTNode node = factor();

        while (currentToken() != null &&
                (currentToken().type == TokenType.MULTIPLY ||
                        currentToken().type == TokenType.DIVIDE)) {

            String op = currentToken().value;
            eat(currentToken().type);

            ASTNode newNode = new ASTNode(op);
            newNode.left = node;
            newNode.right = factor();

            node = newNode;
        }

        return node;
    }

    // factor → NUMBER | IDENTIFIER
    private ASTNode factor() {
        Token token = currentToken();

        if (token.type == TokenType.NUMBER) {
            eat(TokenType.NUMBER);
            return new ASTNode(token.value);
        }

        if (token.type == TokenType.IDENTIFIER) {
            eat(TokenType.IDENTIFIER);
            return new ASTNode(token.value);
        }

        throw new RuntimeException("Unexpected token in factor: " + token);
    }
}