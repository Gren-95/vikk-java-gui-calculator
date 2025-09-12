import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.KeyAdapter;
import java.awt.event.KeyEvent;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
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
    
    // Graphing functionality
    private JPanel graphPanel;
    private JTextField functionInput;
    private JList<String> functionList;
    private GraphCanvas graphCanvas;
    private List<String> plottedFunctions = new ArrayList<>();
    private boolean graphVisible = false;
    private double xMin = -10, xMax = 10, yMin = -10, yMax = 10;
    
    // Right panel container for multiple panels
    private JPanel rightPanelContainer;
    
    // Programmer mode functionality
    private JPanel programmerPanel;
    private JButton[] modeButtons;
    private JLabel[] numberSystemLabels;
    private JTextField[] numberSystemFields;
    private JButton[] bitwiseButtons;
    private JComboBox<String> bitSizeCombo;
    private JPanel bitDisplayPanel;
    private JLabel[] bitLabels;
    private String currentMode = "DEC";
    private int bitSize = 32;
    private boolean programmerVisible = false;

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
        JPanel togglePanel = new JPanel(new GridLayout(1, 4, 4, 4));
        String[] toggleButtons = {"History", "Scientific", "Graph", "Programmer"};
        for (String text : toggleButtons) {
            JButton button = new JButton(text);
            button.setFont(new Font("Arial", Font.BOLD, 16));
            
            if (text.equals("History")) {
                button.setBackground(new Color(34, 139, 34)); // Forest green
                button.setForeground(Color.WHITE);
                button.addActionListener(e -> toggleHistory());
            } else if (text.equals("Scientific")) {
                button.setBackground(new Color(128, 0, 128)); // Purple
                button.setForeground(Color.WHITE);
                button.addActionListener(e -> toggleScientific());
            } else if (text.equals("Graph")) {
                button.setBackground(new Color(128, 0, 128)); // Purple
                button.setForeground(Color.WHITE);
                button.addActionListener(e -> toggleGraph());
            } else if (text.equals("Programmer")) {
                button.setBackground(new Color(255, 140, 0)); // Dark orange
                button.setForeground(Color.WHITE);
                button.addActionListener(e -> toggleProgrammer());
            }
            
            // Add visual feedback
            button.addMouseListener(new MouseAdapter() {
                @Override
                public void mousePressed(MouseEvent e) {
                    button.setBackground(button.getBackground().darker());
                }
                @Override
                public void mouseReleased(MouseEvent e) {
                    button.setBackground(button.getBackground().brighter());
                }
            });
            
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

        // Create right panel container
        rightPanelContainer = new JPanel(new BorderLayout());
        
        // Create history panel (hidden by default)
        createHistoryPanel();
        
        // Create graph panel (hidden by default)
        createGraphPanel();
        
        // Create programmer panel (hidden by default)
        createProgrammerPanel();
        
        // Add components to frame with padding
        setLayout(new BorderLayout(10, 10));
        add(display, BorderLayout.NORTH);
        add(mainPanel, BorderLayout.CENTER);
        add(rightPanelContainer, BorderLayout.EAST);
        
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
        } else if (text.equals("Graph")) {
            // Graph toggle button - purple color
            button.setBackground(new Color(128, 0, 128)); // Purple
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
                } else if (text.equals("Graph")) {
                    button.setBackground(new Color(128, 0, 128));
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
        } else if (command.equals("Graph")) {
            toggleGraph();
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
        
        // Update right panel container
        updateRightPanelContainer();
        
        // Adjust window size based on what panels are visible
        updateWindowSize();
        revalidate();
        repaint();
    }
    
    private void toggleScientific() {
        scientificVisible = !scientificVisible;
        functionsPanel.setVisible(scientificVisible);
        
        // Ensure functions panel is removed from any parent first
        if (functionsPanel.getParent() != null) {
            functionsPanel.getParent().remove(functionsPanel);
        }
        
        if (scientificVisible) {
            // Add functions panel to the right of numbers
            centerPanel.add(functionsPanel, BorderLayout.EAST);
        }
        
        // Adjust window size based on what panels are visible
        updateWindowSize();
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

    private void createGraphPanel() {
        graphPanel = new JPanel(new BorderLayout());
        graphPanel.setBorder(BorderFactory.createTitledBorder("Function Graphing"));
        
        // Create function input panel
        JPanel inputPanel = new JPanel(new BorderLayout(5, 5));
        functionInput = new JTextField();
        functionInput.setFont(new Font("Arial", Font.PLAIN, 12));
        functionInput.setText("x^2");
        
        JButton plotButton = new JButton("Plot");
        plotButton.addActionListener(e -> plotFunction());
        
        JButton clearGraphButton = new JButton("Clear");
        clearGraphButton.addActionListener(e -> clearGraph());
        
        inputPanel.add(new JLabel("Function: y = "), BorderLayout.WEST);
        inputPanel.add(functionInput, BorderLayout.CENTER);
        inputPanel.add(plotButton, BorderLayout.EAST);
        inputPanel.add(clearGraphButton, BorderLayout.SOUTH);
        
        // Create function list
        functionList = new JList<>();
        functionList.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        JScrollPane functionScrollPane = new JScrollPane(functionList);
        functionScrollPane.setPreferredSize(new Dimension(200, 150));
        
        // Create graph canvas
        graphCanvas = new GraphCanvas();
        graphCanvas.setPreferredSize(new Dimension(400, 300));
        
        // Create control panel
        JPanel controlPanel = new JPanel(new GridLayout(2, 3, 5, 5));
        
        JButton zoomInButton = new JButton("Zoom In");
        zoomInButton.addActionListener(e -> zoomIn());
        
        JButton zoomOutButton = new JButton("Zoom Out");
        zoomOutButton.addActionListener(e -> zoomOut());
        
        JButton resetViewButton = new JButton("Reset View");
        resetViewButton.addActionListener(e -> resetView());
        
        JButton exportButton = new JButton("Export PNG");
        exportButton.addActionListener(e -> exportGraph());
        
        JButton xRangeButton = new JButton("x: -20 to 20");
        xRangeButton.addActionListener(e -> setXRange());
        
        JButton yRangeButton = new JButton("y: -20 to 20");
        yRangeButton.addActionListener(e -> setYRange());
        
        controlPanel.add(zoomInButton);
        controlPanel.add(zoomOutButton);
        controlPanel.add(resetViewButton);
        controlPanel.add(exportButton);
        controlPanel.add(xRangeButton);
        controlPanel.add(yRangeButton);
        
        // Add components to graph panel
        graphPanel.add(inputPanel, BorderLayout.NORTH);
        graphPanel.add(functionScrollPane, BorderLayout.WEST);
        graphPanel.add(graphCanvas, BorderLayout.CENTER);
        graphPanel.add(controlPanel, BorderLayout.SOUTH);
        
        // Initially hidden
        graphPanel.setVisible(false);
    }
    
    private void createProgrammerPanel() {
        programmerPanel = new JPanel(new BorderLayout(5, 5));
        programmerPanel.setPreferredSize(new Dimension(300, 600));
        programmerPanel.setBorder(BorderFactory.createTitledBorder("Programmer Mode"));
        
        // Mode selection buttons
        JPanel modePanel = new JPanel(new GridLayout(1, 4, 2, 2));
        String[] modes = {"DEC", "HEX", "BIN", "OCT"};
        modeButtons = new JButton[4];
        
        for (int i = 0; i < modes.length; i++) {
            final int index = i;
            final String mode = modes[i];
            modeButtons[i] = new JButton(mode);
            modeButtons[i].setFont(new Font("Arial", Font.BOLD, 12));
            modeButtons[i].setBackground(Color.LIGHT_GRAY);
            modeButtons[i].setForeground(Color.BLACK);
            modeButtons[i].addActionListener(e -> setMode(mode));
            modePanel.add(modeButtons[i]);
        }
        
        // Set DEC as default selected
        modeButtons[0].setBackground(new Color(0, 100, 200));
        modeButtons[0].setForeground(Color.WHITE);
        
        // Number system display fields
        JPanel numberSystemPanel = new JPanel(new GridLayout(4, 2, 5, 5));
        String[] systems = {"DEC", "HEX", "BIN", "OCT"};
        numberSystemLabels = new JLabel[4];
        numberSystemFields = new JTextField[4];
        
        for (int i = 0; i < systems.length; i++) {
            numberSystemLabels[i] = new JLabel(systems[i] + ":");
            numberSystemLabels[i].setFont(new Font("Arial", Font.BOLD, 12));
            numberSystemFields[i] = new JTextField();
            numberSystemFields[i].setFont(new Font("Arial", Font.PLAIN, 12));
            numberSystemFields[i].setEditable(false);
            numberSystemFields[i].setBackground(Color.WHITE);
            
            numberSystemPanel.add(numberSystemLabels[i]);
            numberSystemPanel.add(numberSystemFields[i]);
        }
        
        // Bit size selection
        JPanel bitSizePanel = new JPanel(new FlowLayout());
        bitSizePanel.add(new JLabel("Bit Size:"));
        bitSizeCombo = new JComboBox<>(new String[]{"8", "16", "32", "64"});
        bitSizeCombo.setSelectedItem("32");
        bitSizeCombo.addActionListener(e -> {
            bitSize = Integer.parseInt((String) bitSizeCombo.getSelectedItem());
            updateBitDisplayLayout();
            updateNumberSystemDisplay();
        });
        bitSizePanel.add(bitSizeCombo);
        
        // Bitwise operations
        JPanel bitwisePanel = new JPanel(new GridLayout(3, 2, 3, 3));
        String[] bitwiseOps = {"AND", "OR", "XOR", "NOT", "<<", ">>"};
        bitwiseButtons = new JButton[6];
        
        for (int i = 0; i < bitwiseOps.length; i++) {
            final String operation = bitwiseOps[i];
            bitwiseButtons[i] = new JButton(operation);
            bitwiseButtons[i].setFont(new Font("Arial", Font.BOLD, 11));
            bitwiseButtons[i].setBackground(new Color(70, 130, 180));
            bitwiseButtons[i].setForeground(Color.WHITE);
            bitwiseButtons[i].addActionListener(e -> handleBitwiseOperation(operation));
            bitwisePanel.add(bitwiseButtons[i]);
        }
        
        // Bit display panel - dynamic layout based on bit size
        bitDisplayPanel = new JPanel();
        bitDisplayPanel.setBorder(BorderFactory.createTitledBorder("Bit Display"));
        bitLabels = new JLabel[64]; // Maximum 64 bits
        
        for (int i = 0; i < 64; i++) {
            bitLabels[i] = new JLabel("0");
            bitLabels[i].setFont(new Font("Courier", Font.BOLD, 9));
            bitLabels[i].setHorizontalAlignment(JLabel.CENTER);
            bitLabels[i].setBorder(BorderFactory.createLineBorder(Color.GRAY));
            bitLabels[i].setBackground(Color.WHITE);
            bitLabels[i].setOpaque(true);
            bitLabels[i].setPreferredSize(new Dimension(20, 20));
        }
        
        updateBitDisplayLayout();
        
        // Programmer-specific number input
        JPanel inputPanel = new JPanel(new BorderLayout());
        JLabel inputLabel = new JLabel("Input (A-F for HEX):");
        JTextField programmerInput = new JTextField();
        programmerInput.setFont(new Font("Arial", Font.PLAIN, 14));
        programmerInput.setFocusable(true);
        programmerInput.addActionListener(e -> {
            String input = programmerInput.getText().trim();
            if (!input.isEmpty()) {
                handleProgrammerInput(input);
                programmerInput.setText("");
            }
        });
        
        // Add keyboard support for programmer input
        programmerInput.addKeyListener(new KeyAdapter() {
            @Override
            public void keyPressed(KeyEvent e) {
                if (e.getKeyCode() == KeyEvent.VK_ENTER) {
                    String input = programmerInput.getText().trim();
                    if (!input.isEmpty()) {
                        handleProgrammerInput(input);
                        programmerInput.setText("");
                    }
                }
            }
        });
        
        inputPanel.add(inputLabel, BorderLayout.NORTH);
        inputPanel.add(programmerInput, BorderLayout.CENTER);
        
        // Create main content panel
        JPanel contentPanel = new JPanel(new BorderLayout(5, 5));
        contentPanel.add(numberSystemPanel, BorderLayout.NORTH);
        contentPanel.add(bitSizePanel, BorderLayout.CENTER);
        
        // Create operations and bit display panel
        JPanel bottomPanel = new JPanel(new BorderLayout(5, 5));
        bottomPanel.add(bitwisePanel, BorderLayout.NORTH);
        bottomPanel.add(bitDisplayPanel, BorderLayout.CENTER);
        bottomPanel.add(inputPanel, BorderLayout.SOUTH);
        
        // Add all components to programmer panel
        programmerPanel.add(modePanel, BorderLayout.NORTH);
        programmerPanel.add(contentPanel, BorderLayout.CENTER);
        programmerPanel.add(bottomPanel, BorderLayout.SOUTH);
        
        // Initially hidden
        programmerPanel.setVisible(false);
    }
    
    private void toggleGraph() {
        graphVisible = !graphVisible;
        graphPanel.setVisible(graphVisible);
        
        // Update right panel container
        updateRightPanelContainer();
        
        // Adjust window size based on what panels are visible
        updateWindowSize();
        revalidate();
        repaint();
    }
    
    private void toggleProgrammer() {
        programmerVisible = !programmerVisible;
        programmerPanel.setVisible(programmerVisible);
        
        // Update right panel container
        updateRightPanelContainer();
        
        // Adjust window size based on what panels are visible
        updateWindowSize();
        revalidate();
        repaint();
    }
    
    private void focusProgrammerInput(Component[] components) {
        for (Component comp : components) {
            if (comp instanceof JTextField) {
                comp.requestFocus();
                return;
            } else if (comp instanceof Container) {
                focusProgrammerInput(((Container) comp).getComponents());
            }
        }
    }
    
    private void plotFunction() {
        String function = functionInput.getText().trim();
        if (!function.isEmpty()) {
            plottedFunctions.add(function);
            functionList.setListData(plottedFunctions.toArray(new String[0]));
            // Repaint graph canvas
            repaint();
        }
    }
    
    private void clearGraph() {
        plottedFunctions.clear();
        functionList.setListData(new String[0]);
        repaint();
    }
    
    private void zoomIn() {
        double centerX = (xMin + xMax) / 2;
        double centerY = (yMin + yMax) / 2;
        double rangeX = (xMax - xMin) * 0.5;
        double rangeY = (yMax - yMin) * 0.5;
        
        xMin = centerX - rangeX;
        xMax = centerX + rangeX;
        yMin = centerY - rangeY;
        yMax = centerY + rangeY;
        
        repaint();
    }
    
    private void zoomOut() {
        double centerX = (xMin + xMax) / 2;
        double centerY = (yMin + yMax) / 2;
        double rangeX = (xMax - xMin) * 2;
        double rangeY = (yMax - yMin) * 2;
        
        xMin = centerX - rangeX;
        xMax = centerX + rangeX;
        yMin = centerY - rangeY;
        yMax = centerY + rangeY;
        
        repaint();
    }
    
    private void resetView() {
        xMin = -10;
        xMax = 10;
        yMin = -10;
        yMax = 10;
        repaint();
    }
    
    private void exportGraph() {
        // Create a dialog to save the graph as PNG
        JFileChooser fileChooser = new JFileChooser();
        fileChooser.setDialogTitle("Export Graph as PNG");
        fileChooser.setSelectedFile(new java.io.File("graph.png"));
        
        int result = fileChooser.showSaveDialog(this);
        if (result == JFileChooser.APPROVE_OPTION) {
            try {
                java.awt.image.BufferedImage image = new java.awt.image.BufferedImage(
                    graphCanvas.getWidth(), graphCanvas.getHeight(), java.awt.image.BufferedImage.TYPE_INT_RGB);
                Graphics2D g2d = image.createGraphics();
                graphCanvas.paint(g2d);
                g2d.dispose();
                
                javax.imageio.ImageIO.write(image, "PNG", fileChooser.getSelectedFile());
                JOptionPane.showMessageDialog(this, "Graph exported successfully!", 
                    "Export Complete", JOptionPane.INFORMATION_MESSAGE);
            } catch (Exception e) {
                JOptionPane.showMessageDialog(this, "Error exporting graph: " + e.getMessage(), 
                    "Export Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }
    
    private void setXRange() {
        String input = JOptionPane.showInputDialog(this, "Enter X range (min,max):", 
            xMin + "," + xMax);
        if (input != null && !input.trim().isEmpty()) {
            try {
                String[] parts = input.split(",");
                if (parts.length == 2) {
                    xMin = Double.parseDouble(parts[0].trim());
                    xMax = Double.parseDouble(parts[1].trim());
                    repaint();
                }
            } catch (NumberFormatException e) {
                JOptionPane.showMessageDialog(this, "Invalid number format", 
                    "Input Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }
    
    private void setYRange() {
        String input = JOptionPane.showInputDialog(this, "Enter Y range (min,max):", 
            yMin + "," + yMax);
        if (input != null && !input.trim().isEmpty()) {
            try {
                String[] parts = input.split(",");
                if (parts.length == 2) {
                    yMin = Double.parseDouble(parts[0].trim());
                    yMax = Double.parseDouble(parts[1].trim());
                    repaint();
                }
            } catch (NumberFormatException e) {
                JOptionPane.showMessageDialog(this, "Invalid number format", 
                    "Input Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }
    
    private void updateRightPanelContainer() {
        // Clear the right panel container completely
        rightPanelContainer.removeAll();
        
        // Ensure all panels are removed from their current parents first
        if (historyPanel.getParent() != null) {
            historyPanel.getParent().remove(historyPanel);
        }
        if (graphPanel.getParent() != null) {
            graphPanel.getParent().remove(graphPanel);
        }
        if (programmerPanel.getParent() != null) {
            programmerPanel.getParent().remove(programmerPanel);
        }
        
        // Count visible panels
        int visiblePanels = 0;
        if (historyVisible) visiblePanels++;
        if (graphVisible) visiblePanels++;
        if (programmerVisible) visiblePanels++;
        
        if (visiblePanels == 0) {
            // No panels visible - add empty panel
            JPanel emptyPanel = new JPanel();
            emptyPanel.setPreferredSize(new Dimension(0, 0));
            rightPanelContainer.add(emptyPanel, BorderLayout.CENTER);
        } else if (visiblePanels == 1) {
            // Single panel - use CENTER
            if (historyVisible) {
                rightPanelContainer.add(historyPanel, BorderLayout.CENTER);
            } else if (graphVisible) {
                rightPanelContainer.add(graphPanel, BorderLayout.CENTER);
            } else if (programmerVisible) {
                rightPanelContainer.add(programmerPanel, BorderLayout.CENTER);
            }
        } else {
            // Multiple panels - use horizontal layout
            JPanel multiPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 5, 5));
            if (historyVisible) {
                multiPanel.add(historyPanel);
            }
            if (graphVisible) {
                multiPanel.add(graphPanel);
            }
            if (programmerVisible) {
                multiPanel.add(programmerPanel);
            }
            rightPanelContainer.add(multiPanel, BorderLayout.CENTER);
        }
        
        // Force layout update
        rightPanelContainer.revalidate();
        rightPanelContainer.repaint();
    }
    
    private void updateWindowSize() {
        int width = 500; // Base width
        int height = 600;
        
        // Add width for each visible panel
        if (scientificVisible) {
            width += 150; // Scientific functions panel
        }
        if (historyVisible) {
            width += 200; // History panel
        }
        if (graphVisible) {
            width += 400; // Graph panel
        }
        if (programmerVisible) {
            width += 300; // Programmer panel
        }
        
        setSize(width, height);
    }
    
    private void setMode(String mode) {
        currentMode = mode;
        
        // Update button colors
        for (int i = 0; i < modeButtons.length; i++) {
            if (modeButtons[i].getText().equals(mode)) {
                modeButtons[i].setBackground(new Color(0, 100, 200));
                modeButtons[i].setForeground(Color.WHITE);
            } else {
                modeButtons[i].setBackground(Color.LIGHT_GRAY);
                modeButtons[i].setForeground(Color.BLACK);
            }
        }
        
        updateNumberSystemDisplay();
    }
    
    private void handleProgrammerInput(String input) {
        try {
            long value = 0;
            
            switch (currentMode) {
                case "DEC":
                    value = Long.parseLong(input);
                    break;
                case "HEX":
                    value = Long.parseLong(input, 16);
                    break;
                case "BIN":
                    value = Long.parseLong(input, 2);
                    break;
                case "OCT":
                    value = Long.parseLong(input, 8);
                    break;
            }
            
            // Apply bit size limitation
            long maxValue = (1L << bitSize) - 1;
            if (value > maxValue) {
                value = value & maxValue; // Truncate to bit size
            }
            
            updateNumberSystemDisplay(value);
            
        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(this, "Invalid input for " + currentMode + " mode", 
                "Input Error", JOptionPane.ERROR_MESSAGE);
        }
    }
    
    private void updateNumberSystemDisplay() {
        updateNumberSystemDisplay(0);
    }
    
    private void updateNumberSystemDisplay(long value) {
        // Update all number system fields
        numberSystemFields[0].setText(String.valueOf(value)); // DEC
        numberSystemFields[1].setText(Long.toHexString(value).toUpperCase()); // HEX
        numberSystemFields[2].setText(Long.toBinaryString(value)); // BIN
        numberSystemFields[3].setText(Long.toOctalString(value)); // OCT
        
        // Update bit display
        updateBitDisplay(value);
    }
    
    private void updateBitDisplayLayout() {
        bitDisplayPanel.removeAll();
        
        // Calculate grid layout based on bit size
        int cols = Math.min(bitSize, 16); // Max 16 bits per row
        int rows = (bitSize + cols - 1) / cols; // Ceiling division
        
        bitDisplayPanel.setLayout(new GridLayout(rows, cols, 2, 2));
        
        // Add only the relevant bit labels
        for (int i = 0; i < bitSize; i++) {
            bitLabels[i].setVisible(true);
            bitDisplayPanel.add(bitLabels[i]);
        }
        
        // Hide unused bit labels
        for (int i = bitSize; i < 64; i++) {
            bitLabels[i].setVisible(false);
        }
        
        bitDisplayPanel.revalidate();
        bitDisplayPanel.repaint();
    }
    
    private void updateBitDisplay(long value) {
        // Clear all bits first
        for (int i = 0; i < 64; i++) {
            bitLabels[i].setText("0");
            bitLabels[i].setBackground(Color.WHITE);
        }
        
        // Show only the relevant bits based on bit size
        for (int i = 0; i < bitSize; i++) {
            boolean bit = ((value >> (bitSize - 1 - i)) & 1) == 1;
            bitLabels[i].setText(bit ? "1" : "0");
            bitLabels[i].setBackground(bit ? Color.YELLOW : Color.WHITE);
        }
    }
    
    private void handleBitwiseOperation(String operation) {
        try {
            long value1 = getCurrentValue();
            long value2 = 0;
            
            if (operation.equals("NOT")) {
                long result = ~value1;
                // Apply bit size mask
                long mask = (1L << bitSize) - 1;
                result = result & mask;
                updateNumberSystemDisplay(result);
            } else {
                // For binary operations, we need a second value
                String input = JOptionPane.showInputDialog(this, 
                    "Enter second value for " + operation + " operation:");
                if (input != null && !input.trim().isEmpty()) {
                    value2 = parseValue(input);
                    long result = 0;
                    
                    switch (operation) {
                        case "AND":
                            result = value1 & value2;
                            break;
                        case "OR":
                            result = value1 | value2;
                            break;
                        case "XOR":
                            result = value1 ^ value2;
                            break;
                        case "<<":
                            result = value1 << value2;
                            break;
                        case ">>":
                            result = value1 >> value2;
                            break;
                    }
                    
                    // Apply bit size mask
                    long mask = (1L << bitSize) - 1;
                    result = result & mask;
                    updateNumberSystemDisplay(result);
                }
            }
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Error in bitwise operation: " + e.getMessage(), 
                "Operation Error", JOptionPane.ERROR_MESSAGE);
        }
    }
    
    private long getCurrentValue() {
        try {
            return Long.parseLong(numberSystemFields[0].getText());
        } catch (NumberFormatException e) {
            return 0;
        }
    }
    
    private long parseValue(String input) {
        switch (currentMode) {
            case "DEC":
                return Long.parseLong(input);
            case "HEX":
                return Long.parseLong(input, 16);
            case "BIN":
                return Long.parseLong(input, 2);
            case "OCT":
                return Long.parseLong(input, 8);
            default:
                return Long.parseLong(input);
        }
    }
    
    // Inner class for graph canvas
    private class GraphCanvas extends JPanel {
        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            Graphics2D g2d = (Graphics2D) g;
            g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            
            int width = getWidth();
            int height = getHeight();
            
            // Draw grid
            g2d.setColor(Color.LIGHT_GRAY);
            for (int i = 0; i < width; i += 20) {
                g2d.drawLine(i, 0, i, height);
            }
            for (int i = 0; i < height; i += 20) {
                g2d.drawLine(0, i, width, i);
            }
            
            // Draw axes
            g2d.setColor(Color.BLACK);
            g2d.setStroke(new BasicStroke(2));
            int centerX = width / 2;
            int centerY = height / 2;
            g2d.drawLine(0, centerY, width, centerY); // X-axis
            g2d.drawLine(centerX, 0, centerX, height); // Y-axis
            
            // Draw axis labels
            g2d.setFont(new Font("Arial", Font.PLAIN, 10));
            g2d.drawString("0", centerX + 2, centerY - 2);
            g2d.drawString("X", width - 10, centerY - 2);
            g2d.drawString("Y", centerX + 2, 15);
            
            // Plot functions
            g2d.setColor(Color.RED);
            g2d.setStroke(new BasicStroke(2));
            for (String function : plottedFunctions) {
                plotFunction(g2d, function, width, height, centerX, centerY);
            }
        }
        
        private void plotFunction(Graphics2D g2d, String function, int width, int height, int centerX, int centerY) {
            double scaleX = width / (xMax - xMin);
            double scaleY = height / (yMax - yMin);
            
            int prevX = -1, prevY = -1;
            
            for (int screenX = 0; screenX < width; screenX++) {
                // Convert screen X to mathematical X
                double mathX = xMin + (screenX / scaleX);
                double mathY = evaluateFunction(function, mathX);
                
                if (!Double.isNaN(mathY) && !Double.isInfinite(mathY)) {
                    // Convert mathematical Y to screen Y
                    // For y = x, when mathX = 0, mathY = 0, screenY should be centerY
                    // When mathX = xMin, mathY = xMin, screenY should be at bottom
                    // When mathX = xMax, mathY = xMax, screenY should be at top
                    int screenY = (int) (centerY - (mathY * scaleY));
                    
                    if (screenY >= 0 && screenY < height) {
                        if (prevX != -1 && prevY != -1) {
                            g2d.drawLine(prevX, prevY, screenX, screenY);
                        }
                        prevX = screenX;
                        prevY = screenY;
                    } else {
                        prevX = -1;
                        prevY = -1;
                    }
                } else {
                    prevX = -1;
                    prevY = -1;
                }
            }
        }
        
        private double evaluateFunction(String function, double x) {
            try {
                // Handle simple cases first
                if (function.trim().equals("x")) {
                    return x;
                }
                
                // Handle basic functions
                if (function.contains("sin(")) {
                    String arg = function.substring(function.indexOf("(") + 1, function.lastIndexOf(")"));
                    if (arg.equals("x")) {
                        return Math.sin(x);
                    }
                }
                if (function.contains("cos(")) {
                    String arg = function.substring(function.indexOf("(") + 1, function.lastIndexOf(")"));
                    if (arg.equals("x")) {
                        return Math.cos(x);
                    }
                }
                if (function.contains("tan(")) {
                    String arg = function.substring(function.indexOf("(") + 1, function.lastIndexOf(")"));
                    if (arg.equals("x")) {
                        return Math.tan(x);
                    }
                }
                if (function.contains("sqrt(")) {
                    String arg = function.substring(function.indexOf("(") + 1, function.lastIndexOf(")"));
                    if (arg.equals("x")) {
                        return Math.sqrt(x);
                    }
                }
                if (function.contains("log(")) {
                    String arg = function.substring(function.indexOf("(") + 1, function.lastIndexOf(")"));
                    if (arg.equals("x")) {
                        return Math.log10(x);
                    }
                }
                if (function.contains("ln(")) {
                    String arg = function.substring(function.indexOf("(") + 1, function.lastIndexOf(")"));
                    if (arg.equals("x")) {
                        return Math.log(x);
                    }
                }
                
                // Handle power functions
                if (function.contains("^")) {
                    String[] parts = function.split("\\^");
                    if (parts.length == 2) {
                        String base = parts[0].trim();
                        String exp = parts[1].trim();
                        
                        double baseValue = base.equals("x") ? x : Double.parseDouble(base);
                        double expValue = exp.equals("x") ? x : Double.parseDouble(exp);
                        
                        return Math.pow(baseValue, expValue);
                    }
                }
                
                // Handle simple arithmetic with x
                if (function.contains("x")) {
                    String expression = function.replace("x", String.valueOf(x));
                    return evaluateExpression(expression);
                }
                
                // If no x, try to evaluate as constant
                return Double.parseDouble(function);
                
            } catch (Exception e) {
                return Double.NaN;
            }
        }
        
        private double evaluateExpression(String expression) {
            // Simple expression evaluator for basic math
            try {
                // Handle power operations
                expression = expression.replaceAll("Math\\.pow\\(([^,]+),([^)]+)\\)", "($1^$2)");
                
                // Basic evaluation (this is simplified - in a real implementation you'd use a proper parser)
                if (expression.contains("^")) {
                    String[] parts = expression.split("\\^");
                    if (parts.length == 2) {
                        double base = Double.parseDouble(parts[0]);
                        double exp = Double.parseDouble(parts[1]);
                        return Math.pow(base, exp);
                    }
                }
                
                // For now, just return x^2 as example
                if (expression.contains("x^2")) {
                    double x = Double.parseDouble(expression.replace("x^2", "").replace("x", ""));
                    return x * x;
                }
                
                return Double.parseDouble(expression);
            } catch (Exception e) {
                return 0;
            }
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new Calculator());
    }
}
