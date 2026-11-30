package hu.krizsan.tetris;

import java.awt.Color;

/**
 * Defines the shared colors used for the board, labels and Tetris pieces.
 */
public final class Palette {
    public static final Color BACKGROUND = new Color(48, 52, 70);
    public static final Color LABEL = new Color(198, 208, 245);
    public static final Color HOLD_UNAVAILABLE = new Color(231, 130, 132);

    public static final Color I_PIECE = new Color(153, 209, 219);
    public static final Color O_PIECE = new Color(229, 200, 144);
    public static final Color T_PIECE = new Color(202, 158, 230);
    public static final Color S_PIECE = new Color(166, 209, 137);
    public static final Color Z_PIECE = new Color(231, 130, 132);
    public static final Color J_PIECE = new Color(140, 170, 238);
    public static final Color L_PIECE = new Color(239, 159, 118);

    private Palette() {
    }
}
