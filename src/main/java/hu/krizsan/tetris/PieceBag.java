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

    public PieceBag() {
        refill();
    }

    public void reset() {
        pieces.clear();
        refill();
    }

    public PieceType pop() {
        PieceType piece = pieces.remove(0);
        if (pieces.isEmpty()) {
            refill();
        }
        return piece;
    }

    private void refill() {
        pieces.addAll(Arrays.asList(PieceType.values()));
        Collections.shuffle(pieces);
    }
}
