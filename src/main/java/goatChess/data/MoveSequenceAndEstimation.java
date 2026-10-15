package goatChess.data;

import com.github.bhlangonijr.chesslib.move.Move;

import java.util.List;

public record MoveSequenceAndEstimation(List<Move> sequence, Integer positionEstimation) {
    @Override
    public String toString() {
        return "sequence=" + sequence + "\n" +
                "positionEstimation=" + positionEstimation;
    }
}
