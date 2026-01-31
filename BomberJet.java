import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.Random;

/**
 * BomberJet - A refined 2D bomber game implemented in Java Swing
 * Player controls a jet that drops bombs on enemy targets below.
 * Features: Enhanced graphics, particle effects, power-ups, and improved gameplay.
 */
public class BomberJet extends JFrame {

    private GamePanel gamePanel;

    public BomberJet() {
        setTitle("Bomber Jet - Refined Edition");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setResizable(false);

        gamePanel = new GamePanel();
        add(gamePanel);

        pack();
        setLocationRelativeTo(null);
        setVisible(true);
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new BomberJet());
    }
}

/**
 * Main game panel containing all game logic and rendering
 */
class GamePanel extends JPanel implements ActionListener, KeyListener {

    // Game constants
    private static final int WIDTH = 800;
    private static final int HEIGHT = 600;
    private static final int JET_SPEED = 6;
    private static final int GROUND_Y = HEIGHT - 100;
    private static final int BASE_SCROLL_SPEED = 2;
    private static final int BASE_OBSTACLE_SPAWN_RATE = 120; // frames between spawns
    private static final float SPEED_INCREASE_RATE = 0.0008f; // Speed multiplier increase per frame (faster progression)
    private static final float MAX_SPEED_MULTIPLIER = 6.0f; // Maximum speed multiplier (more challenging)

    // Game objects
    private Jet jet;
    private ArrayList<Bomb> bombs;
    private ArrayList<Enemy> enemies;
    private ArrayList<Explosion> explosions;
    private ArrayList<Particle> particles;
    private ArrayList<PowerUp> powerUps;
    private ArrayList<Obstacle> obstacles;
    private ArrayList<Cloud> clouds;
    private Random random;

    // Scrolling
    private int obstacleSpawnTimer;
    private float speedMultiplier;
    private int gameFrames;

    // Game state
    private GameState gameState;
    private int score;
    private int bombsRemaining;
    private int wave;
    private int enemiesDestroyed;
    private int highScore;
    private Timer gameTimer;
    private long lastBombTime;
    private static final long BOMB_COOLDOWN = 200; // milliseconds

    // Power-up effects
    private boolean rapidFire;
    private long rapidFireEndTime;
    private boolean tripleBomb;
    private long tripleBombEndTime;

    // Input handling
    private boolean leftPressed;
    private boolean rightPressed;
    private boolean upPressed;
    private boolean downPressed;
    private boolean spacePressed;

    public GamePanel() {
        setPreferredSize(new Dimension(WIDTH, HEIGHT));
        setBackground(new Color(135, 206, 235));
        setFocusable(true);
        addKeyListener(this);

        initializeGame();
    }

    private void initializeGame() {
        jet = new Jet(WIDTH / 2, HEIGHT / 2);
        bombs = new ArrayList<>();
        enemies = new ArrayList<>();
        explosions = new ArrayList<>();
        particles = new ArrayList<>();
        powerUps = new ArrayList<>();
        obstacles = new ArrayList<>();
        clouds = new ArrayList<>();
        random = new Random();

        gameState = GameState.MENU;
        score = 0;
        bombsRemaining = 15;
        wave = 1;
        enemiesDestroyed = 0;
        lastBombTime = 0;
        rapidFire = false;
        tripleBomb = false;
        obstacleSpawnTimer = 0;
        speedMultiplier = 1.0f;
        gameFrames = 0;

        // Initialize clouds
        initializeClouds();

        // Initialize enemies for first wave
        spawnEnemies();

        gameTimer = new Timer(16, this); // ~60 FPS
        gameTimer.start();
    }

    private void initializeClouds() {
        clouds.clear();
        for (int i = 0; i < 8; i++) {
            int x = random.nextInt(WIDTH * 2);
            int y = random.nextInt(GROUND_Y - 100) + 50;
            clouds.add(new Cloud(x, y, random));
        }
    }

    private void spawnEnemies() {
        enemies.clear();
        int enemyCount = 5 + wave; // More enemies per wave

        for (int i = 0; i < enemyCount; i++) {
            int x = random.nextInt(WIDTH - 100) + 50;
            int y = GROUND_Y - 30;
            int health = 1 + wave / 2;
            // Add variety: some enemies are stronger
            if (random.nextDouble() < 0.3) {
                health += 1;
            }
            enemies.add(new Enemy(x, y, health));
        }
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        if (gameState == GameState.PLAYING) {
            updateGame();
        }
        repaint();
    }

    private void updateGame() {
        long currentTime = System.currentTimeMillis();
        
        // Increase game speed over time
        gameFrames++;
        if (speedMultiplier < MAX_SPEED_MULTIPLIER) {
            speedMultiplier = Math.min(MAX_SPEED_MULTIPLIER, 1.0f + (gameFrames * SPEED_INCREASE_RATE));
        }
        
        // Calculate current speeds based on multiplier
        int currentScrollSpeed = (int)(BASE_SCROLL_SPEED * speedMultiplier);
        int currentObstacleSpawnRate = Math.max(30, (int)(BASE_OBSTACLE_SPAWN_RATE / speedMultiplier));
        
        // Update power-up timers
        if (rapidFire && currentTime > rapidFireEndTime) {
            rapidFire = false;
        }
        if (tripleBomb && currentTime > tripleBombEndTime) {
            tripleBomb = false;
        }

        // Update jet movement (horizontal and vertical)
        if (leftPressed && jet.getX() > 0) {
            jet.moveLeft(JET_SPEED);
        }
        if (rightPressed && jet.getX() < WIDTH - jet.getWidth()) {
            jet.moveRight(JET_SPEED);
        }
        if (upPressed && jet.getY() > 50) {
            jet.moveUp(JET_SPEED);
        }
        if (downPressed && jet.getY() < GROUND_Y - 100) {
            jet.moveDown(JET_SPEED);
        }

        // Check jet-obstacle collisions
        checkJetObstacleCollisions();

        // Drop bomb with cooldown
        if (spacePressed && bombsRemaining > 0) {
            long timeSinceLastBomb = currentTime - lastBombTime;
            long cooldown = rapidFire ? BOMB_COOLDOWN / 3 : BOMB_COOLDOWN;
            
            if (timeSinceLastBomb >= cooldown) {
                if (tripleBomb) {
                    // Drop three bombs in a spread
                    bombs.add(new Bomb(jet.getX() + jet.getWidth() / 2 - 10, jet.getY() + jet.getHeight()));
                    bombs.add(new Bomb(jet.getX() + jet.getWidth() / 2, jet.getY() + jet.getHeight()));
                    bombs.add(new Bomb(jet.getX() + jet.getWidth() / 2 + 10, jet.getY() + jet.getHeight()));
                    bombsRemaining -= 3;
                } else {
                    bombs.add(new Bomb(jet.getX() + jet.getWidth() / 2, jet.getY() + jet.getHeight()));
                    bombsRemaining--;
                }
                lastBombTime = currentTime;
                spacePressed = false;
            }
        }

        // Update bombs
        Iterator<Bomb> bombIter = bombs.iterator();
        while (bombIter.hasNext()) {
            Bomb bomb = bombIter.next();
            bomb.update();

            // Check ground collision
            if (bomb.getY() >= GROUND_Y) {
                explosions.add(new Explosion(bomb.getX(), bomb.getY()));
                createExplosionParticles(bomb.getX(), bomb.getY());
                bombIter.remove();
            }
        }

        // Update explosions
        Iterator<Explosion> explosionIter = explosions.iterator();
        while (explosionIter.hasNext()) {
            Explosion explosion = explosionIter.next();
            explosion.update();
            if (explosion.isFinished()) {
                explosionIter.remove();
            }

            // Check bomb-enemy collisions
            checkBombEnemyCollisions(explosion);
        }

        // Update particles
        Iterator<Particle> particleIter = particles.iterator();
        while (particleIter.hasNext()) {
            Particle particle = particleIter.next();
            particle.update();
            if (particle.isDead()) {
                particleIter.remove();
            }
        }

        // Update clouds
        Iterator<Cloud> cloudIter = clouds.iterator();
        while (cloudIter.hasNext()) {
            Cloud cloud = cloudIter.next();
            cloud.update(currentScrollSpeed);
            if (cloud.getX() + cloud.getWidth() < -100) {
                cloud.setX(WIDTH + random.nextInt(WIDTH));
                cloud.setY(random.nextInt(GROUND_Y - 100) + 50);
            }
        }

        // Update obstacles
        Iterator<Obstacle> obstacleIter = obstacles.iterator();
        while (obstacleIter.hasNext()) {
            Obstacle obstacle = obstacleIter.next();
            obstacle.update(currentScrollSpeed);
            if (obstacle.getX() + obstacle.getWidth() < -50) {
                obstacleIter.remove();
            }
        }

        // Spawn obstacles (faster as speed increases)
        obstacleSpawnTimer++;
        if (obstacleSpawnTimer >= currentObstacleSpawnRate) {
            spawnObstacle();
            obstacleSpawnTimer = 0;
        }

        // Update power-ups
        Iterator<PowerUp> powerUpIter = powerUps.iterator();
        while (powerUpIter.hasNext()) {
            PowerUp powerUp = powerUpIter.next();
            powerUp.update();
            
            // Check collision with jet
            if (powerUp.collidesWith(jet)) {
                activatePowerUp(powerUp.getType());
                powerUpIter.remove();
            } else if (powerUp.getY() > HEIGHT) {
                powerUpIter.remove();
            }
        }

        // Spawn power-ups occasionally
        if (random.nextDouble() < 0.001 && powerUps.size() < 2) {
            int x = random.nextInt(WIDTH - 40) + 20;
            powerUps.add(new PowerUp(x, -30, random.nextDouble() < 0.5 ? PowerUpType.RAPID_FIRE : PowerUpType.TRIPLE_BOMB));
        }

        // Check for wave completion
        if (enemies.isEmpty()) {
            wave++;
            bombsRemaining = Math.min(20, bombsRemaining + 5); // Bonus bombs
            spawnEnemies();
            // Chance to spawn power-up after wave completion
            if (random.nextDouble() < 0.5) {
                int x = random.nextInt(WIDTH - 40) + 20;
                powerUps.add(new PowerUp(x, -30, PowerUpType.BOMB_PACK));
            }
        }

        // Check game over conditions
        if (bombsRemaining <= 0 && bombs.isEmpty()) {
            if (score > highScore) {
                highScore = score;
            }
            gameState = GameState.GAME_OVER;
        }
    }

    private void createExplosionParticles(int x, int y) {
        for (int i = 0; i < 15; i++) {
            particles.add(new Particle(x, y, random));
        }
    }

    private void activatePowerUp(PowerUpType type) {
        long currentTime = System.currentTimeMillis();
        switch (type) {
            case RAPID_FIRE:
                rapidFire = true;
                rapidFireEndTime = currentTime + 10000; // 10 seconds
                break;
            case TRIPLE_BOMB:
                tripleBomb = true;
                tripleBombEndTime = currentTime + 15000; // 15 seconds
                break;
            case BOMB_PACK:
                bombsRemaining += 10;
                break;
        }
    }

    private void checkBombEnemyCollisions(Explosion explosion) {
        Iterator<Enemy> enemyIter = enemies.iterator();
        while (enemyIter.hasNext()) {
            Enemy enemy = enemyIter.next();
            if (explosion.collidesWith(enemy)) {
                enemy.takeDamage();
                createHitParticles(enemy.getX() + enemy.getWidth() / 2, enemy.getY() + enemy.getHeight() / 2);
                if (enemy.isDestroyed()) {
                    score += enemy.getPoints();
                    enemiesDestroyed++;
                    createDestroyParticles(enemy.getX() + enemy.getWidth() / 2, enemy.getY() + enemy.getHeight() / 2);
                    enemyIter.remove();
                }
            }
        }
    }

    private void createHitParticles(int x, int y) {
        for (int i = 0; i < 5; i++) {
            particles.add(new Particle(x, y, random, Color.YELLOW));
        }
    }

    private void createDestroyParticles(int x, int y) {
        for (int i = 0; i < 20; i++) {
            particles.add(new Particle(x, y, random, Color.RED));
        }
    }

    private void spawnObstacle() {
        int x = WIDTH + 50;
        int y = random.nextInt(GROUND_Y - 200) + 100;
        ObstacleType type = random.nextDouble() < 0.5 ? ObstacleType.BUILDING : ObstacleType.ENEMY_PLANE;
        obstacles.add(new Obstacle(x, y, type));
    }

    private void checkJetObstacleCollisions() {
        Iterator<Obstacle> obstacleIter = obstacles.iterator();
        while (obstacleIter.hasNext()) {
            Obstacle obstacle = obstacleIter.next();
            if (obstacle.collidesWith(jet)) {
                // Game over on collision
                if (score > highScore) {
                    highScore = score;
                }
                gameState = GameState.GAME_OVER;
                obstacleIter.remove();
                break;
            }
        }
    }

    private void resetGame() {
        jet = new Jet(WIDTH / 2, HEIGHT / 2);
        bombs.clear();
        enemies.clear();
        explosions.clear();
        particles.clear();
        powerUps.clear();
        obstacles.clear();
        clouds.clear();
        
        gameState = GameState.PLAYING;
        score = 0;
        bombsRemaining = 15;
        wave = 1;
        enemiesDestroyed = 0;
        lastBombTime = 0;
        rapidFire = false;
        tripleBomb = false;
        obstacleSpawnTimer = 0;
        speedMultiplier = 1.0f;
        gameFrames = 0;
        
        initializeClouds();
        spawnEnemies();
    }

    private Color getSpeedColor(float multiplier) {
        if (multiplier < 1.5f) {
            return Color.GREEN;
        } else if (multiplier < 2.5f) {
            return Color.YELLOW;
        } else if (multiplier < 3.5f) {
            return new Color(255, 165, 0); // Orange
        } else if (multiplier < 4.5f) {
            return new Color(255, 100, 0); // Dark Orange
        } else {
            return Color.RED;
        }
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2d = (Graphics2D) g;
        g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        if (gameState == GameState.MENU) {
            drawMenu(g2d);
        } else if (gameState == GameState.PLAYING) {
            drawGame(g2d);
        } else if (gameState == GameState.PAUSED) {
            drawGame(g2d);
            drawPaused(g2d);
        } else if (gameState == GameState.GAME_OVER) {
            drawGameOver(g2d);
        }
    }

    private void drawMenu(Graphics2D g2d) {
        // Draw background
        GradientPaint bgGradient = new GradientPaint(0, 0, new Color(30, 30, 60),
                0, HEIGHT, new Color(10, 10, 30));
        g2d.setPaint(bgGradient);
        g2d.fillRect(0, 0, WIDTH, HEIGHT);

        // Draw title with shadow
        g2d.setFont(new Font("Arial", Font.BOLD, 56));
        FontMetrics fm = g2d.getFontMetrics();
        String title = "BOMBER JET";
        int titleX = (WIDTH - fm.stringWidth(title)) / 2;
        
        // Shadow
        g2d.setColor(new Color(0, 0, 0, 150));
        g2d.drawString(title, titleX + 3, HEIGHT / 3 + 3);
        
        // Main text
        g2d.setColor(new Color(255, 215, 0));
        g2d.drawString(title, titleX, HEIGHT / 3);

        // Instructions
        g2d.setFont(new Font("Arial", Font.PLAIN, 20));
        String[] instructions = {
            "Use ARROW KEYS or WASD to move",
            "Press SPACEBAR to drop bombs",
            "Avoid obstacles in your path!",
            "Collect power-ups for special abilities",
            "Destroy all enemies to advance waves",
            "",
            "Press SPACE or ENTER to start"
        };

        fm = g2d.getFontMetrics();
        int y = HEIGHT / 2;
        g2d.setColor(Color.WHITE);
        for (String line : instructions) {
            if (!line.isEmpty()) {
                int x = (WIDTH - fm.stringWidth(line)) / 2;
                g2d.drawString(line, x, y);
            }
            y += 28;
        }
    }

    private void drawPaused(Graphics2D g2d) {
        g2d.setColor(new Color(0, 0, 0, 180));
        g2d.fillRect(0, 0, WIDTH, HEIGHT);

        g2d.setColor(Color.WHITE);
        g2d.setFont(new Font("Arial", Font.BOLD, 48));
        FontMetrics fm = g2d.getFontMetrics();
        String paused = "PAUSED";
        int pausedX = (WIDTH - fm.stringWidth(paused)) / 2;
        g2d.drawString(paused, pausedX, HEIGHT / 2);

        g2d.setFont(new Font("Arial", Font.PLAIN, 20));
        String resume = "Press P or ESC to resume";
        fm = g2d.getFontMetrics();
        g2d.drawString(resume, (WIDTH - fm.stringWidth(resume)) / 2, HEIGHT / 2 + 40);
    }

    private void drawGame(Graphics2D g2d) {
        // Draw sky gradient
        GradientPaint skyGradient = new GradientPaint(0, 0, new Color(135, 206, 250),
                0, GROUND_Y, new Color(176, 196, 222));
        g2d.setPaint(skyGradient);
        g2d.fillRect(0, 0, WIDTH, GROUND_Y);

        // Draw scrolling clouds
        for (Cloud cloud : clouds) {
            cloud.draw(g2d);
        }

        // Draw ground with texture
        GradientPaint groundGradient = new GradientPaint(0, GROUND_Y, new Color(34, 139, 34),
                0, HEIGHT, new Color(85, 107, 47));
        g2d.setPaint(groundGradient);
        g2d.fillRect(0, GROUND_Y, WIDTH, HEIGHT - GROUND_Y);
        
        // Draw ground line
        g2d.setColor(new Color(0, 100, 0));
        g2d.setStroke(new BasicStroke(2));
        g2d.drawLine(0, GROUND_Y, WIDTH, GROUND_Y);

        // Draw particles (behind other objects)
        for (Particle particle : particles) {
            particle.draw(g2d);
        }

        // Draw obstacles
        for (Obstacle obstacle : obstacles) {
            obstacle.draw(g2d);
        }

        // Draw enemies
        for (Enemy enemy : enemies) {
            enemy.draw(g2d);
        }

        // Draw power-ups
        for (PowerUp powerUp : powerUps) {
            powerUp.draw(g2d);
        }

        // Draw bombs
        for (Bomb bomb : bombs) {
            bomb.draw(g2d);
        }

        // Draw explosions
        for (Explosion explosion : explosions) {
            explosion.draw(g2d);
        }

        // Draw jet (on top)
        jet.draw(g2d);

        // Draw HUD
        drawHUD(g2d);
    }


    private void drawHUD(Graphics2D g2d) {
        // Draw semi-transparent background for HUD
        g2d.setColor(new Color(0, 0, 0, 150));
        g2d.fillRoundRect(5, 5, 200, 140, 10, 10);

        g2d.setColor(Color.WHITE);
        g2d.setFont(new Font("Arial", Font.BOLD, 16));

        g2d.drawString("Score: " + score, 15, 25);
        g2d.drawString("High Score: " + highScore, 15, 45);
        g2d.drawString("Bombs: " + bombsRemaining, 15, 65);
        g2d.drawString("Wave: " + wave, 15, 85);
        g2d.drawString("Enemies: " + enemies.size(), 15, 105);
        
        // Draw speed indicator with color coding
        Color speedColor = getSpeedColor(speedMultiplier);
        g2d.setColor(speedColor);
        g2d.drawString("Speed: " + String.format("%.1fx", speedMultiplier), 15, 125);
        
        // Draw speed bar
        g2d.setColor(new Color(50, 50, 50));
        g2d.fillRect(15, 130, 170, 8);
        float speedProgress = speedMultiplier / MAX_SPEED_MULTIPLIER;
        g2d.setColor(speedColor);
        g2d.fillRect(15, 130, (int)(170 * speedProgress), 8);
        g2d.setColor(Color.WHITE);
        g2d.setStroke(new BasicStroke(1));
        g2d.drawRect(15, 130, 170, 8);

        // Draw power-up indicators
        int yPos = HEIGHT - 80;
        if (rapidFire) {
            long timeLeft = (rapidFireEndTime - System.currentTimeMillis()) / 1000;
            g2d.setColor(new Color(0, 255, 0, 200));
            g2d.fillRoundRect(WIDTH - 150, yPos, 140, 25, 5, 5);
            g2d.setColor(Color.WHITE);
            g2d.drawString("Rapid Fire: " + timeLeft + "s", WIDTH - 145, yPos + 18);
            yPos -= 30;
        }
        if (tripleBomb) {
            long timeLeft = (tripleBombEndTime - System.currentTimeMillis()) / 1000;
            g2d.setColor(new Color(255, 165, 0, 200));
            g2d.fillRoundRect(WIDTH - 150, yPos, 140, 25, 5, 5);
            g2d.setColor(Color.WHITE);
            g2d.drawString("Triple Bomb: " + timeLeft + "s", WIDTH - 145, yPos + 18);
        }
    }

    private void drawGameOver(Graphics2D g2d) {
        g2d.setColor(new Color(0, 0, 0, 200));
        g2d.fillRect(0, 0, WIDTH, HEIGHT);

        g2d.setColor(new Color(220, 20, 60));
        g2d.setFont(new Font("Arial", Font.BOLD, 52));
        FontMetrics fm = g2d.getFontMetrics();
        String gameOver = "GAME OVER";
        int gameOverX = (WIDTH - fm.stringWidth(gameOver)) / 2;
        g2d.drawString(gameOver, gameOverX, HEIGHT / 3);

        g2d.setColor(Color.WHITE);
        g2d.setFont(new Font("Arial", Font.PLAIN, 22));
        String finalScore = "Final Score: " + score;
        String highScoreText = "High Score: " + highScore;
        String enemiesDefeated = "Enemies Destroyed: " + enemiesDestroyed;
        String wavesCompleted = "Waves Completed: " + (wave - 1);

        fm = g2d.getFontMetrics();
        int y = HEIGHT / 2;
        g2d.drawString(finalScore, (WIDTH - fm.stringWidth(finalScore)) / 2, y);
        g2d.drawString(highScoreText, (WIDTH - fm.stringWidth(highScoreText)) / 2, y + 30);
        g2d.drawString(enemiesDefeated, (WIDTH - fm.stringWidth(enemiesDefeated)) / 2, y + 60);
        g2d.drawString(wavesCompleted, (WIDTH - fm.stringWidth(wavesCompleted)) / 2, y + 90);

        g2d.setFont(new Font("Arial", Font.PLAIN, 18));
        String restart = "Press R to restart or ESC to exit";
        g2d.drawString(restart, (WIDTH - fm.stringWidth(restart)) / 2, y + 140);
    }

    @Override
    public void keyPressed(KeyEvent e) {
        int key = e.getKeyCode();

        if (gameState == GameState.MENU) {
            if (key == KeyEvent.VK_SPACE || key == KeyEvent.VK_ENTER) {
                gameState = GameState.PLAYING;
            }
        } else if (gameState == GameState.PLAYING) {
            switch (key) {
                case KeyEvent.VK_LEFT:
                case KeyEvent.VK_A:
                    leftPressed = true;
                    break;
                case KeyEvent.VK_RIGHT:
                case KeyEvent.VK_D:
                    rightPressed = true;
                    break;
                case KeyEvent.VK_UP:
                case KeyEvent.VK_W:
                    upPressed = true;
                    break;
                case KeyEvent.VK_DOWN:
                case KeyEvent.VK_S:
                    downPressed = true;
                    break;
                case KeyEvent.VK_SPACE:
                    spacePressed = true;
                    break;
                case KeyEvent.VK_P:
                case KeyEvent.VK_ESCAPE:
                    gameState = GameState.PAUSED;
                    break;
            }
        } else if (gameState == GameState.PAUSED) {
            if (key == KeyEvent.VK_P || key == KeyEvent.VK_ESCAPE) {
                gameState = GameState.PLAYING;
            }
        } else if (gameState == GameState.GAME_OVER) {
            if (key == KeyEvent.VK_R) {
                resetGame();
            } else if (key == KeyEvent.VK_ESCAPE) {
                System.exit(0);
            }
        }
    }

    @Override
    public void keyReleased(KeyEvent e) {
        int key = e.getKeyCode();

        switch (key) {
            case KeyEvent.VK_LEFT:
            case KeyEvent.VK_A:
                leftPressed = false;
                break;
            case KeyEvent.VK_RIGHT:
            case KeyEvent.VK_D:
                rightPressed = false;
                break;
            case KeyEvent.VK_UP:
            case KeyEvent.VK_W:
                upPressed = false;
                break;
            case KeyEvent.VK_DOWN:
            case KeyEvent.VK_S:
                downPressed = false;
                break;
        }
    }

    @Override
    public void keyTyped(KeyEvent e) {
        // Not used
    }
}

/**
 * Represents the player's bomber jet
 */
class Jet {
    private int x, y;
    private int width, height;

    public Jet(int x, int y) {
        this.x = x;
        this.y = y;
        this.width = 50;
        this.height = 25;
    }

    public void moveLeft(int speed) {
        x -= speed;
    }

    public void moveRight(int speed) {
        x += speed;
    }

    public void moveUp(int speed) {
        y -= speed;
    }

    public void moveDown(int speed) {
        y += speed;
    }

    public void draw(Graphics2D g2d) {
        int centerX = x + width / 2;
        
        // Draw jet body (main fuselage)
        g2d.setColor(new Color(100, 100, 100));
        g2d.fillOval(x + 5, y + 8, width - 10, height - 8);
        
        // Draw nose
        int[] noseX = {x, x + 15, x + 15};
        int[] noseY = {y + height / 2, y + 5, y + height - 5};
        g2d.fillPolygon(noseX, noseY, 3);
        
        // Draw wings
        g2d.setColor(new Color(80, 80, 80));
        int[] leftWingX = {x - 8, x + 5, x + 10, x - 3};
        int[] leftWingY = {y + 12, y + 15, y + 20, y + 20};
        g2d.fillPolygon(leftWingX, leftWingY, 4);
        
        int[] rightWingX = {x + width + 8, x + width - 5, x + width - 10, x + width + 3};
        int[] rightWingY = {y + 12, y + 15, y + 20, y + 20};
        g2d.fillPolygon(rightWingX, rightWingY, 4);
        
        // Draw tail
        g2d.fillRect(x + width - 5, y, 5, height);
        
        // Draw cockpit
        g2d.setColor(new Color(135, 206, 250));
        g2d.fillOval(centerX - 6, y - 3, 12, 10);
        g2d.setColor(new Color(70, 130, 180));
        g2d.fillOval(centerX - 4, y - 1, 8, 6);
        
        // Draw engine details
        g2d.setColor(new Color(200, 200, 200));
        g2d.fillOval(x + 8, y + 10, 8, 6);
        g2d.fillOval(x + width - 16, y + 10, 8, 6);
    }

    public int getX() { return x; }
    public int getY() { return y; }
    public int getWidth() { return width; }
    public int getHeight() { return height; }
}

/**
 * Represents a bomb dropped by the jet
 */
class Bomb {
    private int x, y;
    private int radius;
    private int velocityY;
    private int rotation;

    public Bomb(int x, int y) {
        this.x = x;
        this.y = y;
        this.radius = 6;
        this.velocityY = 0;
        this.rotation = 0;
    }

    public void update() {
        y += velocityY;
        velocityY += 1; // Gravity
        rotation += 5;
    }

    public void draw(Graphics2D g2d) {
        // Draw bomb body
        g2d.setColor(new Color(40, 40, 40));
        g2d.fillOval(x - radius, y - radius, radius * 2, radius * 2);
        
        // Draw fins
        g2d.setColor(new Color(60, 60, 60));
        for (int i = 0; i < 4; i++) {
            double angle = Math.toRadians(rotation + i * 90);
            int finX = x + (int)(Math.cos(angle) * radius * 0.8);
            int finY = y + (int)(Math.sin(angle) * radius * 0.8);
            g2d.fillOval(finX - 2, finY - 2, 4, 4);
        }
        
        // Draw fuse
        g2d.setColor(new Color(255, 200, 0));
        g2d.fillOval(x - 2, y - radius - 3, 4, 6);
        
        // Draw trail
        g2d.setColor(new Color(100, 100, 100, 100));
        g2d.fillOval(x - 3, y - 10, 6, 8);
    }

    public int getX() { return x; }
    public int getY() { return y; }
    public int getRadius() { return radius; }
}

/**
 * Represents an enemy target on the ground
 */
class Enemy {
    private int x, y;
    private int width, height;
    private int health;
    private int maxHealth;
    private int baseY;

    public Enemy(int x, int y, int health) {
        this.x = x;
        this.y = y;
        this.baseY = y;
        this.width = 35;
        this.height = 35;
        this.maxHealth = health;
        this.health = health;
    }

    public void takeDamage() {
        health--;
    }

    public boolean isDestroyed() {
        return health <= 0;
    }

    public int getPoints() {
        return maxHealth * 15; // More points for stronger enemies
    }

    public void draw(Graphics2D g2d) {
        // Draw base/platform
        g2d.setColor(new Color(139, 69, 19));
        g2d.fillRect(x - 5, baseY + height, width + 10, 8);
        
        // Draw enemy body (tank-like)
        Color bodyColor = health == maxHealth ? new Color(180, 0, 0) : 
                         new Color(150 - (maxHealth - health) * 20, 0, 0);
        g2d.setColor(bodyColor);
        g2d.fillRect(x, y, width, height);
        
        // Draw turret
        g2d.setColor(new Color(100, 100, 100));
        g2d.fillOval(x + width / 2 - 6, y - 8, 12, 12);
        g2d.setColor(new Color(60, 60, 60));
        g2d.fillRect(x + width / 2 - 2, y - 12, 4, 6);
        
        // Draw details
        g2d.setColor(new Color(50, 50, 50));
        g2d.fillRect(x + 5, y + 5, 8, 8);
        g2d.fillRect(x + width - 13, y + 5, 8, 8);
        
        // Draw health bar
        if (maxHealth > 1) {
            int barWidth = width + 10;
            int barX = x - 5;
            int barY = y - 12;
            
            // Background
            g2d.setColor(new Color(50, 50, 50));
            g2d.fillRect(barX, barY, barWidth, 4);
            
            // Health
            int healthWidth = (int) ((float) health / maxHealth * barWidth);
            g2d.setColor(health > maxHealth / 2 ? Color.GREEN : Color.RED);
            g2d.fillRect(barX, barY, healthWidth, 4);
            
            // Border
            g2d.setColor(Color.BLACK);
            g2d.setStroke(new BasicStroke(1));
            g2d.drawRect(barX, barY, barWidth, 4);
        }
    }

    public int getX() { return x; }
    public int getY() { return y; }
    public int getWidth() { return width; }
    public int getHeight() { return height; }
}

/**
 * Represents an explosion effect
 */
class Explosion {
    private int x, y;
    private int radius;
    private int maxRadius;
    private int frame;
    private int maxFrames;

    public Explosion(int x, int y) {
        this.x = x;
        this.y = y;
        this.radius = 0;
        this.maxRadius = 60;
        this.frame = 0;
        this.maxFrames = 25;
    }

    public void update() {
        frame++;
        radius = (int) (maxRadius * (float) frame / maxFrames);
    }

    public boolean isFinished() {
        return frame >= maxFrames;
    }

    public void draw(Graphics2D g2d) {
        float progress = (float) frame / maxFrames;
        
        // Outer explosion (orange/red)
        int outerAlpha = (int) (200 * (1.0 - progress));
        if (outerAlpha > 0) {
            g2d.setColor(new Color(255, 140, 0, Math.max(0, outerAlpha)));
            g2d.fillOval(x - radius, y - radius, radius * 2, radius * 2);
        }
        
        // Middle explosion (yellow/orange)
        if (progress < 0.7) {
            int middleRadius = (int)(radius * 0.6);
            int middleAlpha = (int) (255 * (1.0 - progress / 0.7));
            g2d.setColor(new Color(255, 200, 0, Math.max(0, middleAlpha)));
            g2d.fillOval(x - middleRadius, y - middleRadius, middleRadius * 2, middleRadius * 2);
        }
        
        // Inner bright core (white/yellow)
        if (progress < 0.4) {
            int coreRadius = (int)(radius * 0.3);
            int coreAlpha = (int) (255 * (1.0 - progress / 0.4));
            g2d.setColor(new Color(255, 255, 200, Math.max(0, coreAlpha)));
            g2d.fillOval(x - coreRadius, y - coreRadius, coreRadius * 2, coreRadius * 2);
        }
        
        // Shockwave rings
        if (progress < 0.6) {
            g2d.setStroke(new BasicStroke(2));
            int ringAlpha = (int) (150 * (1.0 - progress / 0.6));
            g2d.setColor(new Color(255, 255, 255, Math.max(0, ringAlpha)));
            g2d.drawOval(x - radius / 2, y - radius / 2, radius, radius);
        }
    }

    public boolean collidesWith(Enemy enemy) {
        int dx = x - (enemy.getX() + enemy.getWidth() / 2);
        int dy = y - (enemy.getY() + enemy.getHeight() / 2);
        int distance = (int) Math.sqrt(dx * dx + dy * dy);
        return distance < radius + Math.max(enemy.getWidth(), enemy.getHeight()) / 2;
    }
}

/**
 * Represents a particle effect
 */
class Particle {
    private float x, y;
    private float velocityX, velocityY;
    private int life;
    private int maxLife;
    private Color color;
    private int size;

    public Particle(int x, int y, Random random) {
        this(x, y, random, Color.ORANGE);
    }

    public Particle(int x, int y, Random random, Color baseColor) {
        this.x = x;
        this.y = y;
        this.velocityX = (random.nextFloat() - 0.5f) * 4;
        this.velocityY = (random.nextFloat() - 0.5f) * 4 - 2;
        this.life = 0;
        this.maxLife = 30 + random.nextInt(20);
        this.size = 2 + random.nextInt(4);
        
        // Vary color slightly
        int r = Math.max(0, Math.min(255, baseColor.getRed() + random.nextInt(50) - 25));
        int g = Math.max(0, Math.min(255, baseColor.getGreen() + random.nextInt(50) - 25));
        int b = Math.max(0, Math.min(255, baseColor.getBlue() + random.nextInt(50) - 25));
        this.color = new Color(r, g, b);
    }

    public void update() {
        x += velocityX;
        y += velocityY;
        velocityY += 0.1f; // Gravity
        life++;
    }

    public boolean isDead() {
        return life >= maxLife;
    }

    public void draw(Graphics2D g2d) {
        float alpha = 1.0f - ((float) life / maxLife);
        Color drawColor = new Color(
            color.getRed(),
            color.getGreen(),
            color.getBlue(),
            (int)(255 * alpha)
        );
        g2d.setColor(drawColor);
        g2d.fillOval((int)x - size/2, (int)y - size/2, size, size);
    }
}

/**
 * Represents a power-up item
 */
class PowerUp {
    private int x, y;
    private int width, height;
    private float velocityY;
    private PowerUpType type;
    private int animationFrame;

    public PowerUp(int x, int y, PowerUpType type) {
        this.x = x;
        this.y = y;
        this.width = 30;
        this.height = 30;
        this.velocityY = 2;
        this.type = type;
        this.animationFrame = 0;
    }

    public void update() {
        y += velocityY;
        animationFrame++;
    }

    public boolean collidesWith(Jet jet) {
        return x < jet.getX() + jet.getWidth() &&
               x + width > jet.getX() &&
               y < jet.getY() + jet.getHeight() &&
               y + height > jet.getY();
    }

    public void draw(Graphics2D g2d) {
        // Pulsing effect
        float pulse = (float)(Math.sin(animationFrame * 0.2) * 0.1 + 1.0);
        int drawWidth = (int)(width * pulse);
        int drawHeight = (int)(height * pulse);
        int drawX = x + (width - drawWidth) / 2;
        int drawY = y + (height - drawHeight) / 2;

        // Draw glow
        g2d.setColor(new Color(255, 255, 0, 100));
        g2d.fillOval(drawX - 5, drawY - 5, drawWidth + 10, drawHeight + 10);

        // Draw power-up based on type
        switch (type) {
            case RAPID_FIRE:
                g2d.setColor(new Color(0, 255, 0));
                g2d.fillOval(drawX, drawY, drawWidth, drawHeight);
                g2d.setColor(Color.WHITE);
                g2d.setFont(new Font("Arial", Font.BOLD, 16));
                g2d.drawString("R", drawX + drawWidth/2 - 5, drawY + drawHeight/2 + 5);
                break;
            case TRIPLE_BOMB:
                g2d.setColor(new Color(255, 165, 0));
                g2d.fillOval(drawX, drawY, drawWidth, drawHeight);
                g2d.setColor(Color.WHITE);
                g2d.setFont(new Font("Arial", Font.BOLD, 16));
                g2d.drawString("3", drawX + drawWidth/2 - 5, drawY + drawHeight/2 + 5);
                break;
            case BOMB_PACK:
                g2d.setColor(new Color(0, 150, 255));
                g2d.fillOval(drawX, drawY, drawWidth, drawHeight);
                g2d.setColor(Color.WHITE);
                g2d.setFont(new Font("Arial", Font.BOLD, 14));
                g2d.drawString("+", drawX + drawWidth/2 - 5, drawY + drawHeight/2 + 5);
                break;
        }
    }

    public PowerUpType getType() { return type; }
    public int getY() { return y; }
}

/**
 * Represents a cloud in the background
 */
class Cloud {
    private int x, y;
    private int width, height;
    private Color color;

    public Cloud(int x, int y, Random random) {
        this.x = x;
        this.y = y;
        this.width = 60 + random.nextInt(60);
        this.height = 30 + random.nextInt(30);
        int alpha = 150 + random.nextInt(50);
        this.color = new Color(255, 255, 255, alpha);
    }

    public void update(int scrollSpeed) {
        x -= scrollSpeed / 2; // Clouds move slower for parallax effect
    }

    public void draw(Graphics2D g2d) {
        g2d.setColor(color);
        // Draw cloud as overlapping circles
        g2d.fillOval(x, y, width, height);
        g2d.fillOval(x + width / 3, y - height / 4, width * 2 / 3, height);
        g2d.fillOval(x + width / 2, y, width * 2 / 3, height);
    }

    public int getX() { return x; }
    public int getY() { return y; }
    public int getWidth() { return width; }
    public int getHeight() { return height; }
    
    public void setX(int x) { this.x = x; }
    public void setY(int y) { this.y = y; }
}

/**
 * Represents an obstacle that the jet must avoid
 */
class Obstacle {
    private int x, y;
    private int width, height;
    private ObstacleType type;
    private int animationFrame;

    public Obstacle(int x, int y, ObstacleType type) {
        this.x = x;
        this.y = y;
        this.type = type;
        this.animationFrame = 0;
        
        if (type == ObstacleType.BUILDING) {
            this.width = 40;
            this.height = 80 + (int)(Math.random() * 100);
        } else { // ENEMY_PLANE
            this.width = 35;
            this.height = 25;
        }
    }

    public void update(int scrollSpeed) {
        x -= scrollSpeed;
        animationFrame++;
    }

    public boolean collidesWith(Jet jet) {
        return x < jet.getX() + jet.getWidth() &&
               x + width > jet.getX() &&
               y < jet.getY() + jet.getHeight() &&
               y + height > jet.getY();
    }

    public void draw(Graphics2D g2d) {
        if (type == ObstacleType.BUILDING) {
            drawBuilding(g2d);
        } else {
            drawEnemyPlane(g2d);
        }
    }

    private void drawBuilding(Graphics2D g2d) {
        // Draw building base
        g2d.setColor(new Color(100, 100, 100));
        g2d.fillRect(x, y, width, height);
        
        // Draw windows
        g2d.setColor(new Color(255, 255, 100));
        int windowSize = 8;
        int windowSpacing = 12;
        for (int i = 0; i < height / windowSpacing; i++) {
            for (int j = 0; j < 2; j++) {
                int windowX = x + 8 + j * (width - 16) / 2;
                int windowY = y + 8 + i * windowSpacing;
                if ((animationFrame / 10 + i + j) % 3 == 0) {
                    g2d.fillRect(windowX, windowY, windowSize, windowSize);
                } else {
                    g2d.setColor(new Color(50, 50, 50));
                    g2d.fillRect(windowX, windowY, windowSize, windowSize);
                    g2d.setColor(new Color(255, 255, 100));
                }
            }
        }
        
        // Draw roof
        g2d.setColor(new Color(80, 80, 80));
        int[] roofX = {x - 5, x + width / 2, x + width + 5};
        int[] roofY = {y, y - 15, y};
        g2d.fillPolygon(roofX, roofY, 3);
    }

    private void drawEnemyPlane(Graphics2D g2d) {
        int centerX = x + width / 2;
        int centerY = y + height / 2;
        
        // Draw enemy plane body
        g2d.setColor(new Color(150, 0, 0));
        g2d.fillOval(x + 5, y + 8, width - 10, height - 8);
        
        // Draw nose
        int[] noseX = {x, x + 12, x + 12};
        int[] noseY = {centerY, y + 5, y + height - 5};
        g2d.fillPolygon(noseX, noseY, 3);
        
        // Draw wings
        g2d.setColor(new Color(120, 0, 0));
        int[] leftWingX = {x - 6, x + 3, x + 6, x - 1};
        int[] leftWingY = {y + 10, y + 12, y + 18, y + 18};
        g2d.fillPolygon(leftWingX, leftWingY, 4);
        
        int[] rightWingX = {x + width + 6, x + width - 3, x + width - 6, x + width + 1};
        int[] rightWingY = {y + 10, y + 12, y + 18, y + 18};
        g2d.fillPolygon(rightWingX, rightWingY, 4);
        
        // Draw tail
        g2d.fillRect(x + width - 4, y, 4, height);
        
        // Draw cockpit
        g2d.setColor(new Color(200, 0, 0));
        g2d.fillOval(centerX - 4, y - 2, 8, 8);
    }

    public int getX() { return x; }
    public int getY() { return y; }
    public int getWidth() { return width; }
    public int getHeight() { return height; }
}

/**
 * Enum representing obstacle types
 */
enum ObstacleType {
    BUILDING,
    ENEMY_PLANE
}

/**
 * Enum representing power-up types
 */
enum PowerUpType {
    RAPID_FIRE,
    TRIPLE_BOMB,
    BOMB_PACK
}

/**
 * Enum representing different game states
 */
enum GameState {
    MENU,
    PLAYING,
    PAUSED,
    GAME_OVER
}