<div align="center">

# 🎯 QuizMaster Pro

### An Interactive Quiz Application Built with Java Swing

[![Java](https://img.shields.io/badge/Java-8%2B-ED8B00?style=for-the-badge&logo=openjdk&logoColor=white)](https://adoptium.net/)
[![Swing](https://img.shields.io/badge/GUI-Java%20Swing-5382a1?style=for-the-badge&logo=java&logoColor=white)](https://docs.oracle.com/javase/tutorial/uiswing/)
[![License: MIT](https://img.shields.io/badge/License-MIT-purple?style=for-the-badge)](LICENSE)
[![Platform](https://img.shields.io/badge/Platform-Windows%20%7C%20macOS%20%7C%20Linux-blue?style=for-the-badge)]()

> A premium, dark-themed interactive quiz application built entirely with Java Swing — no external libraries required.

</div>

---

## ✨ Features

| Feature | Description |
|---|---|
| 🎨 **Dark Premium UI** | Modern dark theme with purple/cyan gradients and glassmorphism-inspired cards |
| 📊 **Live Progress Bar** | Animated gradient bar tracks answered questions in real time |
| 🔘 **Animated Options** | Radio-button rows with hover glow and click-to-select highlight |
| 🧭 **Full Navigation** | Previous / Next buttons to move freely between questions |
| 🏁 **Score Screen** | Circular score gauge with arc-progress and color-coded feedback |
| 📋 **Answer Breakdown** | Per-question result: correct ✓, wrong ✗, or skipped with correct answer shown |
| 🔄 **Play Again** | One-click full restart without restarting the app |
| 📦 **Zero Dependencies** | Pure Java — only JDK required, no Maven/Gradle/libraries |

---

## 🚀 Getting Started

### Prerequisites

- **Java JDK 8 or higher** — [Download Temurin JDK 21 (free)](https://adoptium.net/)

Verify your installation:
```bash
java -version
javac -version
```

### Clone the Repository

```bash
git clone https://github.com/Lucifer2325/QuizMaster-Pro.git
cd QuizMaster-Pro
```

### Compile & Run

```bash
javac QuizApp.java
java QuizApp
```

**No build tools. No dependencies. No configuration.** 🎉

---

## 🗂️ Project Structure

```
QuizMaster-Pro/
│
├── QuizApp.java          # Entire application (single-file architecture)
├── README.md             # This file
├── LICENSE               # MIT License
└── .gitignore            # Java + IDE ignores
```

### Internal Class Architecture

```
QuizApp (JFrame)
│
├── buildQuizPanel()         → Quiz screen: progress, question card, options, nav buttons
├── buildResultsPanel()      → Score screen: gauge, message, breakdown list
│
├── [inner] CustomRadioPanel     → Self-painting animated option row (hover/select states)
├── [inner] GradientPanel        → Background with diagonal gradient paint
├── [inner] RoundedPanel         → Card container with rounded corners
└── [inner] GradientProgressBar  → Custom gradient-filled progress bar
```

---

## 🧠 Quiz Content (10 Questions)

| # | Topic |
|---|---|
| 1 | JVM — Purpose and role |
| 2 | Java keywords — `final` modifier |
| 3 | OOP — Acronym and meaning |
| 4 | Data Structures — Stack (LIFO) |
| 5 | Algorithms — Binary search O(log n) |
| 6 | Java Collections — HashSet (no duplicates) |
| 7 | Java operators — Integer division |
| 8 | REST APIs — HTTP PUT method |
| 9 | Access modifiers — `private` keyword |
| 10 | Design Patterns — Singleton |

---

## 🎨 Design System

| Token | Hex | Usage |
|---|---|---|
| Background | `#0D111E` | Window background |
| Card | `#161C30` | Question card surface |
| Accent Purple | `#8A5CF6` | Primary accent, selected state |
| Accent Cyan | `#22D3EE` | Progress bar end color |
| Accent Green | `#34D399` | Finish button, correct answers |
| Text Primary | `#F0F0FF` | Question and option text |
| Text Secondary | `#94A3B8` | Labels and metadata |

---

## 🛠️ Customization — Add Your Own Questions

Edit the arrays in `QuizApp.java`:

```java
private static final String[][] QUESTIONS = {
    {
        "Your question here?",   // index 0 = question text
        "Option A",              // index 1
        "Option B",              // index 2
        "Option C",              // index 3
        "Option D"               // index 4
    },
};

// 0-based index of correct option (0=A, 1=B, 2=C, 3=D)
private static final int[] CORRECT_ANSWERS = { 1, ... };
```

---

## 🔧 Technical Highlights

- **Custom Paint Pipeline** — every component overrides `paintComponent()` for pixel-perfect rendering
- **CardLayout Screens** — instant, flicker-free transition between quiz and results panels
- **MouseAdapter Animations** — hover-enter/exit listeners drive micro-interaction effects
- **BufferedImage Score Gauge** — drawn with `Graphics2D.drawArc()` for the circular progress ring
- **State Preservation** — `userAnswers[]` array persists selections across back/forward navigation

---

## 🤝 Contributing

Ideas for future improvements:
- [ ] Per-question countdown timer
- [ ] Load questions from a JSON file
- [ ] Category selector (Java / Python / DSA / Web)
- [ ] Sound effects on correct/wrong answer
- [ ] High-score leaderboard with file persistence

---

## 📄 License

This project is licensed under the **MIT License** — see [LICENSE](LICENSE) for details.

---

## 👨‍💻 Author

**Suraj Burkul** — [@Lucifer2325](https://github.com/Lucifer2325)

> Built with ❤️ using pure Java Swing — no frameworks, no shortcuts.

---

<div align="center">⭐ Star this repo if you found it useful! ⭐</div>
