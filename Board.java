import javax.swing.*;
import java.awt.*;
import java.awt.event.*;

/*
 * Board = the actual GAME
 * JFrame only hosts it
 * JPanel is where drawing + input + game loop happen
 */
public class Board extends JPanel implements ActionListener {

    // ===== GAME CONFIG (change once, affects whole game) =====
    private final int B_WIDTH = 400;     // board width in pixels
    private final int B_HEIGHT = 400;    // board height in pixels
    private final int DOT_SIZE = 10;     // size of one snake segment (grid unit)
    private final int ALL_DOTS = 1600;   // max snake length (400*400 / 10*10)
    private final int DELAY = 140;       // game speed (lower = faster)

    // ===== SNAKE DATA STRUCTURE =====
    // x[i], y[i] together represent ONE segment of snake
    // index 0 = head, rest = body
    private final int[] x = new int[ALL_DOTS];
    private final int[] y = new int[ALL_DOTS];
    private int dots;                   // current snake length

    // ===== APPLE POSITION =====
    private int apple_x;
    private int apple_y;

    // ===== DIRECTION FLAGS =====
    // only ONE of these should be true at a time
    // snake starts moving RIGHT
    private boolean left = false;
    private boolean right = true;
    private boolean up = false;
    private boolean down = false;

    // ===== GAME STATE =====
    private boolean inGame = true;       // false → game over screen

    // ===== GAME LOOP =====
    private Timer timer;                 // Swing timer = heartbeat of game

    // ===== GAME ASSETS =====
    private Image body;
    private Image head;
    private Image apple;

    /*
     * Constructor
     * Called automatically when Board is added to JFrame
     */
    public Board() {
        initBoard();
    }

    /*
     * Sets up board properties + starts game
     */
    private void initBoard() {

        addKeyListener(new TAdapter());
        // without this, arrow keys WILL NOT WORK

        setBackground(Color.black);       // classic snake background
        setFocusable(true);               // must be focusable to receive key events
        setPreferredSize(new Dimension(B_WIDTH, B_HEIGHT));
        // JFrame.pack() uses this size

        loadImages();                     // load assets ONCE
        initGame();                       // initialize snake + timer
    }

    /*
     * Load images only once (never inside paintComponent)
     */
    private void loadImages() {
        body = new ImageIcon("src/resources/dot.png").getImage();
        head = new ImageIcon("src/resources/head.png").getImage();
        apple = new ImageIcon("src/resources/apple.png").getImage();
    }

    /*
     * Initialize game state
     */
    private void initGame() {
        dots = 3;                         // snake starts with 3 segments

        // place snake horizontally
        for (int i = 0; i < dots; i++) {
            x[i] = 100 - i * DOT_SIZE;    // body follows head
            y[i] = 100;
        }

        locateApple();                    // random apple position

        // Swing game loop (fires actionPerformed every DELAY ms)
        timer = new Timer(DELAY, this);
        timer.start();
    }

    /*
     * Called automatically by Swing whenever repaint() is invoked
     */
    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);          // clears previous frame
        doDrawing(g);
    }

    /*
     * Draws game frame
     */
    private void doDrawing(Graphics g) {

        if (inGame) {

            // draw apple first (background object)
            g.drawImage(apple, apple_x, apple_y, this);

            // draw snake
            for (int i = 0; i < dots; i++) {
                if (i == 0) {
                    g.drawImage(head, x[i], y[i], this); // head
                } else {
                    g.drawImage(body, x[i], y[i], this); // body
                }
            }

            Toolkit.getDefaultToolkit().sync(); // smooth animation (Linux fix)

        } else {
            gameOver(g);
        }
    }

    /*
     * Game Over screen
     */
    private void gameOver(Graphics g) {
        String msg = "Game Over";
        int score = (dots - 3) * 100;      // score based on growth

        Font font = new Font("Arial", Font.BOLD, 16);
        FontMetrics metrics = getFontMetrics(font);

        g.setColor(Color.white);
        g.setFont(font);

        // center text horizontally
        g.drawString(msg,
                (B_WIDTH - metrics.stringWidth(msg)) / 2,
                B_HEIGHT / 2 - 10);

        g.drawString("Score: " + score,
                (B_WIDTH - metrics.stringWidth("Score: " + score)) / 2,
                B_HEIGHT / 2 + 15);
    }

    /*
     * Checks if snake eats apple
     */
    private void checkApple() {
        if (x[0] == apple_x && y[0] == apple_y) {
            dots++;                       // snake grows
            locateApple();                // new apple
        }
    }

    /*
     * Core snake movement logic
     * THIS LOOP CREATES THE "SNAKE EFFECT"
     */
    private void move() {

        // body follows previous segment
        for (int i = dots; i > 0; i--) {
            x[i] = x[i - 1];
            y[i] = y[i - 1];
        }

        // move head based on direction
        if (left)  x[0] -= DOT_SIZE;
        if (right) x[0] += DOT_SIZE;
        if (up)    y[0] -= DOT_SIZE;
        if (down)  y[0] += DOT_SIZE;
    }

    /*
     * Collision detection:
     * 1. snake hits itself
     * 2. snake hits wall
     */
    private void checkCollision() {

        // self-collision
        for (int i = dots; i > 0; i--) {
            if (i > 4 && x[0] == x[i] && y[0] == y[i]) {
                inGame = false;
            }
        }

        // wall collision
        if (x[0] >= B_WIDTH || x[0] < 0 ||
                y[0] >= B_HEIGHT || y[0] < 0) {
            inGame = false;
        }

        // stop game loop
        if (!inGame) {
            timer.stop();
        }
    }

    /*
     * Places apple randomly on grid
     * Multiplying by DOT_SIZE keeps alignment perfect
     */
    private void locateApple() {
        int r = (int) (Math.random() * (B_WIDTH / DOT_SIZE));
        apple_x = r * DOT_SIZE;

        r = (int) (Math.random() * (B_HEIGHT / DOT_SIZE));
        apple_y = r * DOT_SIZE;
    }

    /*
     * GAME LOOP EXECUTION ORDER:
     * checkApple → checkCollision → move → repaint
     */
    @Override
    public void actionPerformed(ActionEvent e) {
        if (inGame) {
            checkApple();
            checkCollision();
            move();
        }
        repaint(); // triggers paintComponent()
    }

    /*
     * Keyboard input handler
     * Prevents instant reverse direction
     */
    private class TAdapter extends KeyAdapter {

        @Override
        public void keyPressed(KeyEvent e) {
            int key = e.getKeyCode();

            if (key == KeyEvent.VK_LEFT && !right) {
                left = true;
                up = down = false;
            }

            if (key == KeyEvent.VK_RIGHT && !left) {
                right = true;
                up = down = false;
            }

            if (key == KeyEvent.VK_UP && !down) {
                up = true;
                left = right = false;
            }

            if (key == KeyEvent.VK_DOWN && !up) {
                down = true;
                left = right = false;
            }
        }
    }
}
