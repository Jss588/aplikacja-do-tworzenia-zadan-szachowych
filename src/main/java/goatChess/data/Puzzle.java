package goatChess.data;

import com.github.bhlangonijr.chesslib.move.Move;

import java.util.List;

public record Puzzle(String FEN, List<Move> moveSequence, List<PuzzleType> puzzleTypes, Integer estimatedELORating) {
    @Override
    public String toString() {
        return "FEN='" + FEN + "\n" +
                "bestMove=" + moveSequence + "\n" +
                "puzzleType=" + puzzleTypes + "\n" +
                "estimatedELORating=" + estimatedELORating;
    }
}
