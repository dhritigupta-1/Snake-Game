import java.io.File;
import javax.swing.*;

public class GameFrame extends JFrame {

    private StartMenuPanel startMenuPanel;

    public GameFrame() {
        setTitle("Snake Game - Enhanced Edition");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setResizable(false);
        
        try {
        java.net.URL iconUrl = getClass().getClassLoader().getResource("snake_icon.png");
        
        // If not found in resources, try root folder
        if (iconUrl == null) {
            iconUrl = getClass().getResource("/snake_icon.png");
        }
        
        // If still not found, try file system
        if (iconUrl == null && new File("snake_icon.png").exists()) {
            iconUrl = new File("snake_icon.png").toURI().toURL();
        }
        
        if (iconUrl != null) {
            ImageIcon icon = new ImageIcon(iconUrl);
            setIconImage(icon.getImage());
        } else {
            System.out.println("Note: Using default Java icon (couldn't load snake_icon.png)");
        }
    } catch (Exception e) {
        System.out.println("Icon loading error: " + e.getMessage());
    }

        startMenuPanel = new StartMenuPanel(this);
        add(startMenuPanel);

        pack();
        setLocationRelativeTo(null);
        setVisible(true);
    }

    // Overloaded method without mode parameter (defaults to CLASSIC)
    public void startGame(Difficulty difficulty) {
        startGame(difficulty, GamePanel.GameMode.CLASSIC);
    }

    // Main method with both difficulty and mode parameters
    public void startGame(Difficulty difficulty, GamePanel.GameMode mode) {
        // Create GamePanel with both parameters
        GamePanel gamePanel = new GamePanel(this, difficulty, mode);
        setContentPane(gamePanel);
        pack();
        setExtendedState(JFrame.MAXIMIZED_BOTH);
        revalidate();
        gamePanel.requestFocusInWindow();
    }

    public void showMenu() {
        if (startMenuPanel == null) {
            startMenuPanel = new StartMenuPanel(this);
        }
        setContentPane(startMenuPanel);
        revalidate();
        repaint();
    }
}