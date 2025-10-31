import java.awt.*;
import java.awt.event.*;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.Random;
import javax.swing.*;

public class GamePanel extends JPanel implements ActionListener {

    private static final int SCREEN_WIDTH = 800;
    private static final int SCREEN_HEIGHT = 800;
    private static final int UNIT_SIZE = 40;
    private static final int GAME_UNITS = (SCREEN_WIDTH * SCREEN_HEIGHT) / (UNIT_SIZE * UNIT_SIZE);

    private final int[] x = new int[GAME_UNITS];
    private final int[] y = new int[GAME_UNITS];
    private int bodyParts;
    private int applesEaten;
    private char direction;
    private GameState gameState;
    private final Timer timer;
    private final Random random = new Random();
    private final GameFrame gameFrame;
    private final ScoreManager scoreManager;
    private final ArrayList<Rectangle> obstacles;
    private final JButton pauseButton;

    private int appleX;
    private int appleY;
    private int goldenAppleX;
    private int goldenAppleY;
    private boolean goldenAppleActive;
    private int goldenAppleTimer;

    private final JButton restartButton;
    private final JButton menuButton;
    private final JButton themeButton;

    private Image appleImage;
    private Image snakeHeadImage;

    private final ArrayList<Particle> particles = new ArrayList<>();
    private final ArrayList<PowerUp> powerUps = new ArrayList<>();
    private int scoreMultiplier = 1;
    private boolean isInvincible = false;
    private long powerUpEndTime = 0;
    private GameMode currentMode = GameMode.CLASSIC;
    private final long gameStartTime;
    private boolean shouldReverse = false;
    private long lastReverseTime = 0;

    public enum GameMode {
        CLASSIC, TIME_ATTACK, WALLS, REVERSE, ZEN
    }

    private enum GameState {
        PLAYING, PAUSED, GAME_OVER
    }

    public GamePanel(GameFrame frame, Difficulty difficulty, GameMode mode) {
        this.gameFrame = frame;
        this.scoreManager = new ScoreManager();
        this.obstacles = new ArrayList<>();
        this.gameStartTime = System.currentTimeMillis();
        this.currentMode = mode;
        setPreferredSize(new Dimension(SCREEN_WIDTH, SCREEN_HEIGHT));
        setBackground(ThemeManager.getBackgroundColor());
        setFocusable(true);
        setLayout(null);
        addKeyListener(new MyKeyAdapter());
        loadImages();

        restartButton = createStyledButton("Restart", SCREEN_WIDTH / 2 - 125, SCREEN_HEIGHT / 2 + 120, e -> restartGame());
        menuButton = createStyledButton("Main Menu", SCREEN_WIDTH / 2 - 125, SCREEN_HEIGHT / 2 + 200, e -> gameFrame.showMenu());
        pauseButton = createStyledButton("Pause", SCREEN_WIDTH / 2 - 125, SCREEN_HEIGHT / 2 + 280, e -> togglePause());
        themeButton = createStyledButton("Change Theme", SCREEN_WIDTH / 2 - 125, SCREEN_HEIGHT / 2 + 360, e -> cycleTheme());
        
        add(pauseButton);
        add(restartButton);
        add(menuButton);
        add(themeButton);

        initializeGame();
        timer = new Timer(difficulty.getDelay(), this);
        timer.start();
    }

    private void cycleTheme() {
        ThemeManager.Theme[] themes = ThemeManager.Theme.values();
        ThemeManager.Theme current = ThemeManager.getCurrentTheme();
        ThemeManager.setTheme(themes[(current.ordinal() + 1) % themes.length]);
        setBackground(ThemeManager.getBackgroundColor());
        repaint();
    }
    
    private void initializeGame() {
        gameState = GameState.PLAYING;
        pauseButton.setText("Pause");
        direction = 'R';
        bodyParts = 6;
        applesEaten = 0;
        goldenAppleActive = false;
        scoreMultiplier = 1;
        isInvincible = false;
        shouldReverse = false;
        lastReverseTime = System.currentTimeMillis();
        powerUps.clear();
        particles.clear();
        
        for (int i = 0; i < bodyParts; i++) {
            x[i] = -i * UNIT_SIZE;
            y[i] = 0;
        }

        generateObstacles();
        newApple();
        
        restartButton.setVisible(false);
        menuButton.setVisible(false);
        pauseButton.setVisible(false);
        themeButton.setVisible(false);
    }

    public void restartGame() {
        timer.start();
        initializeGame();
        repaint();
    }
    
    private void generateObstacles() {
        obstacles.clear();
        if (currentMode == GameMode.WALLS) {
            for (int i = 0; i < SCREEN_WIDTH / UNIT_SIZE; i++) {
                if (i % 4 != 0) {
                    obstacles.add(new Rectangle(i * UNIT_SIZE, 5 * UNIT_SIZE, UNIT_SIZE, UNIT_SIZE));
                    obstacles.add(new Rectangle(i * UNIT_SIZE, 15 * UNIT_SIZE, UNIT_SIZE, UNIT_SIZE));
                }
            }
            for (int i = 0; i < SCREEN_HEIGHT / UNIT_SIZE; i++) {
                if (i % 5 != 0) {
                    obstacles.add(new Rectangle(10 * UNIT_SIZE, i * UNIT_SIZE, UNIT_SIZE, UNIT_SIZE));
                    obstacles.add(new Rectangle(20 * UNIT_SIZE, i * UNIT_SIZE, UNIT_SIZE, UNIT_SIZE));
                }
            }
        } else if (currentMode != GameMode.ZEN) {
            for (int i = 0; i < 5; i++) {
                obstacles.add(new Rectangle(UNIT_SIZE * 5, (6 + i) * UNIT_SIZE, UNIT_SIZE, UNIT_SIZE));
                obstacles.add(new Rectangle(UNIT_SIZE * 18, (15 + i) * UNIT_SIZE, UNIT_SIZE, UNIT_SIZE));
            }
        }
    }

    private void loadImages() {
        try {
            // Try loading from resources folder
            appleImage = new ImageIcon(getClass().getClassLoader().getResource("resources/apple.png")).getImage();
            snakeHeadImage = new ImageIcon(getClass().getClassLoader().getResource("resources/snake.png")).getImage();
            
            // If not found in resources, try direct load
            if (appleImage == null) {
                appleImage = new ImageIcon("apple.png").getImage();
            }
            if (snakeHeadImage == null) {
                snakeHeadImage = new ImageIcon("snake.png").getImage();
            }
        } catch (Exception e) { 
            System.out.println("Using colored shapes instead of images");
            appleImage = null;
            snakeHeadImage = null;
        }
    }
    
    private void spawnObject(Point p) {
        boolean onObject;
        do {
            onObject = false;
            p.x = random.nextInt(SCREEN_WIDTH / UNIT_SIZE) * UNIT_SIZE;
            p.y = random.nextInt(SCREEN_HEIGHT / UNIT_SIZE) * UNIT_SIZE;

            for (Rectangle obs : obstacles) {
                if (obs.x == p.x && obs.y == p.y) {
                    onObject = true;
                    break;
                }
            }
            if (onObject) continue;

            for (int i = 0; i < bodyParts; i++) {
                if (x[i] == p.x && y[i] == p.y) {
                    onObject = true;
                    break;
                }
            }
            
            for (PowerUp pu : powerUps) {
                if (pu.x == p.x && pu.y == p.y) {
                    onObject = true;
                    break;
                }
            }
        } while (onObject);
    }
    
    private void newApple() {
        Point applePos = new Point();
        spawnObject(applePos);
        appleX = applePos.x;
        appleY = applePos.y;
    }

    private void spawnGoldenApple() {
        if (!goldenAppleActive && random.nextInt(20) == 0) {
            Point goldenPos = new Point();
            spawnObject(goldenPos);
            goldenAppleX = goldenPos.x;
            goldenAppleY = goldenPos.y;
            goldenAppleActive = true;
            goldenAppleTimer = 100;
        }
    }
    
    private void spawnPowerUp() {
        if (random.nextInt(100) < 2 && powerUps.size() < 3) {
            Point pos = new Point();
            spawnObject(pos);
            powerUps.add(new PowerUp(pos.x, pos.y));
        }
    }
    
    private void checkApple() {
        if ((x[0] == appleX) && (y[0] == appleY)) {
            bodyParts++;
            applesEaten += scoreMultiplier;
            createParticles(appleX, appleY, ThemeManager.getAppleColor(), 20);
            newApple();
        }
    }

    private void checkGoldenApple() {
        if (goldenAppleActive && (x[0] == goldenAppleX) && (y[0] == goldenAppleY)) {
            applesEaten += 5 * scoreMultiplier;
            bodyParts++;
            goldenAppleActive = false;
            createParticles(goldenAppleX, goldenAppleY, ThemeManager.getGoldenAppleColor(), 30);
        }
    }
    
    private void checkPowerUps() {
        Iterator<PowerUp> iterator = powerUps.iterator();
        while (iterator.hasNext()) {
            PowerUp pu = iterator.next();
            pu.timer--;
            if (pu.timer <= 0) {
                iterator.remove();
                continue;
            }
            
            if (x[0] == pu.x && y[0] == pu.y) {
                activatePowerUp(pu.type);
                iterator.remove();
                createParticles(pu.x, pu.y, Color.WHITE, 30);
            }
        }
    }
    
    private void activatePowerUp(PowerUpType type) {
        switch(type) {
            case SPEED_BOOST:
                timer.setDelay(timer.getDelay() / 2);
                powerUpEndTime = System.currentTimeMillis() + 5000;
                break;
            case SCORE_MULTIPLIER:
                scoreMultiplier = 2;
                powerUpEndTime = System.currentTimeMillis() + 10000;
                break;
            case INVINCIBILITY:
                isInvincible = true;
                powerUpEndTime = System.currentTimeMillis() + 8000;
                break;
            case SHRINK:
                bodyParts = Math.max(3, bodyParts / 2);
                break;
        }
    }
    
    private void checkCollisions() {
        if (isInvincible) return;
        
        // Check self-collision for all modes
        for (int i = bodyParts; i > 0; i--) {
            if ((x[0] == x[i]) && (y[0] == y[i])) {
                gameState = GameState.GAME_OVER;
                break;
            }
        }
        
        // Wall collisions - applies to all modes including ZEN
        if (x[0] < 0 || x[0] >= SCREEN_WIDTH || y[0] < 0 || y[0] >= SCREEN_HEIGHT) {
            gameState = GameState.GAME_OVER;
        }
        
        // Obstacle collisions (disabled in ZEN mode)
        if (currentMode != GameMode.ZEN) {
            for (Rectangle obs : obstacles) {
                if (obs.x == x[0] && obs.y == y[0]) {
                    gameState = GameState.GAME_OVER;
                    break;
                }
            }
        }

        if (gameState == GameState.GAME_OVER) {
            scoreManager.saveScore(applesEaten);
            timer.stop();
            restartButton.setVisible(true);
            menuButton.setVisible(true);
            pauseButton.setVisible(true);
            themeButton.setVisible(true);
        }
    }
    
    @Override
    public void actionPerformed(ActionEvent e) {
        if (gameState == GameState.PLAYING) {
            if (currentMode == GameMode.REVERSE) {
                long currentTime = System.currentTimeMillis();
                if (currentTime - lastReverseTime > 10000) {
                    shouldReverse = !shouldReverse;
                    lastReverseTime = currentTime;
                    createParticles(x[0], y[0], Color.RED, 50);
                }
            }
            
            if (currentMode == GameMode.TIME_ATTACK && 
                System.currentTimeMillis() - gameStartTime > 120000) {
                gameState = GameState.GAME_OVER;
            }
            
            move();
            checkApple();
            checkGoldenApple();
            checkPowerUps();
            checkCollisions();
            spawnGoldenApple();
            spawnPowerUp();
            
            Iterator<Particle> particleIterator = particles.iterator();
            while (particleIterator.hasNext()) {
                Particle p = particleIterator.next();
                p.update();
                if (p.life <= 0) {
                    particleIterator.remove();
                }
            }
            
            if (System.currentTimeMillis() > powerUpEndTime) {
                if (timer.getDelay() < Difficulty.MEDIUM.getDelay()) {
                    timer.setDelay(Difficulty.MEDIUM.getDelay());
                }
                if (scoreMultiplier > 1) {
                    scoreMultiplier = 1;
                }
                isInvincible = false;
            }

            if (goldenAppleActive) {
                goldenAppleTimer--;
                if (goldenAppleTimer <= 0) {
                    goldenAppleActive = false;
                }
            }
        }
        repaint();
    }

    private void move() {
        char actualDirection = (currentMode == GameMode.REVERSE && shouldReverse) ? 
                             getReversedDirection(direction) : direction;
        
        for (int i = bodyParts; i > 0; i--) {
            x[i] = x[i - 1];
            y[i] = y[i - 1];
        }
        
        switch (actualDirection) {
            case 'U' -> y[0] -= UNIT_SIZE;
            case 'D' -> y[0] += UNIT_SIZE;
            case 'L' -> x[0] -= UNIT_SIZE;
            case 'R' -> x[0] += UNIT_SIZE;
        }
    }
    
    private char getReversedDirection(char dir) {
        return switch(dir) {
            case 'U' -> 'D';
            case 'D' -> 'U';
            case 'L' -> 'R';
            case 'R' -> 'L';
            default -> dir;
        };
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        draw(g);
    }

    private void draw(Graphics g) {
        if (gameState == GameState.PLAYING || gameState == GameState.PAUSED) {
            g.setColor(ThemeManager.getObstacleColor());
            for (Rectangle obs : obstacles) {
                g.fillRect(obs.x, obs.y, obs.width, obs.height);
            }
            
            if (appleImage != null) {
                g.drawImage(appleImage, appleX, appleY, UNIT_SIZE, UNIT_SIZE, this);
            } else {
                g.setColor(ThemeManager.getAppleColor());
                g.fillOval(appleX, appleY, UNIT_SIZE, UNIT_SIZE);
            }
            
            if (goldenAppleActive) {
                g.setColor(ThemeManager.getGoldenAppleColor());
                g.fillOval(goldenAppleX, goldenAppleY, UNIT_SIZE, UNIT_SIZE);
            }
            
            for (PowerUp pu : powerUps) {
                pu.draw(g);
            }
            
            drawSnake(g);
            
            for (Particle p : particles) {
                p.draw(g);
            }
            
            drawCenteredText(g, "Score: " + applesEaten, new Font("Consolas", Font.BOLD, 40), 
                           ThemeManager.getTextColor(), 40);
            
            if (scoreMultiplier > 1) {
                drawCenteredText(g, "x" + scoreMultiplier, new Font("Consolas", Font.BOLD, 30), 
                               Color.YELLOW, 80);
            }
            
            if (isInvincible) {
                drawCenteredText(g, "INVINCIBLE", new Font("Consolas", Font.BOLD, 30), 
                               Color.MAGENTA, 120);
            }
            
            if (currentMode == GameMode.TIME_ATTACK) {
                long timeLeft = 120 - (System.currentTimeMillis() - gameStartTime) / 1000;
                drawCenteredText(g, "Time: " + timeLeft + "s", new Font("Consolas", Font.BOLD, 30), 
                               Color.WHITE, 160);
            }
            
            String modeText = switch(currentMode) {
                case CLASSIC -> "Classic";
                case TIME_ATTACK -> "Time Attack";
                case WALLS -> "Walls";
                case REVERSE -> "Reverse";
                case ZEN -> "Zen";
            };
            drawCenteredText(g, "Mode: " + modeText, new Font("Consolas", Font.BOLD, 20), 
                          ThemeManager.getTextColor(), SCREEN_HEIGHT - 20);
            
            if (currentMode == GameMode.REVERSE && shouldReverse) {
                drawCenteredText(g, "REVERSED!", new Font("Consolas", Font.BOLD, 30), 
                               Color.RED, 200);
            }
            
            if (gameState == GameState.PAUSED) {
                drawPausedScreen(g);
            }
        } else if (gameState == GameState.GAME_OVER) {
            drawGameOverScreen(g);
        }
    }
    
    private void drawSnake(Graphics g) {
        Graphics2D g2d = (Graphics2D) g;
        g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        
        for (int i = 0; i < bodyParts; i++) {
            if (i == 0) {
                if (snakeHeadImage != null) {
                    int rotation = switch (direction) {
                        case 'U' -> 270;
                        case 'D' -> 90;
                        case 'L' -> 180;
                        default -> 0;
                    };
                    Graphics2D headG2d = (Graphics2D) g2d.create();
                    headG2d.rotate(Math.toRadians(rotation), x[i] + UNIT_SIZE/2, y[i] + UNIT_SIZE/2);
                    headG2d.drawImage(snakeHeadImage, x[i], y[i], UNIT_SIZE, UNIT_SIZE, this);
                    headG2d.dispose();
                } else {
                    g2d.setColor(ThemeManager.getSnakeBodyColor().darker());
                    g2d.fillRoundRect(x[i], y[i], UNIT_SIZE, UNIT_SIZE, 10, 10);
                }
            } else {
                g2d.setColor(ThemeManager.getSnakeBodyColor());
                g2d.fillRoundRect(x[i], y[i], UNIT_SIZE, UNIT_SIZE, 10, 10);
                
                if (i > 0) {
                    int midX1 = x[i-1] + UNIT_SIZE/2;
                    int midY1 = y[i-1] + UNIT_SIZE/2;
                    int midX2 = x[i] + UNIT_SIZE/2;
                    int midY2 = y[i] + UNIT_SIZE/2;
                    
                    g2d.setStroke(new BasicStroke(5));
                    g2d.drawLine(midX1, midY1, midX2, midY2);
                }
            }
        }
    }
    
    private void drawGameOverScreen(Graphics g) {
        int highScore = scoreManager.getHighScore();
        drawCenteredText(g, "Game Over", new Font("Consolas", Font.BOLD, 100), 
                       ThemeManager.getGameOverColor(), SCREEN_HEIGHT / 2 - 100);
        drawCenteredText(g, "Score: " + applesEaten, new Font("Consolas", Font.BOLD, 50), 
                       ThemeManager.getTextColor(), SCREEN_HEIGHT / 2);
        drawCenteredText(g, "High Score: " + highScore, new Font("Consolas", Font.BOLD, 50), 
                       ThemeManager.getHighlightColor(), SCREEN_HEIGHT / 2 + 60);
    }
    
    private void drawPausedScreen(Graphics g) {
        g.setColor(new Color(0, 0, 0, 150));
        g.fillRect(0, 0, SCREEN_WIDTH, SCREEN_HEIGHT);
        drawCenteredText(g, "Paused", new Font("Consolas", Font.BOLD, 100), 
                       ThemeManager.getPauseTextColor(), SCREEN_HEIGHT / 2);
    }
    
    private void drawCenteredText(Graphics g, String text, Font font, Color color, int y) {
        g.setColor(color);
        g.setFont(font);
        FontMetrics metrics = getFontMetrics(g.getFont());
        int x = (SCREEN_WIDTH - metrics.stringWidth(text)) / 2;
        g.drawString(text, x, y);
    }

    private JButton createStyledButton(String text, int x, int y, ActionListener action) {
        JButton button = new JButton(text);
        button.setFont(new Font("Consolas", Font.BOLD, 24));
        button.setForeground(ThemeManager.getButtonTextColor());
        button.setBackground(ThemeManager.getButtonColor());
        button.setFocusPainted(false);
        button.setBorderPainted(false);
        button.setBounds(x, y, 250, 70);
        button.addActionListener(action);
        button.setVisible(false);
        return button;
    }
    
    public void togglePause() {
        if (gameState == GameState.PLAYING) {
            gameState = GameState.PAUSED;
            pauseButton.setText("Resume");
        } else if (gameState == GameState.PAUSED) {
            gameState = GameState.PLAYING;
            pauseButton.setText("Pause");
        }
        repaint();
    }

    private void createParticles(int x, int y, Color color, int count) {
        for (int i = 0; i < count; i++) {
            particles.add(new Particle(x, y, color));
        }
    }
    
    private class MyKeyAdapter extends KeyAdapter {
        @Override
        public void keyPressed(KeyEvent e) {
            switch (e.getKeyCode()) {
                case KeyEvent.VK_LEFT: if (direction != 'R') direction = 'L'; break;
                case KeyEvent.VK_RIGHT: if (direction != 'L') direction = 'R'; break;
                case KeyEvent.VK_UP: if (direction != 'D') direction = 'U'; break;
                case KeyEvent.VK_DOWN: if (direction != 'U') direction = 'D'; break;
                case KeyEvent.VK_SPACE: case KeyEvent.VK_P: togglePause(); break;
                case KeyEvent.VK_T: cycleTheme(); break;
            }
        }
    }
    
    private class Particle {
        int x, y;
        Color color;
        int size;
        int life;
        double vx, vy;
        
        public Particle(int x, int y, Color color) {
            this.x = x;
            this.y = y;
            this.color = color;
            this.size = random.nextInt(8) + 4;
            this.life = random.nextInt(40) + 30;
            this.vx = random.nextDouble() * 6 - 3;
            this.vy = random.nextDouble() * 6 - 3;
        }
        
        public void update() {
            x += vx;
            y += vy;
            life--;
        }
        
        public void draw(Graphics g) {
            g.setColor(new Color(color.getRed(), color.getGreen(), color.getBlue(), 
                           Math.min(255, life * 255 / 30)));
            g.fillOval(x, y, size, size);
        }
    }
    
    private enum PowerUpType {
        SPEED_BOOST, SCORE_MULTIPLIER, INVINCIBILITY, SHRINK
    }
    
    private class PowerUp {
        int x, y;
        PowerUpType type;
        int timer;
        
        public PowerUp(int posX, int posY) {
            this.x = posX;
            this.y = posY;
            this.type = PowerUpType.values()[random.nextInt(PowerUpType.values().length)];
            this.timer = 200;
        }
        
        public void draw(Graphics g) {
            switch(type) {
                case SPEED_BOOST -> g.setColor(Color.CYAN);
                case SCORE_MULTIPLIER -> g.setColor(Color.YELLOW);
                case INVINCIBILITY -> g.setColor(Color.MAGENTA);
                case SHRINK -> g.setColor(Color.GREEN);
            }
            g.fillOval(x, y, UNIT_SIZE, UNIT_SIZE);
            
            float percent = timer / 200f;
            Graphics2D g2d = (Graphics2D) g;
            g2d.setStroke(new BasicStroke(4));
            g2d.setColor(new Color(0, 0, 0, 100));
            g2d.drawOval(x, y, UNIT_SIZE, UNIT_SIZE);
            g2d.setStroke(new BasicStroke(5));
            g2d.setColor(new Color(255, 255, 255, 150));
            g2d.drawArc(x, y, UNIT_SIZE, UNIT_SIZE, 90, (int)(360 * percent));
        }
    }
}