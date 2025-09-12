import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.util.ArrayList;
import java.util.List;
import javax.swing.*;

public class Calculator extends JFrame implements ActionListener {
    private JTextField display;
    private String currentInput = "";
    private String operator = "";
    private double firstNumber = 0;
    private boolean operatorPressed = false;
    private String displayText = "";
    private boolean degreesMode = true; // true for degrees, false for radians
    
    // History functionality
    private List<String> calculationHistory = new ArrayList<>();
    private JPanel historyPanel;
    private JList<String> historyList;
    private boolean historyVisible = false;
    
    // Scientific functions functionality
    private JPanel functionsPanel;
    private JPanel centerPanel;
    private boolean scientificVisible = false;

    public Calculator() {
        setTitle("Calculator");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(500, 600);
        setLocationRelativeTo(null);
        setResizable(false); // Fixed size window
        setMinimumSize(new Dimension(500, 600));
        setMaximumSize(new Dimension(500, 600));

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
        
        // Create toggle buttons panel (top row)
        JPanel togglePanel = new JPanel(new GridLayout(1, 2, 4, 4));
        String[] toggleButtons = {"History", "Scientific"};
        for (String text : toggleButtons) {
            JButton button = createStyledButton(text, false);
            togglePanel.add(button);
        }
        
        // Create clear buttons panel (second row)
        JPanel clearPanel = new JPanel(new GridLayout(1, 3, 4, 4));
        String[] clearButtons = {"C", "CE", "⌫"};
        for (String text : clearButtons) {
            JButton button = createStyledButton(text, false);
            clearPanel.add(button);
        }
        
        // Create number panel (3x3 grid for numbers)
        JPanel numberPanel = new JPanel(new GridLayout(3, 3, 4, 4));
        String[] numberButtons = {
            "1", "2", "3",
            "4", "5", "6",
            "7", "8", "9"
        };
        
        for (String text : numberButtons) {
            JButton button = createStyledButton(text, false);
            numberPanel.add(button);
        }
        
        // Create operator panel (right side)
        JPanel operatorPanel = new JPanel(new GridLayout(4, 1, 4, 4));
        String[] operatorButtons = {"/", "*", "-", "+"};
        
        for (String text : operatorButtons) {
            JButton button = createStyledButton(text, false);
            operatorPanel.add(button);
        }
        
        // Create advanced functions panel (hidden by default)
        functionsPanel = new JPanel(new GridLayout(6, 2, 4, 4));
        String[] functionButtons = {
            "sin", "cos", "tan", "√",
            "log", "ln", "x²", "x³",
            "x^y", "1/x", "π", "e"
        };
        
        for (String text : functionButtons) {
            JButton button = createStyledButton(text, false);
            functionsPanel.add(button);
        }
        
        // Initially hidden
        functionsPanel.setVisible(false);
        
        // Create bottom panel with 0, decimal, and equals
        JPanel bottomPanel = new JPanel(new GridLayout(1, 3, 4, 4));
        JButton zeroButton = createStyledButton("0", false);
        JButton decimalButton = createStyledButton(".", false);
        JButton equalsButton = createStyledButton("=", true);
        bottomPanel.add(zeroButton);
        bottomPanel.add(decimalButton);
        bottomPanel.add(equalsButton);
        
        // Create center panel with numbers (functions added dynamically)
        centerPanel = new JPanel(new BorderLayout(5, 5));
        centerPanel.add(numberPanel, BorderLayout.CENTER);
        
        // Create top panel with toggle and clear buttons
        JPanel topPanel = new JPanel(new BorderLayout(5, 5));
        topPanel.add(togglePanel, BorderLayout.NORTH);
        topPanel.add(clearPanel, BorderLayout.SOUTH);
        
        // Add panels to main panel
        mainPanel.add(topPanel, BorderLayout.NORTH);
        mainPanel.add(centerPanel, BorderLayout.CENTER);
        mainPanel.add(operatorPanel, BorderLayout.WEST);
        mainPanel.add(bottomPanel, BorderLayout.SOUTH);

        // Create history panel (hidden by default)
        createHistoryPanel();
        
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
        
        // Add keyboard support
        setupKeyboardSupport();

        setVisible(true);
    }
    
    private JButton createStyledButton(String text, boolean isEquals) {
        JButton button = new JButton(text);
        button.setFont(new Font("Arial", Font.BOLD, isEquals ? 20 : 16));
        button.addActionListener(this);
        
        // Handle empty buttons (invisible spacers)
        if (text.isEmpty()) {
            button.setVisible(false);
            return button;
        }
        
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
        } else if (text.equals("C") || text.equals("CE") || text.equals("⌫")) {
            // Clear and backspace buttons - red color
            button.setBackground(new Color(220, 20, 60)); // Crimson red
            button.setForeground(Color.WHITE);
            button.setFocusPainted(false);
        } else if (text.equals("History")) {
            // History toggle button - green color
            button.setBackground(new Color(0, 128, 0)); // Green
            button.setForeground(Color.WHITE);
            button.setFocusPainted(false);
        } else if (text.equals("Scientific")) {
            // Scientific toggle button - blue color
            button.setBackground(new Color(0, 0, 128)); // Dark blue
            button.setForeground(Color.WHITE);
            button.setFocusPainted(false);
        } else if (isFunctionButton(text)) {
            // Function buttons - purple color
            button.setBackground(new Color(128, 0, 128)); // Purple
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
                } else if (text.equals("C") || text.equals("CE") || text.equals("⌫")) {
                    button.setBackground(new Color(220, 20, 60));
                } else if (text.equals("History")) {
                    button.setBackground(new Color(0, 128, 0));
                } else if (text.equals("Scientific")) {
                    button.setBackground(new Color(0, 0, 128));
                } else if (isFunctionButton(text)) {
                    button.setBackground(new Color(128, 0, 128));
                } else {
                    button.setBackground(new Color(240, 240, 240));
                }
            }
        });
        
        return button;
    }
    
    private boolean isFunctionButton(String text) {
        return text.equals("sin") || text.equals("cos") || text.equals("tan") || 
               text.equals("√") || text.equals("log") || text.equals("ln") || 
               text.equals("x²") || text.equals("x³") || text.equals("x^y") || 
               text.equals("1/x") || text.equals("π") || text.equals("e");
    }
    
    private void setupKeyboardSupport() {
        // Make the frame focusable to receive key events
        setFocusable(true);
        addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyPressed(java.awt.event.KeyEvent e) {
                int keyCode = e.getKeyCode();
                char keyChar = e.getKeyChar();
                
                // Number keys 0-9
                if (keyChar >= '0' && keyChar <= '9') {
                    handleNumberInput(String.valueOf(keyChar));
                }
                // Decimal point
                else if (keyChar == '.') {
                    handleDecimalInput();
                }
                // Operation keys
                else if (keyChar == '+' || keyChar == '-' || keyChar == '*' || keyChar == '/') {
                    handleOperatorInput(String.valueOf(keyChar));
                }
                // Special keys
                else if (keyCode == java.awt.event.KeyEvent.VK_ENTER || keyCode == java.awt.event.KeyEvent.VK_EQUALS) {
                    handleEquals();
                }
                else if (keyCode == java.awt.event.KeyEvent.VK_ESCAPE) {
                    handleClearAll();
                }
                else if (keyCode == java.awt.event.KeyEvent.VK_BACK_SPACE) {
                    handleBackspace();
                }
                else if (keyCode == java.awt.event.KeyEvent.VK_DELETE) {
                    handleClearEntry();
                }
            }
        });
    }
    
    private void handleNumberInput(String number) {
        if (operatorPressed) {
            currentInput = "";
            operatorPressed = false;
        }
        currentInput += number;
        // Show full expression when typing second number
        if (!operator.isEmpty()) {
            displayText = formatNumber(firstNumber) + " " + operator + " " + currentInput;
            display.setText(displayText);
        } else {
            updateDisplay();
        }
    }
    
    private void handleDecimalInput() {
        if (operatorPressed) {
            currentInput = "";
            operatorPressed = false;
        }
        // Only add decimal point if current input doesn't already contain one
        if (!currentInput.contains(".")) {
            currentInput += ".";
            // Show full expression when typing second number
            if (!operator.isEmpty()) {
                displayText = formatNumber(firstNumber) + " " + operator + " " + currentInput;
                display.setText(displayText);
            } else {
                updateDisplay();
            }
        }
    }
    
    private void handleOperatorInput(String op) {
        if (!currentInput.isEmpty()) {
            firstNumber = Double.parseDouble(currentInput);
            operator = op;
            operatorPressed = true;
            updateDisplay();
        }
    }
    
    private void handleEquals() {
        if (!operator.isEmpty() && !currentInput.isEmpty()) {
            try {
                double secondNumber = Double.parseDouble(currentInput);
                double result = calculate(firstNumber, secondNumber, operator);
                
                // Create history entry
                String historyEntry = formatNumber(firstNumber) + " " + operator + " " + formatNumber(secondNumber) + " = " + formatNumber(result);
                addToHistory(historyEntry);
                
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
    
    private void handleClearAll() {
        currentInput = "";
        firstNumber = 0;
        operator = "";
        operatorPressed = false;
        display.setText("0");
    }
    
    private void handleClearEntry() {
        currentInput = "";
        display.setText("0");
    }
    
    private void handleBackspace() {
        if (!currentInput.isEmpty()) {
            currentInput = currentInput.substring(0, currentInput.length() - 1);
            if (currentInput.isEmpty()) {
                display.setText("0");
            } else {
                updateDisplay();
            }
        }
    }
    
    private void handleFunction(String function) {
        if (function.equals("x^y")) {
            // Special handling for power function - set operator
            if (!currentInput.isEmpty()) {
                firstNumber = Double.parseDouble(currentInput);
                operator = "^";
                operatorPressed = true;
                updateDisplay();
            }
        } else if (!currentInput.isEmpty()) {
            try {
                double inputValue = Double.parseDouble(currentInput);
                double result = calculateFunction(function, inputValue);
                
                // Create history entry for function
                String historyEntry = function + "(" + formatNumber(inputValue) + ") = " + formatNumber(result);
                addToHistory(historyEntry);
                
                displayResult(result);
                currentInput = String.valueOf(result);
                operator = "";
                operatorPressed = false;
            } catch (ArithmeticException ex) {
                display.setText("Error: " + ex.getMessage());
                currentInput = "";
                operator = "";
                operatorPressed = false;
            }
        } else if (function.equals("π")) {
            currentInput = String.valueOf(Math.PI);
            display.setText(currentInput);
        } else if (function.equals("e")) {
            currentInput = String.valueOf(Math.E);
            display.setText(currentInput);
        }
    }
    
    private double calculateFunction(String function, double value) {
        switch (function) {
            case "sin":
                return Math.sin(degreesMode ? Math.toRadians(value) : value);
            case "cos":
                return Math.cos(degreesMode ? Math.toRadians(value) : value);
            case "tan":
                return Math.tan(degreesMode ? Math.toRadians(value) : value);
            case "√":
                if (value < 0) throw new ArithmeticException("Square root of negative number");
                return Math.sqrt(value);
            case "log":
                if (value <= 0) throw new ArithmeticException("Logarithm of non-positive number");
                return Math.log10(value);
            case "ln":
                if (value <= 0) throw new ArithmeticException("Natural log of non-positive number");
                return Math.log(value);
            case "x²":
                return value * value;
            case "x³":
                return value * value * value;
            case "1/x":
                if (value == 0) throw new ArithmeticException("Division by zero");
                return 1.0 / value;
            default:
                return value;
        }
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        String command = e.getActionCommand();

        if (command.matches("[0-9]")) {
            handleNumberInput(command);
        } else if (command.equals(".")) {
            handleDecimalInput();
        } else if (command.matches("[+\\-*/^]")) {
            handleOperatorInput(command);
        } else if (command.equals("=")) {
            handleEquals();
        } else if (command.equals("C")) {
            handleClearAll();
        } else if (command.equals("CE")) {
            handleClearEntry();
        } else if (command.equals("⌫")) {
            handleBackspace();
        } else if (command.equals("History")) {
            toggleHistory();
        } else if (command.equals("Scientific")) {
            toggleScientific();
        } else if (isFunctionButton(command)) {
            handleFunction(command);
        }
    }

    private void updateDisplay() {
        if (operatorPressed && !operator.isEmpty()) {
            // Show first number and operator, but not current input yet
            displayText = formatNumber(firstNumber) + " " + operator;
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
        
        // For decimal numbers, ensure at least 6 decimal places precision
        if (numberStr.contains(".")) {
            // Use DecimalFormat to ensure proper decimal precision
            java.text.DecimalFormat df = new java.text.DecimalFormat("#.######");
            numberStr = df.format(number);
            
            // Remove trailing zeros but keep at least one decimal place if it's a decimal number
            if (numberStr.contains(".")) {
                numberStr = numberStr.replaceAll("0+$", "");
                if (numberStr.endsWith(".")) {
                    numberStr = numberStr.substring(0, numberStr.length() - 1);
                }
            }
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
            case "^":
                return Math.pow(first, second);
            default:
                return 0;
        }
    }

    private void createHistoryPanel() {
        historyPanel = new JPanel(new BorderLayout());
        historyPanel.setBorder(BorderFactory.createTitledBorder("Calculation History"));
        
        // Create history list
        historyList = new JList<>();
        historyList.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        historyList.addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                String selectedItem = historyList.getSelectedValue();
                if (selectedItem != null) {
                    restoreFromHistory(selectedItem);
                }
            }
        });
        
        JScrollPane scrollPane = new JScrollPane(historyList);
        scrollPane.setPreferredSize(new Dimension(200, 300));
        
        // Create clear history button
        JButton clearHistoryButton = new JButton("Clear History");
        clearHistoryButton.addActionListener(e -> clearHistory());
        
        historyPanel.add(scrollPane, BorderLayout.CENTER);
        historyPanel.add(clearHistoryButton, BorderLayout.SOUTH);
        
        // Initially hidden
        historyPanel.setVisible(false);
    }
    
    private void toggleHistory() {
        historyVisible = !historyVisible;
        historyPanel.setVisible(historyVisible);
        
        if (historyVisible) {
            // Add history panel to the right side
            add(historyPanel, BorderLayout.EAST);
            setSize(700, 600); // Make window wider
        } else {
            // Remove history panel
            remove(historyPanel);
            setSize(500, 600); // Make window normal size
        }
        revalidate();
        repaint();
    }
    
    private void toggleScientific() {
        scientificVisible = !scientificVisible;
        functionsPanel.setVisible(scientificVisible);
        
        if (scientificVisible) {
            // Add functions panel to the right of numbers
            centerPanel.add(functionsPanel, BorderLayout.EAST);
            setSize(650, 600); // Make window wider for scientific functions
        } else {
            // Remove functions panel
            centerPanel.remove(functionsPanel);
            setSize(500, 600); // Make window normal size
        }
        revalidate();
        repaint();
    }
    
    private void addToHistory(String calculation) {
        calculationHistory.add(0, calculation); // Add to beginning
        
        // Keep only last 20 calculations
        if (calculationHistory.size() > 20) {
            calculationHistory.remove(calculationHistory.size() - 1);
        }
        
        // Update history list
        if (historyList != null) {
            historyList.setListData(calculationHistory.toArray(new String[0]));
        }
    }
    
    private void clearHistory() {
        calculationHistory.clear();
        if (historyList != null) {
            historyList.setListData(new String[0]);
        }
    }
    
    private void restoreFromHistory(String historyItem) {
        // Extract the result from history item (format: "5 + 3 = 8")
        if (historyItem.contains(" = ")) {
            String result = historyItem.substring(historyItem.lastIndexOf(" = ") + 3);
            currentInput = result;
            display.setText(result);
            operator = "";
            operatorPressed = false;
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new Calculator());
    }
}
