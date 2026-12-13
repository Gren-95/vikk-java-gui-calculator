# Java GUI Calculator

A comprehensive calculator application built with Java featuring multiple calculation modes and modern UI design.

![Java](https://img.shields.io/badge/Java-8%2B-ED8B00?logo=openjdk&logoColor=white)
![Swing](https://img.shields.io/badge/GUI-Swing-5382A1?logo=openjdk&logoColor=white)

![Calculator with the scientific keypad and the function graphing panel showing x^2 and sin(x)*5](docs/screenshots/graphing-calculator.png)

## Screenshots

![Basic calculator showing the result of 12 * 34](docs/screenshots/basic-calculator.png)

The basic calculator after entering 12 * 34. The coloured toggle buttons at the top open the other modes.

![Scientific calculator keypad](docs/screenshots/scientific-calculator.png)

Scientific mode adds trigonometry, logarithms, powers, roots, pi and e.

![Programmer mode converting 255 to hex, binary and octal with a bit display](docs/screenshots/programmer-calculator.png)

Programmer mode: entering 255 shows its HEX, BIN and OCT forms and lights up the bits. The hero image above shows the graphing panel with two plotted functions.

## 🚀 Main Features

### 🧮 **Basic Calculator**
- Standard arithmetic operations (+, -, ×, ÷)
- Decimal number support
- Clear functions (C, CE, Backspace)
- Full keyboard support
- Error handling for division by zero

### 🔬 **Scientific Calculator**
- Trigonometric functions (sin, cos, tan)
- Logarithmic functions (log, ln)
- Power functions (x², x³, x^y)
- Square root
- Degree/radian mode switching

### 📊 **Graphing Calculator**
- 2D function plotting (y = x², y = sin(x), etc.)
- Interactive zoom and pan controls
- Multiple function display
- Export graphs as PNG images
- Customizable axis ranges

### 💻 **Programmer Calculator**
- Number system conversion (DEC, HEX, BIN, OCT)
- Bitwise operations (AND, OR, XOR, NOT)
- Bit shifting (<<, >>)
- Visual bit display
- 8, 16, 32, 64-bit support

### 💰 **Currency Converter**
- 20+ world currencies
- Real-time exchange rates
- Historical rate lookup
- Offline mode with cached rates
- Favorites and conversion history

### 📚 **Calculation History**
- Store recent calculations
- Click to replay any calculation
- Clear history option

## 🎨 **UI Features**

- **Icon-based navigation** with visual feedback
- **Active tab indicators** (yellow highlight)
- **Hover effects** and smooth animations
- **Universal keypad** works in all text fields
- **Responsive layout** adapts to open panels

## 📋 **Requirements**

- Java 8 or higher
- Internet connection (for currency converter)

## 🚀 **Getting Started**

### Compile
```bash
javac Calculator.java
```

### Run
```bash
java Calculator
```

### Usage
1. Use number buttons or keyboard for input
2. Click operators for calculations
3. Press "=" or Enter to calculate
4. Use toggle buttons to switch between modes:
   - 🕒 History
   - ƒ Scientific
   - 📊 Graph
   - </> Programmer
   - 💰 Currency

## 🎯 **Navigation**

- **Toggle buttons** at the top switch between calculator modes
- **Active tabs** are highlighted in yellow
- **Hover effects** provide visual feedback
- **All text fields** accept input from the calculator keypad

---

**Built with Java Swing**
