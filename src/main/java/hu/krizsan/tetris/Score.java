package hu.krizsan.tetris;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * Stores a player's name, score and timestamp as a serializable leaderboard entry.
 * Compares entries by their score.
 */
public class Score implements Comparable<Score>, Serializable{
    private final String name;
    private final int score;
    /** Local date and time when this leaderboard entry was created. */
    private final LocalDateTime time;

    public Score(String name, int score) {
        this.name = name;
        this.score = score;
        this.time = LocalDateTime.now();
    }

    public String getName() {
        return name;
    }

    public int getScore() {
        return score;
    }

    public LocalDateTime getTime() {
        return time;
    }

    @Override 
    public int compareTo(Score other) {
        return Integer.compare(this.score, other.score);
    }
}
