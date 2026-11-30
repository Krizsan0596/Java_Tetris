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

    /**
     * Creates a leaderboard entry timestamped with the current local time.
     * @param name player name
     * @param score points earned
     */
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

    /**
     * Compares scores by numeric value in ascending order.
     * @param other score to compare with
     * @return a negative value, zero, or a positive value if this score is
     *         lower than, equal to, or higher than the other score
     */
    @Override 
    public int compareTo(Score other) {
        return Integer.compare(this.score, other.score);
    }
}
