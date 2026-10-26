package goatChess.classification;

import goatChess.data.PuzzleSequence;

/** Small common contract for composing a single puzzle motif detector. */
@FunctionalInterface
public interface MotifDetector {
    boolean detects(PuzzleSequence puzzleSequence);
}
