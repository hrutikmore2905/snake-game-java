import javax.swing.*;
import java.awt.*;

/*
 * SnakeGame = WINDOW (container only)
 * IMPORTANT:
 * - This class does NOT contain game logic
 * - It only creates and shows the UI
 *
 * Interview line:
 * "Game logic is separated into a JPanel (Board)"
 */
public class SnakeGame extends JFrame {

    /*
     * Constructor
     * Automatically called when new SnakeGame() is created
     */
    public SnakeGame() {
        initUI();   // delegate UI setup to a method (clean design)
    }

    /*
     * Initializes the JFrame (window)
     */
    private void initUI() {

        add(new Board());
        // Board is a JPanel
        // This is where the game is drawn and updated
        // JFrame just HOSTS it

        setResizable(false);
        // Prevents resizing → important for grid-based games
        // Avoids coordinate bugs

        pack();
        // Sizes the window based on Board's preferred size
        // Uses setPreferredSize() from Board

        setTitle("Snake Game");
        // Window title (small detail, but professional)

        setLocationRelativeTo(null);
        // Centers window on screen

        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        // Closing window exits the JVM
    }

    /*
     * Application entry point
     * JVM starts execution here
     */
    public static void main(String[] args) {

        EventQueue.invokeLater(() -> {
            // Ensures Swing UI is created on Event Dispatch Thread (EDT)
            // VERY IMPORTANT for thread safety in Swing

            new SnakeGame().setVisible(true);
            // Creates window and makes it visible
        });
    }
}
