import java.util.prefs.Preferences;

public class ScoreManager {
    private static final String HIGH_SCORE_KEY = "highScore";
    private int highScore;
    
    public ScoreManager() {
        highScore = loadHighScore();
    }
    
    public int getHighScore() {
        return highScore;
    }
    
    public void saveScore(int score) {
        if (score > highScore) {
            highScore = score;
            saveHighScore(highScore);
        }
    }
    
    private int loadHighScore() {
        Preferences prefs = Preferences.userNodeForPackage(ScoreManager.class);
        return prefs.getInt(HIGH_SCORE_KEY, 0);
    }
    
    private void saveHighScore(int score) {
        Preferences prefs = Preferences.userNodeForPackage(ScoreManager.class);
        prefs.putInt(HIGH_SCORE_KEY, score);
    }
}