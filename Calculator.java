import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import javax.swing.*;

public class Calculator extends JFrame implements ActionListener {
    private JTextField display;
    private String currentInput = "";
    private String operator = "";
    private double firstNumber = 0;
    private boolean operatorPressed = false;
    private String displayText = "";

    public Calculator() {
        setTitle("Calculator");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(300, 350);
        setLocationRelativeTo(null);
        setResizable(false);

        // Create display - clearer and more readable
        display = new JTextField();
        display.setFont(new Font("Arial", Font.BOLD, 24));
        display.setHorizontalAlignment(JTextField.RIGHT);
        display.setEditable(false);
        display.setBackground(Color.WHITE);
        display.setBorder(BorderFactory.createLoweredBevelBorder());
        display.setText("0");

        // Create button panel
        JPanel buttonPanel = new JPanel();
        buttonPanel.setLayout(new GridLayout(4, 4, 5, 5));

        // Create buttons - only basic arithmetic operations
        String[] buttonTexts = {
            "7", "8", "9", "/",
            "4", "5", "6", "*",
            "1", "2", "3", "-",
            "0", "=", "+", ""
        };

        for (String text : buttonTexts) {
            JButton button = new JButton(text);
            button.setFont(new Font("Arial", Font.BOLD, 16));
            button.addActionListener(this);
            buttonPanel.add(button);
        }

        // Add components to frame
        setLayout(new BorderLayout());
        add(display, BorderLayout.NORTH);
        add(buttonPanel, BorderLayout.CENTER);

        setVisible(true);
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        String command = e.getActionCommand();

        if (command.matches("[0-9]")) {
            if (operatorPressed) {
                currentInput = "";
                operatorPressed = false;
            }
            currentInput += command;
            updateDisplay();
        } else if (command.matches("[+\\-*/]")) {
            if (!currentInput.isEmpty()) {
                firstNumber = Double.parseDouble(currentInput);
                operator = command;
                operatorPressed = true;
                updateDisplay();
            }
        } else if (command.equals("=")) {
            if (!operator.isEmpty() && !currentInput.isEmpty()) {
                try {
                    double secondNumber = Double.parseDouble(currentInput);
                    double result = calculate(firstNumber, secondNumber, operator);
                    displayResult(result);
                    currentInput = String.valueOf(result);
                    operator = "";
                    operatorPressed = false;
                } catch (ArithmeticException ex) {
                    display.setText("Error: Division by zero");
                    currentInput = "";
                    operator = "";
                    operatorPressed = false;
                }
            }
        }
    }

    private void updateDisplay() {
        if (operatorPressed && !operator.isEmpty()) {
            // Show first number, operator, and current input
            displayText = formatNumber(firstNumber) + " " + operator + " " + currentInput;
        } else {
            // Show only current input
            displayText = currentInput.isEmpty() ? "0" : currentInput;
        }
        display.setText(displayText);
    }
    
    private void displayResult(double result) {
        displayText = formatNumber(result);
        display.setText(displayText);
    }
    
    private String formatNumber(double number) {
        // Check if number is too long (more than 10 digits)
        String numberStr = String.valueOf(number);
        
        // Remove trailing zeros and decimal point if not needed
        if (numberStr.contains(".")) {
            numberStr = numberStr.replaceAll("0+$", "").replaceAll("\\.$", "");
        }
        
        // If number is too long, use exponential notation
        if (numberStr.length() > 10) {
            return String.format("%.6e", number);
        }
        
        return numberStr;
    }

    private double calculate(double first, double second, String op) {
        switch (op) {
            case "+":
                return first + second;
            case "-":
                return first - second;
            case "*":
                return first * second;
            case "/":
                if (second == 0) {
                    throw new ArithmeticException("Division by zero");
                }
                return first / second;
            default:
                return 0;
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new Calculator());
    }
}
