# Bomber Jet - Refined Edition 🛩️💣

A dynamic 2D bomber game built with Java Swing featuring progressive difficulty, power-ups, obstacles, and smooth scrolling gameplay.

## 🎮 Game Features

### Core Gameplay
- **Smooth Scrolling World**: Continuous side-scrolling background with parallax cloud effects
- **Progressive Speed System**: Game speed gradually increases over time (1.0x to 6.0x) for escalating challenge
- **2D Movement**: Full directional control - move left/right and up/down to navigate obstacles
- **Bombing Mechanics**: Drop bombs on ground targets with cooldown system
- **Wave System**: Destroy all enemies to advance to the next wave

### Obstacles & Challenges
- **Buildings**: Tall structures with animated windows that must be avoided
- **Enemy Planes**: Red enemy aircraft moving across the screen
- **Collision Detection**: Hit an obstacle and it's game over!

### Power-Ups
- **Rapid Fire** 🟢: Drop bombs 3x faster for 10 seconds
- **Triple Bomb** 🟠: Drop 3 bombs in a spread pattern for 15 seconds
- **Bomb Pack** 🔵: Gain 10 additional bombs

### Visual Features
- **Enhanced Graphics**: Detailed jet, enemies, bombs, and explosions
- **Particle Effects**: Dynamic particles for explosions and enemy destruction
- **Color-Coded Speed Indicator**: Visual feedback showing current game speed
- **Animated Explosions**: Multi-layer explosion effects with fading and shockwaves
- **Health Bars**: Enemy health visualization

## 🎯 Controls

| Action | Key |
|--------|-----|
| Move Left | `A` or `←` |
| Move Right | `D` or `→` |
| Move Up | `W` or `↑` |
| Move Down | `S` or `↓` |
| Drop Bomb | `SPACEBAR` |
| Pause | `P` or `ESC` |
| Start Game | `SPACE` or `ENTER` (from menu) |
| Restart | `R` (game over screen) |
| Exit | `ESC` (game over screen) |

## 🚀 How to Run

### Prerequisites
- Java JDK 8 or higher
- Any Java IDE (IntelliJ IDEA, Eclipse, VS Code) or command line

### Running the Game

**Option 1: Using Command Line**
```bash
javac BomberJet.java
java BomberJet
```

**Option 2: Using an IDE**
1. Open `BomberJet.java` in your IDE
2. Run the `main` method in the `BomberJet` class

## 📊 Game Mechanics

### Scoring System
- Points awarded based on enemy health: `maxHealth × 15`
- Stronger enemies give more points
- High score tracking

### Speed Progression
- Starts at **1.0x** speed
- Gradually increases to **6.0x** maximum
- Speed affects:
  - Background scroll rate
  - Obstacle movement speed
  - Obstacle spawn frequency

### Wave System
- Each wave spawns more enemies: `5 + wave number`
- Enemies get stronger in later waves
- Bonus bombs awarded after completing each wave

## 🎨 Game States

- **MENU**: Start screen with instructions
- **PLAYING**: Active gameplay
- **PAUSED**: Pause menu (press P or ESC)
- **GAME OVER**: Final score and statistics

## 🛠️ Technical Details

- **Language**: Java
- **Framework**: Java Swing
- **Architecture**: Object-oriented design with separate classes for game entities
- **Rendering**: 60 FPS with smooth animations
- **Collision Detection**: Circle-rectangle and rectangle-rectangle collision

## 📁 Project Structure

```
BomberJet.java
├── BomberJet (Main class)
├── GamePanel (Game logic and rendering)
├── Jet (Player aircraft)
├── Bomb (Dropped projectiles)
├── Enemy (Ground targets)
├── Explosion (Explosion effects)
├── Particle (Particle effects)
├── PowerUp (Power-up items)
├── Obstacle (Buildings and enemy planes)
├── Cloud (Background clouds)
└── Enums (GameState, PowerUpType, ObstacleType)
```

## 🎮 Tips for Players

1. **Manage Your Bombs**: Don't waste bombs - you have limited ammo
2. **Watch the Speed**: As speed increases, plan your movements ahead
3. **Use Power-Ups Wisely**: Save power-ups for difficult situations
4. **Avoid Obstacles**: One hit and you're done - prioritize survival
5. **Aim Carefully**: Try to hit multiple enemies with one explosion

## 🔮 Future Enhancements

Potential features for future versions:
- Sound effects and background music
- Different difficulty levels
- Boss enemies
- More power-up types
- Leaderboard system
- Multiplayer mode

## 📝 License

This project is open source and available for educational purposes.

## 👨‍💻 Author

Created as a refined Java game project.

---

**Enjoy the game and try to beat your high score!** 🎯
