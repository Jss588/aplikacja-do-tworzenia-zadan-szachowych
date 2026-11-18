package goatChess.classification;

import goatChess.data.PuzzleSequence;

/**
 * Defines the function used to evaluate one motif against a puzzle sequence.
 */
@FunctionalInterface
public interface MotifDetector {
    boolean detects(PuzzleSequence puzzleSequence);
}
