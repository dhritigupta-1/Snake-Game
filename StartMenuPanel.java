import java.awt.*;
import java.awt.event.ActionListener;
import javax.swing.*;

public class StartMenuPanel extends JPanel {

    private final GameFrame gameFrame;
    private final ScoreManager scoreManager;
    private float hue = 0f;
    private final Point[] stars = new Point[50];

    public StartMenuPanel(GameFrame frame) {
        this.gameFrame = frame;
        this.scoreManager = new ScoreManager();
        
        for (int i = 0; i < stars.length; i++) {
            stars[i] = new Point((int)(Math.random() * 700), (int)(Math.random() * 600));
        }
        
        setPreferredSize(new Dimension(700, 600));
        setLayout(new GridBagLayout());

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.gridwidth = GridBagConstraints.REMAINDER;
        gbc.insets = new Insets(10, 10, 10, 10);
        gbc.anchor = GridBagConstraints.CENTER;

        JLabel titleLabel = new JLabel("SNAKE");
        titleLabel.setFont(new Font("Consolas", Font.BOLD, 90));
        titleLabel.setForeground(Color.WHITE);
        add(titleLabel, gbc);

        JLabel highScoreLabel = new JLabel("High Score: " + scoreManager.getHighScore());
        highScoreLabel.setFont(new Font("Consolas", Font.BOLD, 24));
        highScoreLabel.setForeground(Color.YELLOW);
        gbc.insets = new Insets(0, 10, 20, 10);
        add(highScoreLabel, gbc);

        JLabel subtitleLabel = new JLabel("Select Difficulty");
        subtitleLabel.setFont(new Font("Consolas", Font.PLAIN, 28));
        subtitleLabel.setForeground(Color.LIGHT_GRAY);
        gbc.insets = new Insets(0, 10, 10, 10);
        add(subtitleLabel, gbc);

        gbc.insets = new Insets(10, 10, 10, 10);

        add(createStyledButton("Easy", e -> gameFrame.startGame(Difficulty.EASY)), gbc);
        add(createStyledButton("Medium", e -> gameFrame.startGame(Difficulty.MEDIUM)), gbc);
        add(createStyledButton("Hard", e -> gameFrame.startGame(Difficulty.HARD)), gbc);
        
        JLabel modeLabel = new JLabel("Game Modes");
        modeLabel.setFont(new Font("Consolas", Font.PLAIN, 24));
        modeLabel.setForeground(Color.LIGHT_GRAY);
        gbc.insets = new Insets(20, 10, 5, 10);
        add(modeLabel, gbc);
        
        gbc.insets = new Insets(5, 10, 5, 10);
        add(createModeButton("Classic", Color.GREEN, 
            e -> gameFrame.startGame(Difficulty.MEDIUM, GamePanel.GameMode.CLASSIC)), gbc);
        add(createModeButton("Time Attack", Color.YELLOW, 
            e -> gameFrame.startGame(Difficulty.MEDIUM, GamePanel.GameMode.TIME_ATTACK)), gbc);
        add(createModeButton("Walls", Color.CYAN, 
            e -> gameFrame.startGame(Difficulty.MEDIUM, GamePanel.GameMode.WALLS)), gbc);
        add(createModeButton("Reverse", Color.MAGENTA, 
            e -> gameFrame.startGame(Difficulty.MEDIUM, GamePanel.GameMode.REVERSE)), gbc);
        add(createModeButton("Zen", new Color(100, 200, 255), 
            e -> gameFrame.startGame(Difficulty.MEDIUM, GamePanel.GameMode.ZEN)), gbc);
        
        JButton quitButton = createStyledButton("Quit", e -> System.exit(0));
        gbc.insets = new Insets(20, 10, 10, 10);
        add(quitButton, gbc);

        Timer animationTimer = new Timer(50, e -> {
            hue += 0.005f;
            if (hue > 1f) hue = 0f;
            repaint();
        });
        animationTimer.start();
    }

    private JButton createStyledButton(String text, ActionListener action) {
        JButton button = new JButton(text);
        button.setFont(new Font("Consolas", Font.BOLD, 24));
        button.setForeground(Color.WHITE);
        button.setBackground(new Color(0, 153, 51));
        button.setFocusPainted(false);
        button.setBorderPainted(false);
        button.setPreferredSize(new Dimension(250, 70));
        button.addActionListener(action);
        
        button.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseEntered(java.awt.event.MouseEvent evt) {
                button.setBackground(new Color(0, 200, 70));
            }
            public void mouseExited(java.awt.event.MouseEvent evt) {
                button.setBackground(new Color(0, 153, 51));
            }
        });
        
        return button;
    }
    
    private JButton createModeButton(String text, Color color, ActionListener action) {
        JButton button = new JButton(text);
        button.setFont(new Font("Consolas", Font.BOLD, 20));
        button.setForeground(Color.WHITE);
        button.setBackground(color.darker());
        button.setFocusPainted(false);
        button.setBorderPainted(false);
        button.setPreferredSize(new Dimension(200, 50));
        button.addActionListener(action);
        
        button.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseEntered(java.awt.event.MouseEvent evt) {
                button.setBackground(color);
            }
            public void mouseExited(java.awt.event.MouseEvent evt) {
                button.setBackground(color.darker());
            }
        });
        
        return button;
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2d = (Graphics2D) g;
        
        Color color1 = Color.getHSBColor(hue, 0.8f, 0.3f);
        Color color2 = Color.getHSBColor(hue + 0.3f, 0.8f, 0.6f);
        GradientPaint gp = new GradientPaint(0, 0, color1, getWidth(), getHeight(), color2);
        g2d.setPaint(gp);
        g2d.fillRect(0, 0, getWidth(), getHeight());
        
        g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        for (Point star : stars) {
            float alpha = 0.2f + (float) Math.abs(Math.sin(System.currentTimeMillis() / 1000.0 + star.x)) * 0.8f;
            g2d.setColor(new Color(255, 255, 255, (int)(alpha * 255)));
            g2d.fillOval(star.x, star.y, 3, 3);
        }
        
        g2d.setStroke(new BasicStroke(2));
        g2d.setColor(new Color(255, 255, 255, 20));
        for (int i = 0; i < 20; i++) {
            int x = (int) (Math.sin(System.currentTimeMillis() / 2000.0 + i) * 150 + 350);
            int y = (int) (Math.cos(System.currentTimeMillis() / 2500.0 + i) * 150 + 300);
            g2d.drawOval(x - i*8, y - i*8, i*16, i*16);
        }
    }
}