package hu.krizsan.tetris;

/**
 * Tracks the current score and level based on cleared rows.
 * Awards points for drops, row clears, combos, consecutive Tetrises and all clears.
 */
public class ScoreManager {
    /** Base row-clear points indexed by rows cleared at once. */
    private static final int[] SCORES = {0, 100, 300, 500, 800};
    /** Base all-clear bonuses indexed by rows cleared, before level and consecutive-Tetris adjustments. */
    private static final int[] ALL_CLEAR_SCORES = {0, 800, 1200, 1800, 2000};

    private int score = 0;
    /** Total rows cleared this game; every ten rows increases the level by one. */
    private int rowsCleared = 0;
    /** Whether the most recent nonzero row clear was a Tetris. */
    private boolean lastTetris;
    /** Back-to-back row-clear count: {@code -1} before a streak. */
    private int combo = -1;

    /** Resets points, cleared rows and bonus streaks for a new game. */
    public void reset() {
        score = 0;
        rowsCleared = 0;
        lastTetris = false;
        combo = -1;
    }

    public int getScore() {
        return score;
    }

    /**
     * Calculates the level, starting at one and increasing every ten cleared rows.
     * @return current level
     */
    public int getLevel() {
        return rowsCleared / 10 + 1;
    }

    /** Awards one point for a cell moved by soft drop. */
    public void addSoftDrop() {
        score++;
    }

    /**
     * Awards two points per cell moved by hard drop.
     * @param distance number of cells dropped
     */
    public void addHardDrop(int distance) {
        score += 2 * distance;
    }

    /**
     * Updates points, streaks and level without an all-clear bonus.
     * @param cleared rows cleared by one piece, from zero to four
     * @throws ArrayIndexOutOfBoundsException if cleared is outside zero to four
     */
    public void clearRows(int cleared) {
        clearRows(cleared, false);
    }

    /**
     * Scores a row clear using the current level, then updates the cleared-row total.
     * Applies combo, consecutive-Tetris and all-clear bonuses when applicable.
     *
     * @param cleared rows cleared by one piece, from zero to four
     * @param allClear whether the settled board is empty after clearing
     * @throws ArrayIndexOutOfBoundsException if cleared is outside zero to four
     */
    public void clearRows(int cleared, boolean allClear) {
        int level = getLevel();
        if (cleared == 0) {
            combo = -1;
        } else {
            combo++;
            score += level * combo * 50;
        }

        score += level * SCORES[cleared];

        if (cleared == 4 && lastTetris) {
            score += level * SCORES[cleared] / 2;
        }
        if (cleared > 0) {
            if (allClear) {
                int bonus = cleared == 4 && lastTetris ? 3200 : ALL_CLEAR_SCORES[cleared];
                score += level * bonus;
            }
            lastTetris = cleared == 4;
        }

        rowsCleared += cleared;
    }
}
