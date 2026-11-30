package hu.krizsan.tetris;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

/**
 * Supplies random piece types by shuffling all seven types into a bag.
 * Refills the bag after every type has been drawn.
 */
public class PieceBag {
    /** Piece types in draw order; refilled with a shuffled set of all seven types when empty. */
    private final List<PieceType> pieces = new ArrayList<>(7);

    /** Creates a bag containing all seven piece types in random order. */
    public PieceBag() {
        refill();
    }

    /** Discards the remaining pieces and starts a freshly shuffled bag. */
    public void reset() {
        pieces.clear();
        refill();
    }

    /**
     * Draws the next type and refills the bag if it becomes empty.
     * @return next piece type in the shuffled order
     */
    public PieceType pop() {
        PieceType piece = pieces.remove(0);
        if (pieces.isEmpty()) {
            refill();
        }
        return piece;
    }

    /** Adds all seven types and shuffles the bag. */
    private void refill() {
        pieces.addAll(Arrays.asList(PieceType.values()));
        Collections.shuffle(pieces);
    }
}
