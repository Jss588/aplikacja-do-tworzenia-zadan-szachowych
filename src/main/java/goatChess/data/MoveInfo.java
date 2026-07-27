package goatChess.data;

import com.github.bhlangonijr.chesslib.move.Move;

public record MoveInfo(Move move, Integer score) {
        @Override
        public String toString() {
            return move + " (" + (float)(score)  / 100 + ")"; // Podawane w centypionach, więc dzielimy na 100
        }
}
