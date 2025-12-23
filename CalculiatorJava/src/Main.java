// Calculator_Java
// Жёсткий консольный калькулятор с поддержкой:
// +  -  *  /  скобок  ( )  и вещественных чисел

import java.util.*;

 class Calculator {

    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);
        System.out.println("Calculator_Java — введите выражение (например: 2*(3+4)/5)");
        System.out.println("Для выхода напишите: exit");

        while (true) {
            System.out.print("> ");
            String input = scanner.nextLine();

            if (input.equalsIgnoreCase("exit")) {
                System.out.println("Выход...");
                break;
            }

            try {
                double result = evaluate(input);
                System.out.println("= " + result);
            } catch (Exception e) {
                System.out.println("Ошибка: " + e.getMessage());
            }
        }
    }

    public static double evaluate(String expression) {
        List<String> tokens = tokenize(expression);
        return parseExpression(tokens);
    }

    private static List<String> tokenize(String expr) {
        List<String> tokens = new ArrayList<>();
        StringBuilder number = new StringBuilder();

        for (int i = 0; i < expr.length(); i++) {
            char c = expr.charAt(i);

            if (Character.isWhitespace(c)) continue;

            if (Character.isDigit(c) || c == '.') {
                number.append(c);
            } else {
                if (number.length() > 0) {
                    tokens.add(number.toString());
                    number.setLength(0);
                }
                tokens.add(String.valueOf(c));
            }
        }

        if (number.length() > 0) {
            tokens.add(number.toString());
        }
        return tokens;
    }

    private static double parseExpression(List<String> tokens) {
        return parseAddSub(tokens, new int[]{0});
    }

    private static double parseAddSub(List<String> tokens, int[] index) {
        double value = parseMulDiv(tokens, index);

        while (index[0] < tokens.size()) {
            String op = tokens.get(index[0]);
            if (!op.equals("+") && !op.equals("-")) break;
            index[0]++;
            double next = parseMulDiv(tokens, index);
            value = op.equals("+") ? value + next : value - next;
        }
        return value;
    }

    private static double parseMulDiv(List<String> tokens, int[] index) {
        double value = parseUnary(tokens, index);

        while (index[0] < tokens.size()) {
            String op = tokens.get(index[0]);
            if (!op.equals("*") && !op.equals("/")) break;
            index[0]++;
            double next = parseUnary(tokens, index);
            value = op.equals("*") ? value * next : value / next;
        }
        return value;
    }

    private static double parseUnary(List<String> tokens, int[] index) {
        String token = tokens.get(index[0]);
        if (token.equals("-")) {
            index[0]++;
            return -parseUnary(tokens, index);
        }
        return parsePrimary(tokens, index);
    }

    private static double parsePrimary(List<String> tokens, int[] index) {
        String token = tokens.get(index[0]);

        if (token.equals("(")) {
            index[0]++;
            double value = parseAddSub(tokens, index);
            if (!tokens.get(index[0]).equals(")")) {
                throw new RuntimeException("Ожидалась закрывающая скобка");
            }
            index[0]++;
            return value;
        }

        index[0]++;
        return Double.parseDouble(token);
    }
}
