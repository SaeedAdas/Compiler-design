package Parser;

public class ASTPrinter {

    void print(Program program) {
        line(0, "Program");

        for (Statement statement : program.statements) {
            printStatement(statement, 1);
        }
    }

    void printStatement(Statement statement, int depth) {
        if (statement instanceof Declaration) {
            Declaration declaration = (Declaration) statement;
            line(depth, "Declaration: " + declaration.type + " " + declaration.name);

            if (declaration.initializer != null) {
                line(depth + 1, "Initializer:");
                printExpression(declaration.initializer, depth + 2);
            }
            return;
        }

        if (statement instanceof ExpressionStatement) {
            ExpressionStatement expressionStatement = (ExpressionStatement) statement;
            line(depth, "ExpressionStatement");
            printExpression(expressionStatement.expression, depth + 1);
            return;
        }

        if (statement instanceof BlockStatement) {
            BlockStatement block = (BlockStatement) statement;
            line(depth, "BlockStatement");

            for (Statement child : block.statements) {
                printStatement(child, depth + 1);
            }
            return;
        }

        if (statement instanceof IfStatement) {
            IfStatement ifStatement = (IfStatement) statement;
            line(depth, "IfStatement");
            line(depth + 1, "Condition:");
            printExpression(ifStatement.condition, depth + 2);
            line(depth + 1, "Then:");
            printStatement(ifStatement.body, depth + 2);

            if (ifStatement.elseBody != null) {
                line(depth + 1, "Else:");
                printStatement(ifStatement.elseBody, depth + 2);
            }
            return;
        }

        if (statement instanceof WhileStatement) {
            WhileStatement whileStatement = (WhileStatement) statement;
            line(depth, "WhileStatement");
            line(depth + 1, "Condition:");
            printExpression(whileStatement.condition, depth + 2);
            line(depth + 1, "Body:");
            printStatement(whileStatement.body, depth + 2);
            return;
        }

        if (statement instanceof ForStatement) {
            ForStatement forStatement = (ForStatement) statement;
            line(depth, "ForStatement");
            line(depth + 1, "Initializer:");
            printStatement(forStatement.initializer, depth + 2);
            line(depth + 1, "Condition:");
            printExpression(forStatement.condition, depth + 2);
            line(depth + 1, "Update:");
            printStatement(forStatement.update, depth + 2);
            line(depth + 1, "Body:");
            printStatement(forStatement.body, depth + 2);
            return;
        }

        if (statement instanceof PrintStatement) {
            PrintStatement printStatement = (PrintStatement) statement;
            line(depth, "PrintStatement");
            printExpression(printStatement.expression, depth + 1);
            return;
        }

        throw new IllegalArgumentException("Unknown statement node: " + statement.getClass().getSimpleName());
    }

    void printExpression(Expression expression, int depth) {
        if (expression instanceof LiteralExpression) {
            LiteralExpression literal = (LiteralExpression) expression;
            line(depth, "Literal: " + literal.value + " [" + literal.type + "]");
            return;
        }

        if (expression instanceof IdentifierExpression) {
            IdentifierExpression identifier = (IdentifierExpression) expression;
            line(depth, "Identifier: " + identifier.name + " [" + identifier.type + ", symbol=" + identifier.symbol.id + "]");
            return;
        }

        if (expression instanceof UnaryExpression) {
            UnaryExpression unary = (UnaryExpression) expression;
            line(depth, "UnaryExpression: " + unary.operator + " [" + unary.type + "]");
            printExpression(unary.operand, depth + 1);
            return;
        }

        if (expression instanceof BinaryExpression) {
            BinaryExpression binary = (BinaryExpression) expression;
            line(depth, "BinaryExpression: " + binary.operator + " [" + binary.type + "]");
            printExpression(binary.left, depth + 1);
            printExpression(binary.right, depth + 1);
            return;
        }

        if (expression instanceof AssignmentExpression) {
            AssignmentExpression assignment = (AssignmentExpression) expression;
            line(depth, "AssignmentExpression [" + assignment.type + "]");
            line(depth + 1, "Target:");
            printExpression(assignment.target, depth + 2);
            line(depth + 1, "Value:");
            printExpression(assignment.value, depth + 2);
            return;
        }

        throw new IllegalArgumentException("Unknown expression node: " + expression.getClass().getSimpleName());
    }

    void indent(int depth) {
        for (int i = 0; i < depth; i++) {
            System.out.print("    ");
        }
    }

    void line(int depth, String text) {
        indent(depth);
        System.out.println(text);
    }
}
