import java.awt.Color;

public class ThemeManager {
    public enum Theme {
        DEFAULT(new Color(50, 50, 50), new Color(100, 200, 100), new Color(200, 50, 50), 
                new Color(255, 215, 0), new Color(150, 150, 150), Color.WHITE, Color.RED),
        DARK(new Color(20, 20, 20), new Color(0, 150, 0), new Color(150, 0, 0),
                new Color(255, 165, 0), new Color(80, 80, 80), Color.LIGHT_GRAY, new Color(200, 0, 0)),
        RETRO(new Color(0, 0, 0), new Color(0, 255, 0), new Color(255, 0, 0),
                Color.YELLOW, new Color(100, 100, 100), Color.WHITE, Color.RED),
        OCEAN(new Color(0, 20, 40), new Color(0, 200, 255), new Color(255, 100, 100),
                new Color(255, 255, 0), new Color(0, 100, 150), Color.WHITE, new Color(255, 50, 50));
        
        private final Color backgroundColor;
        private final Color snakeColor;
        private final Color appleColor;
        private final Color goldenAppleColor;
        private final Color obstacleColor;
        private final Color textColor;
        private final Color gameOverColor;
        
        Theme(Color bg, Color snake, Color apple, Color goldenApple, Color obstacle, Color text, Color gameOver) {
            this.backgroundColor = bg;
            this.snakeColor = snake;
            this.appleColor = apple;
            this.goldenAppleColor = goldenApple;
            this.obstacleColor = obstacle;
            this.textColor = text;
            this.gameOverColor = gameOver;
        }
    }
    
    private static Theme currentTheme = Theme.DEFAULT;
    
    public static Theme getCurrentTheme() {
        return currentTheme;
    }
    
    public static void setTheme(Theme theme) {
        currentTheme = theme;
    }
    
    public static Color getBackgroundColor() {
        return currentTheme.backgroundColor;
    }
    
    public static Color getSnakeBodyColor() {
        return currentTheme.snakeColor;
    }
    
    public static Color getAppleColor() {
        return currentTheme.appleColor;
    }
    
    public static Color getGoldenAppleColor() {
        return currentTheme.goldenAppleColor;
    }
    
    public static Color getObstacleColor() {
        return currentTheme.obstacleColor;
    }
    
    public static Color getTextColor() {
        return currentTheme.textColor;
    }
    
    public static Color getGameOverColor() {
        return currentTheme.gameOverColor;
    }
    
    public static Color getButtonColor() {
        return new Color(0, 153, 51);
    }
    
    public static Color getButtonTextColor() {
        return Color.WHITE;
    }
    
    public static Color getPauseTextColor() {
        return Color.WHITE;
    }
    
    public static Color getHighlightColor() {
        return Color.YELLOW;
    }
}