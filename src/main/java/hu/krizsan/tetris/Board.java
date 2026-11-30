package hu.krizsan.tetris;

import java.awt.Color;
import java.awt.Point;
import java.util.Arrays;
import java.util.EnumMap;
import java.util.Map;

import hu.krizsan.tetris.Piece.RotationState;

/**
 * Stores the settled blocks and active piece, handling movement, rotation, collisions and row clearing.
 * Provides the board colors for rendering, including the ghost piece preview.
 */
public class Board {
    public static final int WIDTH = 10;
    public static final int HEIGHT = 20;
    private static final double TRANSPARENCY = 0.7;
    /** Wallkick offsets by piece type and rotation change, with positive Y pointing up. */
    private static final Map<PieceType, Map<RotationChange, Point[]>> wallkicks = new EnumMap<>(PieceType.class);

    /** Settled block colors indexed by row then column; {@link Palette#BACKGROUND} marks empty cells. */
    private final Color[][] colors = new Color[HEIGHT][WIDTH];

    /** Active piece, or {@code null} before spawning or after locking; excluded from the {@link #colors} matrix. */
    private Piece currentPiece;
    /** Active piece origin in board cells, with X increasing right and Y increasing down. */
    private final Point position = new Point();

    /** Creates an empty board and initializes the wall kick tables. */
    public Board() {
        setupWallkicks();
        reset();
    }

    public Piece getCurrentPiece() {
        return currentPiece;
    }

    /**
     * Blends a color with the board background.
     *
     * @param color foreground color
     * @param alpha foreground weight, from zero to one
     * @return blended opaque color
     * @throws IllegalArgumentException if alpha is outside zero to one
     */
    public static Color alphaBlend(Color color, double alpha) {
        if (!Double.isFinite(alpha) || alpha < 0 || alpha > 1) {
            throw new IllegalArgumentException("Alpha must be between 0 and 1.");
        }

        int red = (int) Math.round(color.getRed() * alpha + Palette.BACKGROUND.getRed() * (1 - alpha));
        int green = (int) Math.round(color.getGreen() * alpha + Palette.BACKGROUND.getGreen() * (1 - alpha));
        int blue = (int) Math.round(color.getBlue() * alpha + Palette.BACKGROUND.getBlue() * (1 - alpha));
        return new Color(red, green, blue);
    }

    /** Clears all settled blocks and removes the active piece. */
    public void reset() {
        for (Color[] row : colors) {
            Arrays.fill(row, Palette.BACKGROUND);
        }
        currentPiece = null;
        position.setLocation(0, 0);
    }

    /** Adds the active piece to the settled blocks, if a piece is present. */
    public void lock() {
        if (currentPiece != null) {
            for (int[] offset : currentPiece.getOffsets()) {
                int x = position.x + offset[0];
                int y = position.y + offset[1];
                colors[y][x] = currentPiece.getColor();
            }
            currentPiece = null;
        }
    }

    /**
     * Removes full rows and shifts the remaining rows down.
     *
     * @return number of rows removed
     */
    public int clearRows() {
        int writeRow = colors.length - 1;
        int clearedRows = 0;

        for (int readRow = colors.length - 1; readRow >= 0; readRow--) {
            if (rowClear(readRow)) {
                clearedRows++;
            } else {
                System.arraycopy(colors[readRow], 0, colors[writeRow], 0, WIDTH);
                writeRow--;
            }
        }

        for (int i = 0; i <= writeRow; i++) {
            Arrays.fill(colors[i], Palette.BACKGROUND);
        }

        return clearedRows;
    }

    /**
     * Checks whether the settled board is empty, excluding the active piece.
     *
     * @return whether every settled cell is empty
     */
    public boolean checkAllClear() {
        for (Color[] row : colors) {
            for (Color cell : row) {
                if (!Palette.BACKGROUND.equals(cell)) {
                    return false;
                }
            }
        }
        return true;
    }

    /**
     * Places a piece at the top center if its spawn cells are empty.
     *
     * @param piece piece to make active
     * @return whether spawning succeeded; failure leaves the active piece unchanged
     */
    public boolean spawnPiece(Piece piece) {
        int spawnY = 0;
        for (int[] offset : piece.getOffsets()) {
            spawnY = Math.max(spawnY, -offset[1]);
        }
        for (int[] offset : piece.getOffsets()) {
            int x = WIDTH / 2 + offset[0];
            int y = spawnY + offset[1];
            if (!Palette.BACKGROUND.equals(colors[y][x])) {
                return false;
            }
        }
        currentPiece = piece;
        position.setLocation(WIDTH / 2, spawnY);
        return true;
    }

    /**
     * Attempts to move the active piece one cell left.
     * @return whether the piece moved
     */
    public boolean left() {
        return shift(-1, 0);
    }

    /**
     * Attempts to move the active piece one cell right.
     * @return whether the piece moved
     */
    public boolean right() {
        return shift(1, 0);
    }

    /**
     * Attempts to move the active piece one cell down.
     * @return whether the piece moved
     */
    public boolean down() {
        return shift(0, 1);
    }

    /**
     * Attempts a clockwise rotation, applying the first valid wall kick.
     * @return whether the active piece rotated
     */
    public boolean cw() {
        if (currentPiece == null) {
            return false;
        }
        return rotate(currentPiece.cw());
    }

    /**
     * Attempts a counterclockwise rotation, applying the first valid wall kick.
     * @return whether the active piece rotated
     */
    public boolean ccw() {
        if (currentPiece == null) {
            return false;
        }
        return rotate(currentPiece.ccw());
    }

    /**
     * Checks a displacement of the active piece without moving it.
     *
     * @param dx horizontal displacement, positive right
     * @param dy vertical displacement, positive down
     * @return whether a block would hit a boundary or settled block
     * @throws NullPointerException if there is no active piece
     */
    public boolean hasCollision(int dx, int dy) {
        return hasCollision(currentPiece, dx, dy);
    }

    /**
     * Checks a displacement of the active piece without moving it.
     *
     * @param offset displacement in cells, with positive Y down
     * @return whether a block would hit a boundary or settled block
     * @throws NullPointerException if the offset or active piece is null
     */
    public boolean hasCollision(Point offset) {
        return hasCollision(offset.x, offset.y);
    }

    /**
     * Moves the active piece to its lowest valid position without locking it.
     *
     * @return number of cells dropped
     * @throws NullPointerException if there is no active piece
     */
    public int hardDrop() {
        int distance = calculateDropDistance();
        shift(0, distance);
        return distance;
    }

    /**
     * Calculates how far the active piece can fall without a collision.
     * @return available downward distance in cells
     */
    private int calculateDropDistance() {
        int distance = 0;

        while (!hasCollision(0, distance + 1)) {
            distance++;
        }
        return distance;
    }

    /**
     * Copies the settled board and overlays the ghost and active pieces.
     * @return independent color matrix
     */
    public Color[][] renderPiece() {
        Color[][] renderedColors = new Color[HEIGHT][];
        for (int y = 0; y < HEIGHT; y++) {
            renderedColors[y] = colors[y].clone();
        }

        if (currentPiece == null) {
            return renderedColors;
        }

        renderGhostPiece(renderedColors);

        for (int[] offset : currentPiece.getOffsets()) {
            int x = position.x + offset[0];
            int y = position.y + offset[1];
            renderedColors[y][x] = currentPiece.getColor();
        }
        return renderedColors;
    }

    /**
     * Draws the active piece's landing preview into a rendering matrix.
     * @param renderedColors destination matrix
     */
    private void renderGhostPiece(Color[][] renderedColors) {
        int distance = calculateDropDistance();
        Color ghostColor = alphaBlend(currentPiece.getColor(), 1 - TRANSPARENCY);

        for (int[] offset : currentPiece.getOffsets()) {
            int x = position.x + offset[0];
            int y = position.y + offset[1] + distance;
            renderedColors[y][x] = ghostColor;
        }
    }

    /**
     * Checks whether a settled row is full.
     * @param index row index
     * @return whether every cell in the row is occupied
     */
    private boolean rowClear(int index) {
        for (Color block : colors[index]) {
            if (Palette.BACKGROUND.equals(block)) {
                return false;
            }
        }
        return true;
    }

    /**
     * Applies a rotated piece using the first collision-free wall kick.
     * @param rotated orientation of the active piece
     * @return whether the rotation was applied
     */
    private boolean rotate(Piece rotated) {
        RotationChange change = new RotationChange(currentPiece.getRotationState(), rotated.getRotationState());
        for (Point offset : wallkicks.get(currentPiece.getType()).get(change)) {
            if (!hasCollision(rotated, offset.x, -offset.y)) {
                position.translate(offset.x, -offset.y);
                currentPiece = rotated;
                return true;
            }
        }
        return false;
    }

    /**
     * Moves the active piece if the destination is valid.
     * @param dx horizontal displacement, positive right
     * @param dy vertical displacement, positive down
     * @return whether an active piece was moved
     */
    private boolean shift(int dx, int dy) {
        if (currentPiece == null) {
            return false;
        }

        if (hasCollision(dx, dy)) {
            return false;
        }

        position.translate(dx, dy);
        return true;
    }

    /**
     * Checks a piece at a displacement from the current board origin.
     * @param piece piece to check
     * @param offset displacement in cells, with positive Y down
     * @return whether the placement hits a boundary or settled block
     */
    private boolean hasCollision(Piece piece, Point offset) {
        return hasCollision(piece, offset.x, offset.y);
    }

    /**
     * Checks a piece at a displacement from the current board origin.
     * @param piece piece to check
     * @param dx horizontal displacement, positive right
     * @param dy vertical displacement, positive down
     * @return whether the placement hits a boundary or settled block
     */
    private boolean hasCollision(Piece piece, int dx, int dy) {
        for (int[] offset : piece.getOffsets()) {
            int x = position.x + offset[0] + dx;
            int y = position.y + offset[1] + dy;
            if (x < 0 || x >= WIDTH || y < 0 || y >= HEIGHT
                    || !Palette.BACKGROUND.equals(colors[y][x])) {
                return true;
            }
        }

        return false;
    }

    /** Initializes wall kick offsets for each piece type and rotation change. */
    private void setupWallkicks() {
        Map<RotationChange, Point[]> standardKicks = Map.of(
            new RotationChange(RotationState.DOWN, RotationState.RIGHT),
            new Point[] {new Point(0, 0), new Point(-1, 0), new Point(-1, 1), new Point(0, -2), new Point(-1, -2)},
            new RotationChange(RotationState.RIGHT, RotationState.DOWN),
            new Point[] {new Point(0, 0), new Point(1, 0), new Point(1, -1), new Point(0, 2), new Point(1, 2)},
            new RotationChange(RotationState.RIGHT, RotationState.UP),
            new Point[] {new Point(0, 0), new Point(1, 0), new Point(1, -1), new Point(0, 2), new Point(1, 2)},
            new RotationChange(RotationState.UP, RotationState.RIGHT),
            new Point[] {new Point(0, 0), new Point(-1, 0), new Point(-1, 1), new Point(0, -2), new Point(-1, -2)},
            new RotationChange(RotationState.UP, RotationState.LEFT),
            new Point[] {new Point(0, 0), new Point(1, 0), new Point(1, 1), new Point(0, -2), new Point(1, -2)},
            new RotationChange(RotationState.LEFT, RotationState.UP),
            new Point[] {new Point(0, 0), new Point(-1, 0), new Point(-1, -1), new Point(0, 2), new Point(-1, 2)},
            new RotationChange(RotationState.LEFT, RotationState.DOWN),
            new Point[] {new Point(0, 0), new Point(-1, 0), new Point(-1, -1), new Point(0, 2), new Point(-1, 2)},
            new RotationChange(RotationState.DOWN, RotationState.LEFT),
            new Point[] {new Point(0, 0), new Point(1, 0), new Point(1, 1), new Point(0, -2), new Point(1, -2)}
        );
        for (PieceType type : new PieceType[] {PieceType.J, PieceType.L, PieceType.S, PieceType.T, PieceType.Z}) {
            wallkicks.put(type, standardKicks);
        }

        wallkicks.put(PieceType.O, Map.of(
            new RotationChange(RotationState.DOWN, RotationState.RIGHT),
            new Point[] {new Point(0, 0)},
            new RotationChange(RotationState.RIGHT, RotationState.DOWN),
            new Point[] {new Point(0, 0)},
            new RotationChange(RotationState.RIGHT, RotationState.UP),
            new Point[] {new Point(0, 0)},
            new RotationChange(RotationState.UP, RotationState.RIGHT),
            new Point[] {new Point(0, 0)},
            new RotationChange(RotationState.UP, RotationState.LEFT),
            new Point[] {new Point(0, 0)},
            new RotationChange(RotationState.LEFT, RotationState.UP),
            new Point[] {new Point(0, 0)},
            new RotationChange(RotationState.LEFT, RotationState.DOWN),
            new Point[] {new Point(0, 0)},
            new RotationChange(RotationState.DOWN, RotationState.LEFT),
            new Point[] {new Point(0, 0)}
        ));

        wallkicks.put(PieceType.I, Map.of(
            new RotationChange(RotationState.DOWN, RotationState.RIGHT),
            new Point[] {new Point(0, 0), new Point(-2, 0), new Point(1, 0), new Point(-2, -1), new Point(1, 2)},
            new RotationChange(RotationState.RIGHT, RotationState.DOWN),
            new Point[] {new Point(0, 0), new Point(2, 0), new Point(-1, 0), new Point(2, 1), new Point(-1, -2)},
            new RotationChange(RotationState.RIGHT, RotationState.UP),
            new Point[] {new Point(0, 0), new Point(-1, 0), new Point(2, 0), new Point(-1, 2), new Point(2, -1)},
            new RotationChange(RotationState.UP, RotationState.RIGHT),
            new Point[] {new Point(0, 0), new Point(1, 0), new Point(-2, 0), new Point(1, -2), new Point(-2, 1)},
            new RotationChange(RotationState.UP, RotationState.LEFT),
            new Point[] {new Point(0, 0), new Point(2, 0), new Point(-1, 0), new Point(2, 1), new Point(-1, -2)},
            new RotationChange(RotationState.LEFT, RotationState.UP),
            new Point[] {new Point(0, 0), new Point(-2, 0), new Point(1, 0), new Point(-2, -1), new Point(1, 2)},
            new RotationChange(RotationState.LEFT, RotationState.DOWN),
            new Point[] {new Point(0, 0), new Point(1, 0), new Point(-2, 0), new Point(1, -2), new Point(-2, 1)},
            new RotationChange(RotationState.DOWN, RotationState.LEFT),
            new Point[] {new Point(0, 0), new Point(-1, 0), new Point(2, 0), new Point(-1, 2), new Point(2, -1)}
        ));
    }
}
