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
        setSize(350, 450);
        setLocationRelativeTo(null);
        setResizable(false); // Fixed size window
        setMinimumSize(new Dimension(350, 450));
        setMaximumSize(new Dimension(350, 450));

        // Create display - clearer and more readable
        display = new JTextField();
        display.setFont(new Font("Arial", Font.BOLD, 24));
        display.setHorizontalAlignment(JTextField.RIGHT);
        display.setEditable(false);
        display.setBackground(Color.WHITE);
        display.setBorder(BorderFactory.createLoweredBevelBorder());
        display.setText("0");

        // Create main button panel with proper layout
        JPanel mainPanel = new JPanel(new BorderLayout(5, 5));
        
        // Create number panel (3x4 grid)
        JPanel numberPanel = new JPanel(new GridLayout(4, 3, 5, 5));
        String[] numberButtons = {
            "7", "8", "9",
            "4", "5", "6", 
            "1", "2", "3",
            "0"
        };
        
        for (String text : numberButtons) {
            JButton button = createStyledButton(text, false);
            numberPanel.add(button);
        }
        
        // Create operator panel (right side)
        JPanel operatorPanel = new JPanel(new GridLayout(4, 1, 5, 5));
        String[] operatorButtons = {"/", "*", "-", "+"};
        
        for (String text : operatorButtons) {
            JButton button = createStyledButton(text, false);
            operatorPanel.add(button);
        }
        
        // Create equals button (larger and distinctive)
        JButton equalsButton = createStyledButton("=", true);
        
        // Add panels to main panel
        mainPanel.add(numberPanel, BorderLayout.CENTER);
        mainPanel.add(operatorPanel, BorderLayout.EAST);
        mainPanel.add(equalsButton, BorderLayout.SOUTH);

        // Add components to frame with padding
        setLayout(new BorderLayout(10, 10));
        add(display, BorderLayout.NORTH);
        add(mainPanel, BorderLayout.CENTER);
        
        // Add padding around the main panel
        JPanel paddingPanel = new JPanel(new BorderLayout());
        paddingPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        paddingPanel.add(mainPanel, BorderLayout.CENTER);
        
        // Remove the old add and use padding panel
        remove(mainPanel);
        add(display, BorderLayout.NORTH);
        add(paddingPanel, BorderLayout.CENTER);

        setVisible(true);
    }
    
    private JButton createStyledButton(String text, boolean isEquals) {
        JButton button = new JButton(text);
        button.setFont(new Font("Arial", Font.BOLD, isEquals ? 20 : 16));
        button.addActionListener(this);
        
        // Visual styling
        if (isEquals) {
            // Equals button - larger and distinctive
            button.setPreferredSize(new Dimension(200, 50));
            button.setBackground(new Color(70, 130, 180)); // Steel blue
            button.setForeground(Color.WHITE);
            button.setFocusPainted(false);
        } else if (text.matches("[+\\-*/]")) {
            // Operator buttons - different color
            button.setBackground(new Color(255, 140, 0)); // Dark orange
            button.setForeground(Color.WHITE);
            button.setFocusPainted(false);
        } else {
            // Number buttons - standard color
            button.setBackground(new Color(240, 240, 240)); // Light gray
            button.setForeground(Color.BLACK);
            button.setFocusPainted(false);
        }
        
        // Add visual feedback
        button.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mousePressed(java.awt.event.MouseEvent evt) {
                button.setBackground(button.getBackground().darker());
            }
            public void mouseReleased(java.awt.event.MouseEvent evt) {
                if (isEquals) {
                    button.setBackground(new Color(70, 130, 180));
                } else if (text.matches("[+\\-*/]")) {
                    button.setBackground(new Color(255, 140, 0));
                } else {
                    button.setBackground(new Color(240, 240, 240));
                }
            }
        });
        
        return button;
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
