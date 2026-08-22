# CardJitsu Java
A complete recreation of the "Card-Jitsu" mini-game from Club Penguin using Java and Object-Oriented Programming principles. This is a reimagined version of Rock-Paper-Scissors with strategic card gameplay, elemental types, and special power cards.

[![Java](https://img.shields.io/badge/Java-11+-blue)](https://www.java.com)
[![Status](https://img.shields.io/badge/status-complete-brightgreen)]()
[![License](https://img.shields.io/badge/license-MIT-green)](LICENSE)

**[⬇️ Download v1.0.0](https://github.com/freshlybakedsnep/CardJitsu-Java/releases/latest)** | **[Game Rules](#game-rules)** | **[Architecture](#architecture)**

---
## Quick Start
### 🎮 Download & Play (Windows)
**[Download CardJitsu.exe](https://github.com/freshlybakedsnep/CardJitsu-Java/releases/download/v1.0.0/CardJitsu.exe)** – Standalone executable. No Java installation required!

### 💻 From Source
```bash
# Prerequisites: Java 11+
javac -d bin src/**/*.java
jar cfe CardJitsu.jar GUI.Launcher -C bin .
java -jar CardJitsu.jar
```

---
## Game Rules
### Setup
- Each player receives **5 cards** drawn from a pool of pre-generated cards
- Each card has:
  - **Element Type:** Fire, Water, Snow
  - **Number:** 2-12
  - **Color:** Red, Blue, Yellow, Green, Orange, Purple

### Gameplay
1. **Players simultaneously play one card per round**
2. **Winner of the round is determined by:**
   - **Element beats:** Water beats Fire → Fire beats Snow → Snow beats Water
   - **Same element:** Higher Number value wins
   - **No card to play:** Automatic loss
3. **Winning card is added to player's score**
4. **Both players draw new cards** from the pool to replenish their hand
5. **Game continues** until a player wins

### Win Conditions
A player wins the game by:
- **Scoring 3 cards of the same element** (in different colors), OR
- **Scoring 3 cards of each element** (in different colors)

### Power Cards
Special high-value cards (Numbers 9-12) with unique effects played next round:
| Power Card | Effect |
|------------|--------|
| **Increase** | Your next card's Number +2 |
| **Decrease** | Opponent's next card's Number -2 |
| **Reversal** | Lower Numbers win (reversed scoring) |
| **Block** | Opponent cannot play a specific element |
| **Discard Type** | Remove one random card of a type from opponent's hand |
| **Discard Color** | Remove one random card or all cards of a color from opponent's hand |
| **Element Change** | Treat one element as another (both players) |

**Drawing Rates:** 
- 95% Normal Cards
- 5% Power Cards

---
## Features
- ✨ **Strategic Turn-Based Gameplay** – Elemental battles with multiple win conditions
- 🃏 **Dynamic Card Pool** – Procedurally generated cards with customizable draw rates
- 🎮 **Customizable Power Cards** – Toggle which power cards are available and adjust probabilities
- 🎨 **Interactive GUI** – Built with Java Swing for engaging gameplay
- 📖 **Tutorial Tab** – In-game guide explaining all rules and mechanics
- 💾 **Save/Resume** – Continue from last active game played from the main menu
- 🧪 **Unit Tests** – Comprehensive TDD test suite for core game logic

---
## Architecture
### Design Pattern Implementation
| Component | Purpose | Pattern |
|-----------|---------|---------|
| **CardPool** | Generates and manages unique card objects; handles draw mechanics | Factory + Prototype |
| **Card Objects** | Represents individual cards with Type, Number, Color, and Power effects | Strategy (for Power Cards) |
| **Player** | Stores hand, score, and game status | Encapsulation |
| **EventHandler** | Game loop logic: turn management, card comparison, power card evaluation | State Machine |
| **GUI Layer** | User interface and interaction | MVC (Model-View-Controller) |

### Project Structure
```
src/
├── GUI/                    # User Interface Layer (Swing)
│   ├── Launcher.java       # Application entry point
│   ├── MainWindow.java     # Title screen & menu
│   ├── GameplayWindow.java # Game board & card display
│   ├── PlayerField.java    # Player's card area
│   ├── InteractiveCard.java # Clickable card GUI element
│   └── ...
│
├── Core/                   # Game Logic & Data
│   ├── Card.java           # Base card blueprint (Type, Number, Color)
│   ├── PowerCard.java      # Power card interface & variants
│   ├── CardPool.java       # Card generation factory & draw mechanic
│   ├── Player.java         # Player state & score tracking
│   └── EventHandler.java   # Game loop & round logic
│
└── TDD/                    # Unit Tests
    └── GameLogicTests.java # Core functionality validation
```

**Key Implementation:**
- Cards are drawn **with replacement** (duplicates possible)
- Probabilities are **user-customizable** via Settings
- All unique card objects are **pre-generated** and stored in CardPool
- Clones are used during gameplay to preserve original pool

---
## Technical Implementation
### Game Loop Flow
```
1. Game Start
   ↓
2. Both Players Draw 5 Cards
   ↓
3. Each Round:
   ├─ Display Both Players' Scores
   ├─ Players Select Cards to Play
   ├─ Compare Cards (Element → Number)
   ├─ Apply Power Card Effects (if any, from previous round's winner)
   ├─ Update Winner's Score
   ├─ Check Win Condition
   └─ Both Players Draw New Cards (only if Win Condition is not met)
   ↓
4. Game End (When Win Condition Met)
```

### Power Card Priority System
Power cards are evaluated in order of play:
1. Apply **Element Changes**
2. Apply **Increase/Decrease** effects
3. Check for **Reversal** (flip scoring rules)
4. Determine winner with modified values
5. Execute **Discard** and **Block** effects

### Key OOP Concepts Demonstrated
- **Encapsulation** – Player and Card objects hide internal state
- **Inheritance** – PowerCard variants extend base Card behavior
- **Polymorphism** – Power cards implement different execute() methods
- **Abstraction** – Interfaces define contracts for PowerCard types
- **Factory Pattern** – CardPool creates all card instances
- **Prototype Pattern** – Cards are cloned for gameplay use

---
## Testing
Run the comprehensive unit test suite:
```bash
javac -d bin src/**/*.java
java -cp bin TDD.GameLogicTests
```

**Tests Cover:**
- Card generation and pool initialization
- Element comparison logic (Water > Fire > Snow > Water)
- Number-based tiebreaker system
- Player score tracking across elements
- Win condition evaluation (3 same element, 3 all elements)
- Power card effect application
- Draw mechanics and probability

---
## Development Highlights
### Design Decisions
| Decision | Rationale |
|----------|-----------|
| **Java Swing GUI** | Lightweight, no external dependencies, excellent for desktop applications |
| **Card Cloning** | Protects pool integrity while allowing gameplay modifications |
| **Customizable Rates** | Adjustable and toggle power card probabilities and availability increases replayability |

### Learning Outcomes
✅ **Object-Oriented Design** – Implemented core OOP principles through Card, Player, and Power systems  
✅ **Pattern Recognition** – Applied Factory and Prototype patterns for scalable object creation  
✅ **GUI Development** – Built interactive Swing interface with event handling  
✅ **Game State Management** – Managed complex game loop with multiple states and transitions  
✅ **Testing & Validation** – Wrote unit tests for critical gameplay logic  
✅ **Performance Optimization** – Implemented image caching for faster load times  
✅ **Problem Solving** – Recreated complex game rules from original in new technology stack

---
## Build & Deployment
### Creating Executable JAR (VS Code)
1. Install **Extension Pack for Java**
2. Press `Ctrl+Shift+P` → "Java: Export JAR"
3. Main class: `GUI.Launcher`
4. Save as `CardJitsu.jar`

### Creating Windows EXE (Launch4j)
1. Download [Launch4j](http://launch4j.sourceforge.net/)
2. Configure:
   - **Output file:** `CardJitsu.exe`
   - **Jar:** `CardJitsu.jar`
   - **Main class:** `GUI.Launcher`
   - **Min JRE:** `11.0.0`
3. Click Build

---
## 📝 Educational Disclaimer
This project is a student-created educational tribute to the now shutdown Club Penguin minigame: Card-Jitsu. It is developed strictly for learning purposes and portfolio demonstration. No commercial use is intended or planned. Club Penguin was discontinued by Disney in 2017.

**Asset Attribution:**
- Game assets sourced from public fan archives
- Fonts sourced from publicly available free font repositories
- Original game mechanics adapted for educational purposes

---
## License
This project is licensed under the MIT License – see the [LICENSE](LICENSE) file for details.

---
**Course:** CMSC 22 (Fundamentals of Object-Oriented Programming)  
**Project Period:** November 14, 2025 - December 20, 2025  
**Status:** ✅ Complete

**Author:** Gabrielle Sumergido  
**Repository:** [freshlybakedsnep/CardJitsu-Java](https://github.com/freshlybakedsnep/CardJitsu-Java)
