import javax.swing.SwingUtilities;

/**
 * Main class to start the Snake Game application.
 */
public class Main {
    public static void main(String[] args) {
        // Ensures the GUI is created and updated on the Event Dispatch Thread.
        SwingUtilities.invokeLater(GameFrame::new);
    }
}