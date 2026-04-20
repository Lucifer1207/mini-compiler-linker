package compiler;

import java.util.ArrayList;
import java.util.List;

public class CodeGenerator {

    private int registerCount = 1;
    private List<String> instructions = new ArrayList<>();

    public List<String> generate(ASTNode node) {
        generateCode(node);
        return instructions;
    }

    private String generateCode(ASTNode node) {
        if (node == null) return "";

        // Leaf node
        if (node.left == null && node.right == null) {

            String reg = "R" + registerCount++;

            if (Character.isDigit(node.value.charAt(0))) {
                instructions.add("MOV " + reg + ", " + node.value);
            } else {
                instructions.add("LOAD " + reg + ", " + node.value); // symbolic
            }

            return reg;
        }

        // Assignment
        if (node.value.equals("=")) {
            String rightReg = generateCode(node.right);
            instructions.add("STORE " + node.left.value + ", " + rightReg); // symbolic
            return "";
        }

        String leftReg = generateCode(node.left);
        String rightReg = generateCode(node.right);

        switch (node.value) {
            case "+":
                instructions.add("ADD " + leftReg + ", " + rightReg);
                break;
            case "-":
                instructions.add("SUB " + leftReg + ", " + rightReg);
                break;
            case "*":
                instructions.add("MUL " + leftReg + ", " + rightReg);
                break;
            case "/":
                instructions.add("DIV " + leftReg + ", " + rightReg);
                break;
        }

        return leftReg;
    }
}