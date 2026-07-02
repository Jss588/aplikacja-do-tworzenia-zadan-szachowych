package goatChess.data;

import com.github.bhlangonijr.chesslib.move.Move;

public record Puzzle(String FEN, Move bestMove, PuzzleType puzzleType, Integer estimatedELORating) {
    @Override
    public String toString() {
        return "FEN='" + FEN + "\n" +
                "bestMove=" + bestMove + "\n" +
                "puzzleType=" + puzzleType + "\n" +
                "estimatedELORating=" + estimatedELORating;
    }
}
