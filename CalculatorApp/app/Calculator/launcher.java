package CalculatorApp.app.Calculator;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.awt.event.*;
import java.math.BigDecimal;
import java.net.URL;

public class launcher extends JFrame {

    private static final Color BG          = new Color(0x1E1E2E);
    private static final Color DISPLAY_BG  = new Color(0x2A2A3D);
    private static final Color BTN_NUM     = new Color(0x3A3A55);
    private static final Color BTN_NUM_HOV = new Color(0x4A4A6A);
    private static final Color BTN_OP      = new Color(0xE67E22);
    private static final Color BTN_OP_HOV  = new Color(0xF39C12);
    private static final Color BTN_EQ      = new Color(0x27AE60);
    private static final Color BTN_EQ_HOV  = new Color(0x2ECC71);
    private static final Color BTN_CLEAR   = new Color(0xC0392B);
    private static final Color BTN_CLEAR_HOV = new Color(0xE74C3C);
    private static final Color TEXT        = Color.WHITE;

    private final engine engine = new engine();
    private final JTextField display = new JTextField("0");
    private final DefaultListModel<String> historyModel = new DefaultListModel<>();
    private final JList<String> historyList = new JList<>(historyModel);

    private double  num1 = 0;
    private char    operator = ' ';
    private boolean waitingForSecondNumber = false;
    private boolean justEvaluated = false;
    private String currentInput = "0";
    private String expressionPrefix = "";

    public launcher() {
        setTitle("Calculator");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setMinimumSize(new Dimension(520, 580));

        // --- LOAD CUSTOM ICON ---
        try {
            URL iconURL = getClass().getResource("/icon.png");
            if (iconURL != null) {
                Image icon = Toolkit.getDefaultToolkit().getImage(iconURL);
                setIconImage(icon); // Sets it for the taskbar
            }
        } catch (Exception e) {
            System.out.println("Icon not found!");
        }

        getContentPane().setBackground(BG);
        setLayout(new BorderLayout(12, 12));
        ((JComponent) getContentPane()).setBorder(new EmptyBorder(14, 14, 14, 14));

        add(buildDisplay(), BorderLayout.NORTH);
        add(buildKeypad(),  BorderLayout.CENTER);
        add(buildHistory(), BorderLayout.EAST);

        installKeyBindings();

        pack();
        setLocationRelativeTo(null); 
        setVisible(true);
    }

    private JComponent buildDisplay() {
        display.setFont(new Font("Segoe UI", Font.BOLD, 42));
        display.setHorizontalAlignment(JTextField.RIGHT);
        display.setEditable(false);
        display.setBackground(DISPLAY_BG);
        display.setForeground(TEXT);
        display.setBorder(new EmptyBorder(18, 18, 18, 18));
        display.setCaretColor(TEXT);

        JPanel wrap = new JPanel(new BorderLayout());
        wrap.setBackground(BG);
        wrap.add(display, BorderLayout.CENTER);
        return wrap;
    }

    private JComponent buildKeypad() {
        JPanel grid = new JPanel(new GridLayout(5, 4, 8, 8));
        grid.setBackground(BG);

        String[][] layout = {
            { "C", "±", "%", "/" },
            { "7", "8", "9", "*" },
            { "4", "5", "6", "-" },
            { "1", "2", "3", "+" },
            { "0", ".", "⌫", "=" }
        };

        for (String[] row : layout) {
            for (String label : row) {
                RoundButton btn = new RoundButton(label);
                styleButton(btn, label);
                btn.addActionListener(this::onButton);
                grid.add(btn);
            }
        }
        return grid;
    }

    private void styleButton(RoundButton b, String label) {
        b.setFont(new Font("Segoe UI", Font.BOLD, 22));
        b.setForeground(TEXT);
        b.setFocusPainted(false);

        if (label.equals("=")) {
            b.setColors(BTN_EQ, BTN_EQ_HOV);
        } else if (label.equals("+") || label.equals("-") || label.equals("*") || label.equals("/")) {
            b.setColors(BTN_OP, BTN_OP_HOV);
        } else if (label.equals("C") || label.equals("⌫")) {
            b.setColors(BTN_CLEAR, BTN_CLEAR_HOV);
        } else {
            b.setColors(BTN_NUM, BTN_NUM_HOV);
        }
    }

    private static class RoundButton extends JButton {
        private Color base = Color.GRAY, hover = Color.LIGHT_GRAY;
        private boolean isHover = false;

        RoundButton(String text) { 
            super(text); 
            setContentAreaFilled(false); 
            setBorderPainted(false);
            setFocusPainted(false);
            addMouseListener(new MouseAdapter() {
                @Override public void mouseEntered(MouseEvent e) { isHover = true;  repaint(); }
                @Override public void mouseExited (MouseEvent e) { isHover = false; repaint(); }
            });
        }

        void setColors(Color base, Color hover) {
            this.base = base; this.hover = hover; repaint();
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(isHover ? hover : base);
            g2.fillRoundRect(0, 0, getWidth(), getHeight(), 16, 16);
            g2.dispose();
            super.paintComponent(g);
        }
    }

    private JComponent buildHistory() {
        historyList.setBackground(DISPLAY_BG);
        historyList.setForeground(TEXT);
        historyList.setFont(new Font("Consolas", Font.PLAIN, 14));
        historyList.setSelectionBackground(BTN_OP);
        historyList.setSelectionForeground(Color.WHITE);

        JScrollPane scroll = new JScrollPane(historyList);
        scroll.setPreferredSize(new Dimension(180, 0));
        scroll.setBorder(BorderFactory.createEmptyBorder());
        scroll.getViewport().setBackground(DISPLAY_BG);

        JLabel title = new JLabel("History");
        title.setForeground(TEXT);
        title.setFont(new Font("Segoe UI", Font.BOLD, 14));
        title.setBorder(new EmptyBorder(0, 0, 8, 0));

        JButton clearHistory = new JButton("Clear");
        clearHistory.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        clearHistory.setFocusPainted(false);
        clearHistory.addActionListener(e -> historyModel.clear());

        JPanel panel = new JPanel(new BorderLayout(0, 8));
        panel.setBackground(BG);
        panel.add(title, BorderLayout.NORTH);
        panel.add(scroll, BorderLayout.CENTER);
        panel.add(clearHistory, BorderLayout.SOUTH);
        return panel;
    }

    private void onButton(ActionEvent e) {
        String label = ((JButton) e.getSource()).getText();
        handleKey(label);
    }

    private void handleKey(String label) {
        switch (label) {
            case "C"   -> resetAll();
            case "⌫"   -> backspace();
            case "±"   -> toggleSign();
            case "%"   -> percent();
            case "+", "-", "*", "/" -> setOperator(label.charAt(0));
            case "="   -> evaluate();
            case "."   -> appendDecimalPoint();
            default    -> { if (label.matches("[0-9]")) appendDigit(label); }
        }
    }

    private void appendDigit(String d) {
        if (waitingForSecondNumber || justEvaluated) {
            if (justEvaluated && operator == ' ') expressionPrefix = "";
            currentInput = d;
            waitingForSecondNumber = false;
            justEvaluated = false;
        } else if (currentInput.equals("0")) {
            currentInput = d;
        } else if (currentInput.length() < 15) {
            currentInput += d;
        }
        updateDisplay();
    }

    private void appendDecimalPoint() {
        if (waitingForSecondNumber || justEvaluated) {
            if (justEvaluated && operator == ' ') expressionPrefix = "";
            currentInput = "0.";
            waitingForSecondNumber = false;
            justEvaluated = false;
            updateDisplay();
            return;
        }
        if (!currentInput.contains(".")) {
            currentInput += ".";
        }
        updateDisplay();
    }

    private void backspace() {
        if (waitingForSecondNumber) {
            currentInput = "0";
            waitingForSecondNumber = false;
            updateDisplay();
            return;
        }
        String t = currentInput;
        if (t.length() <= 1 || t.equals("0")) {
            currentInput = "0";
        } else {
            String next = t.substring(0, t.length() - 1);
            currentInput = next.equals("-") || next.isEmpty() ? "0" : next;
        }
        justEvaluated = false;
        updateDisplay();
    }

    private void toggleSign() {
        String t = currentInput;
        if (t.equals("0")) return;
        currentInput = t.startsWith("-") ? t.substring(1) : "-" + t;
        updateDisplay();
    }

    private void percent() {
        try {
            double v = Double.parseDouble(currentInput) / 100.0;
            currentInput = trim(v);
            justEvaluated = false;
            updateDisplay();
        } catch (NumberFormatException ignored) { }
    }

    private void setOperator(char op) {
        try {
            if (operator != ' ' && !waitingForSecondNumber) {
                evaluate();
            }
            num1 = Double.parseDouble(currentInput);
            operator = op;
            expressionPrefix = trim(num1) + " " + operator;
            waitingForSecondNumber = true;
            justEvaluated = false;
            updateDisplay();
        } catch (NumberFormatException ex) {
            display.setText("Error");
        }
    }

    private void evaluate() {
        if (operator == ' ') return;
        try {
            double num2 = Double.parseDouble(currentInput);
            double result;
            switch (operator) {
                case '+' -> result = engine.sum(num1, num2);
                case '-' -> result = engine.subtraction(num1, num2);
                case '*' -> result = engine.multiply(num1, num2);
                case '/' -> result = engine.divide(num1, num2);
                default  -> { return; }
            }
            String expr = trim(num1) + " " + operator + " " + trim(num2) + " = " + trim(result);
            historyModel.add(0, expr);
            if (historyModel.size() > 50) historyModel.remove(historyModel.size() - 1);
            
            currentInput = trim(result);
            expressionPrefix = "";
            display.setText(currentInput);
            operator = ' ';
            waitingForSecondNumber = false;
            justEvaluated = true;
        } catch (ArithmeticException ex) {
            display.setText(ex.getMessage()); 
            justEvaluated = true;
        } catch (NumberFormatException ex) {
            display.setText("Error");
            justEvaluated = true;
        }
    }

    private void resetAll() {
        display.setText("0");
        currentInput = "0";
        expressionPrefix = "";
        num1 = 0; operator = ' '; waitingForSecondNumber = false; justEvaluated = false;
    }

    private void updateDisplay() {
        if (expressionPrefix.isEmpty()) {
            display.setText(currentInput);
        } else if (waitingForSecondNumber) {
            display.setText(expressionPrefix);
        } else {
            display.setText(expressionPrefix + " " + currentInput);
        }
    }

    private static String trim(double v) {
        if (Double.isInfinite(v) || Double.isNaN(v)) return "Error";
        if (v == Math.rint(v) && Math.abs(v) < 1e15) {
            return String.valueOf((long) v);
        }
        return new BigDecimal(v).stripTrailingZeros().toPlainString();
    }

    private void installKeyBindings() {
        InputMap im = getRootPane().getInputMap(JComponent.WHEN_IN_FOCUSED_WINDOW);
        ActionMap am = getRootPane().getActionMap();

        String[] keys = { "0","1","2","3","4","5","6","7","8","9", "+","-","*","/",".","=","C","BACK_SPACE","ENTER" };
        for (String k : keys) {
            im.put(KeyStroke.getKeyStroke(k), "key_" + k);
            am.put("key_" + k, new AbstractAction() {
                @Override public void actionPerformed(ActionEvent e) {
                    String label = switch (k) {
                        case "BACK_SPACE" -> "⌫";
                        case "ENTER"      -> "=";
                        default           -> k;
                    };
                    handleKey(label);
                }
            });
        }
    }

    public static void main(String[] args) {
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception ignored) { }
        SwingUtilities.invokeLater(() -> new launcher());
    }
}
