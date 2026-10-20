package goatChess.data;

import com.github.bhlangonijr.chesslib.Board;
import com.github.bhlangonijr.chesslib.move.Move;

import java.util.List;

public record PuzzleSequence(List<Board> boardStates, List<Move> moveSequence) {
    @Override
    public String toString() {
        return "boardStates=" + boardStates + "\n" +
                "moveSequence=" + moveSequence;
    }
}
