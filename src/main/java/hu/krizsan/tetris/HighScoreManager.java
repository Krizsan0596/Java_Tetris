package hu.krizsan.tetris;

import java.io.IOException;
import java.util.LinkedList;
import java.util.ListIterator;

/**
 * Maintains a leaderboard of up to {@code MAX_SCORES} scores in descending order.
 * Persists changes and notifies the table model when scores are added or cleared.
 */
public final class HighScoreManager {
    private static final int MAX_SCORES = 10;

    /** Reads and writes the serialized leaderboard. */
    private static FileManager fm = new FileManager();

    /** Table model backed by this manager and notified when the leaderboard changes. */
    private final HighScoreTable hst;

    /** Leaderboard entries in descending score order, shared with the table model. */
    public LinkedList<Score> scores = new LinkedList<>();

    /**
     * Loads the leaderboard and creates its table model.
     *
     * @throws ClassCastException if saved data has the wrong type and replacement is declined
     * @throws ClassNotFoundException if a saved class cannot be resolved and replacement is declined
     * @throws IOException if the save cannot be read and replacement is declined
     */
    public HighScoreManager() throws ClassCastException, ClassNotFoundException, IOException {
        scores = fm.load();
        hst = new HighScoreTable(this);
    }

    public HighScoreTable getTable() {
        return hst;
    }

    /** Removes all entries, saves the empty leaderboard and refreshes the table. */
    public void clear() {
        scores.clear();
        fm.save(scores);
        hst.fireTableDataChanged();
    }

    /**
     * Inserts a qualifying score in descending order, saves and refreshes the table.
     * Equal scores follow existing entries; the lowest entry is removed if necessary.
     *
     * @param score entry to insert
     * @return whether the entry was accepted into the leaderboard
     */
    public boolean add(Score score) {
        ListIterator<Score> it = this.scores.listIterator();
        
        while (it.hasNext()) {
            if (score.compareTo(it.next()) > 0) {
                it.previous();
                break;
            }
        }

        if (!it.hasNext() && scores.size() >= MAX_SCORES) {
            return false;
        }

        it.add(score);

        if (scores.size() > MAX_SCORES) {
            scores.removeLast();
        }

        fm.save(scores);
        hst.fireTableDataChanged();
        return true;
    }
}
