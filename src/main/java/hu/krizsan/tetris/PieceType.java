package hu.krizsan.tetris;

import java.awt.Color;

/**
 * Defines the initial block offsets and display color of each of the seven Tetris piece types.
 */
public enum PieceType {
    I(new int[][] {
        {-1, 0}, {0, 0}, {1, 0}, {2, 0}
    }, Palette.I_PIECE),

    O(new int[][] {
        {0, 0}, {1, 0}, {0, 1}, {1, 1}
    }, Palette.O_PIECE),

    T(new int[][] {
        {-1, 0}, {0, 0}, {1, 0}, {0, 1}
    }, Palette.T_PIECE),

    S(new int[][] {
        {0, 0}, {1, 0}, {-1, 1}, {0, 1}
    }, Palette.S_PIECE),

    Z(new int[][] {
        {-1, 0}, {0, 0}, {0, 1}, {1, 1}
    }, Palette.Z_PIECE),

    J(new int[][] {
        {-1, 0}, {0, 0}, {1, 0}, {-1, -1}
    }, Palette.J_PIECE),

    L(new int[][] {
        {-1, 0}, {0, 0}, {1, 0}, {1, -1}
    }, Palette.L_PIECE);

    /** Initial block coordinates relative to the piece origin, as X/Y pairs with positive Y down. */
    private final int[][] offsets;
    private final Color color;

    /**
     * Defines a piece type's initial geometry and display color.
     * @param offsets initial X/Y coordinate pairs, with positive Y down
     * @param color display color
     */
    PieceType(int[][] offsets, Color color) {
        this.offsets = offsets;
        this.color = color;
    }

    public Color getColor() {
        return color;
    }

    /**
     * Copies the initial block coordinates relative to the piece origin.
     * @return X/Y coordinate pairs, with positive Y down
     */
    public int[][] getOffsets() {
        int[][] copy = new int[offsets.length][2];

        for (int i = 0; i < offsets.length; i++) {
            copy[i] = offsets[i].clone();
        }

        return copy;
    }
}
