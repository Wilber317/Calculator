package CalculatorApp.app;

import javax.swing.*;

import CalculatorApp.app.Calculator.engine;

import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

public class Calculatorgui extends JFrame implements ActionListener {

    private final engine engine = new engine();

    // 1. Declare components

    private JTextField display;
    private JButton addBtn, subBtn, mulBtn, divBtn, equalsBtn, clearBtn;
    private double num1 = 0;
    private char operator = ' ';
    private boolean waitingForSecondNumber = false;
    private String currentInput = "0";
    private String expressionPrefix = "";

    public Calculatorgui() {

        // 2. Set up the main window (JFrame)
        setTitle("My Calculator");
        setSize(800, 800);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLayout(new BorderLayout());
        setLocationRelativeTo(null);

        // 3. Create the display field
        display = new JTextField("0");
        display.setFont(new Font("Arial", Font.BOLD, 24));
        display.setHorizontalAlignment(JTextField.RIGHT);
        display.setEditable(false); // User cannot type directly
        display.setBackground(Color.WHITE);
        display.setForeground(Color.BLACK);
        display.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        add(display, BorderLayout.NORTH);

        // 4. Create a panel for buttons
        JPanel buttonPanel = new JPanel(new GridLayout(4, 4, 5, 5));
        JPanel numberPanel = new JPanel(new GridLayout(3, 3, 5, 5));

        for (int i = 1; i <= 9; i++) {
            JButton b = new JButton(String.valueOf(i));
            b.addActionListener(this);
            numberPanel.add(b);
        }

        JButton zero = new JButton("0");
        zero.addActionListener(this);
        numberPanel.add(zero);
        numberPanel.add(new JLabel("")); // spacer
        numberPanel.add(new JLabel(""));

        // 5. Create buttons
        addBtn = new JButton("+");
        subBtn = new JButton("-");
        mulBtn = new JButton("*");
        divBtn = new JButton("/");
        equalsBtn = new JButton("=");
        clearBtn = new JButton("C");

        // Add ActionListeners to buttons
        addBtn.addActionListener(this);
        subBtn.addActionListener(this);
        mulBtn.addActionListener(this);
        divBtn.addActionListener(this);
        equalsBtn.addActionListener(this);
        clearBtn.addActionListener(this);

        // Add buttons to the panel
        buttonPanel.add(addBtn);
        buttonPanel.add(subBtn);
        buttonPanel.add(mulBtn);
        buttonPanel.add(divBtn);
        buttonPanel.add(clearBtn);
        buttonPanel.add(equalsBtn);

        // Add the panel to the frame
        JPanel center = new JPanel(new BorderLayout(5, 5));
        center.add(numberPanel, BorderLayout.CENTER);
        center.add(buttonPanel, BorderLayout.SOUTH);
        add(center, BorderLayout.CENTER);

        // 6. Make the window visible
        setVisible(true);
    }

    // 7. Handle button clicks
    @Override
    public void actionPerformed(ActionEvent e) {

        Object src = e.getSource();

        // Clear button logic

        if (src == clearBtn) {
            display.setText("0");
            currentInput = "0";
            expressionPrefix = "";
            num1 = 0;
            operator = ' ';
            waitingForSecondNumber = false;
            return;
        }

        if (src instanceof JButton b && b.getText().matches("[0-9]")) {
            if (waitingForSecondNumber) {
                currentInput = b.getText();
                waitingForSecondNumber = false;
            } else if (currentInput.equals("0")) {
                currentInput = b.getText();
            } else {
                currentInput += b.getText();
            }
            updateDisplay();
            return;
        }

        // Operator buttons logic
        if (src == addBtn || src == subBtn || src == mulBtn || src == divBtn) {
            num1 = Double.parseDouble(currentInput);
            operator = e.getActionCommand().charAt(0);
            expressionPrefix = currentInput + " " + operator;
            waitingForSecondNumber = true;
            updateDisplay();
            return;
        }

        // Equals button logic
        if (src == equalsBtn) {
            double num2 = Double.parseDouble(currentInput);
            double result;
            try {
                result = switch (operator) {
                    case '+' -> engine.sum(num1, num2);
                    case '-' -> engine.subtraction(num1, num2);
                    case '*' -> engine.multiply(num1, num2);
                    case '/' -> engine.divide(num1, num2);
                    default -> num2;
                };
            } catch (ArithmeticException ex) {
                display.setText("Error: Div by 0");
                currentInput = "Error: Div by 0";
                waitingForSecondNumber = true;
                return;
            }
            currentInput = String.valueOf(result);
            expressionPrefix = "";
            display.setText(currentInput);
            waitingForSecondNumber = true;
        }
    }

    private void updateDisplay() {
        display.setText(expressionPrefix.isEmpty()
                ? currentInput
                : expressionPrefix + (waitingForSecondNumber ? "" : " " + currentInput));
    }

    public static void main(String[] args) {
        // Run the GUI on the Event Dispatch Thread (Best Practice)
        SwingUtilities.invokeLater(() -> new Calculatorgui() );
    }
}
