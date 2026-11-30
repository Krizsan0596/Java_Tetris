package hu.krizsan.tetris;

import java.awt.Color;
import java.awt.Dimension;
import java.awt.Graphics;

import javax.swing.ActionMap;
import javax.swing.InputMap;
import javax.swing.JPanel;

/**
 * Draws the board, active piece and ghost piece in a Swing panel.
 * Exposes the input and action maps used for game controls.
 */
public final class GamePanel extends JPanel {
    /** Width and height of one board cell in pixels. */
    private static final int BLOCK_SIZE = 25;

    private final Board board;
    /** Keyboard bindings for controlling the game; set in {@link GameManager#keybindsSetup}. */
    private final InputMap gameInputMap;
    private final ActionMap gameActionMap;

    /**
     * Creates a board panel with keyboard maps active while its window has focus.
     * @param board board to display
     */
    public GamePanel(Board board) {
        this.board = board;
        gameInputMap = getInputMap(WHEN_IN_FOCUSED_WINDOW);
        gameActionMap = getActionMap();
        setPreferredSize(new Dimension(BLOCK_SIZE * Board.WIDTH, BLOCK_SIZE * Board.HEIGHT));
        setBackground(Palette.BACKGROUND);
    }

    public Board getBoard() {
        return board;
    }

    public InputMap getGameInputMap() {
        return gameInputMap;
    }

    public ActionMap getGameActionMap() {
        return gameActionMap;
    }

    /**
     * Paints the settled blocks, ghost preview and active piece.
     * @param g graphics context to draw into
     */
    @Override 
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);

        Color[][] colors = board.renderPiece();
        for (int x = 0; x < Board.WIDTH; x++) {
            for (int y = 0; y < Board.HEIGHT; y++) {
                g.setColor(colors[y][x]);
                g.fillRect(x * BLOCK_SIZE, y * BLOCK_SIZE, BLOCK_SIZE, BLOCK_SIZE);
            }
        }
    }
}
