package CalculatorApp.app;

import java.util.Scanner;

import CalculatorApp.app.Calculator.engine;

public class Calculatorconsole {

    public static void main(String[] args) {
        engine engine = new engine();
        Scanner sc = new Scanner(System.in);

        while (true) {
            System.out.print("Enter first number (or 'q' to quit): ");
            if (!sc.hasNextDouble()) break;
            double a = sc.nextDouble();

            System.out.print("Enter operator (+ - * /): ");
            String op = sc.next();

            System.out.print("Enter second number: ");
            double b = sc.nextDouble();

            double result;
            try {
                result = switch (op) {
                    case "+" -> engine.sum(a, b);
                    case "-" -> engine.subtraction(a, b);
                    case "*" -> engine.multiply(a, b);
                    case "/" -> engine.divide(a, b);
                    default  -> throw new IllegalArgumentException("Bad operator");
                };
            } catch (ArithmeticException | IllegalArgumentException ex) {
                System.out.println("Error: " + ex.getMessage());
                continue;
            }
            System.out.println(a + " " + op + " " + b + " = " + result);
        }
        sc.close();
    }
}
    

