package goatChess.classification;

import goatChess.data.PuzzleSequence;

/** Small common contract for composing a single puzzle motif detector. */
@FunctionalInterface
/**
 * Defines the function used to evaluate one motif against a puzzle sequence.
 */
public interface MotifDetector {
    boolean detects(PuzzleSequence puzzleSequence);
}
