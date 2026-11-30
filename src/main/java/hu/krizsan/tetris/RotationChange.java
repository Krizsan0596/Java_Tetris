package hu.krizsan.tetris;

import hu.krizsan.tetris.Piece.RotationState;

/**
 * Pairs the orientations before and after a rotation to identify the correct wall kick offsets.
 */
public record RotationChange(RotationState before, RotationState after) {
}
