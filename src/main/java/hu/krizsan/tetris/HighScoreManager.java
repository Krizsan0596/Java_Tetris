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

    public HighScoreManager() throws ClassCastException, ClassNotFoundException, IOException {
        scores = fm.load();
        hst = new HighScoreTable(this);
    }

    public HighScoreTable getTable() {
        return hst;
    }

    public void clear() {
        scores.clear();
        fm.save(scores);
        hst.fireTableDataChanged();
    }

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
