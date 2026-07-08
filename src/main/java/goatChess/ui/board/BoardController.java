package goatChess.ui.board;

import com.github.bhlangonijr.chesslib.Board;
import com.github.bhlangonijr.chesslib.Piece;
import com.github.bhlangonijr.chesslib.Rank;
import com.github.bhlangonijr.chesslib.Side;
import com.github.bhlangonijr.chesslib.Square;
import com.github.bhlangonijr.chesslib.move.Move;

import javax.swing.*;
import java.util.List;

public class BoardController {
    private final Board board;
    private final BoardPanel panel;
    private final BoardState state;

    public BoardController(Board board, BoardPanel panel, BoardState state) {
        this.board = board;
        this.panel = panel;
        this.state = state;
    }

    public void tryMove(Square from, Square to) {
        Piece movingPiece = board.getPiece(from);
        Move move;

        if (movingPiece == Piece.WHITE_PAWN && to.getRank() == Rank.RANK_8) {
            move = new Move(from, to, Piece.WHITE_QUEEN);
        } else if (movingPiece == Piece.BLACK_PAWN && to.getRank() == Rank.RANK_1) {
            move = new Move(from, to, Piece.BLACK_QUEEN);
        } else {
            move = new Move(from, to);
        }

        List<Move> legalMoves = board.legalMoves();
        if (legalMoves.contains(move)) {
            if (state.getCorrectMoveSequence() != null) {
                if (move.equals(state.getCorrectMoveSequence().get(0))) {
                    board.doMove(move);
                    updateGameState();
                    if (state.getCorrectMoveSequence().size() > 1) {
                        state.setCorrectMoveSequence(state.getCorrectMoveSequence().subList(1, state.getCorrectMoveSequence().size()));
                        board.doMove(state.getCorrectMoveSequence().get(0));
                        updateGameState();
                        state.setCorrectMoveSequence(state.getCorrectMoveSequence().subList(1, state.getCorrectMoveSequence().size()));
                    } else {
                        JOptionPane.showMessageDialog(panel, "Brawo! To jest poprawny ruch!", "Zadanie rozwiązane", JOptionPane.INFORMATION_MESSAGE);
                        state.setCorrectMoveSequence(null);
                    }
                } else {
                    JOptionPane.showMessageDialog(panel, "Niestety to nie jest najlepszy ruch. Spróbuj ponownie!", "Zły ruch", JOptionPane.ERROR_MESSAGE);
                    return;
                }
            } else {
                board.doMove(move);
                updateGameState();
            }
        }

        panel.updateBestMovesAsync(board.getFen());
    }

    private void updateGameState() {
        if (board.isKingAttacked()) {
            state.setCheckSquare(board.getKingSquare(board.getSideToMove()));
        } else {
            state.setCheckSquare(null);
        }
        if (board.isMated()) {
            JOptionPane.showMessageDialog(panel, "Mat! Gra zakończyła się zwycięstwem " + (board.getSideToMove() == Side.WHITE ? "czarnych" : "białych") + ".");
        } else if (board.isStaleMate()) {
            JOptionPane.showMessageDialog(panel, "Remis! Gra zakończyła się patem.");
        }
    }
}