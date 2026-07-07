package goatChess.data;

import com.github.bhlangonijr.chesslib.move.Move;

public record MoveInfoAndResponse(Move move, Integer score, Move responseMove, Integer responseScore) {
    @Override
    public String toString() {
        return move + " (" + (float)(score)  / 100 + ") -> " + responseMove + " (" + (float)(responseScore)  / 100 + ")";
    }
}
