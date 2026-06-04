package goatChess.gameplay;

import com.github.bhlangonijr.chesslib.*;
import com.github.bhlangonijr.chesslib.move.Move;
import com.github.bhlangonijr.chesslib.Board;

public class Plansza {
    private final Board board;

    public Plansza() {
        this.board = new Board();
        loadFen("rnbqkbnr/pppppppp/8/8/8/8/PPPPPPPP/RNBQKBNR w KQkq - 0 1");
    }

    public void loadFen(String fen) {
        board.loadFromFen(fen);
    }

    public String getFen() {
        return board.getFen();
    }

    public Piece getPieceAt(int index) {
        return board.getPiece(Square.squareAt(index));
    }

    public boolean isMoveLegal(Move move) {
        return board.isMoveLegal(move,true);
    }

    public void applyMove(Move move) {
        board.doMove(move);
    }

    public Side getSideToMove() {
        return board.getSideToMove();
    }
}