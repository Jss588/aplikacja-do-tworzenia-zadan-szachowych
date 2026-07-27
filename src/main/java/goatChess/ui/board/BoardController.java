package goatChess.ui.board;

import com.github.bhlangonijr.chesslib.*;
import com.github.bhlangonijr.chesslib.move.Move;
import goatChess.Gra;

import javax.swing.*;
import java.util.List;

import static goatChess.classification.ChessUtils.isBackRankSquare;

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
        Move move = getMove(from, to);
        if (move == null) return;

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

    private Piece handlePromotion(Piece movingPiece) {
        PiecePromotionDialog ppd = new PiecePromotionDialog(Gra.giveReference(), movingPiece.getPieceSide());
        ppd.setVisible(true);
        return ppd.getPromotedPiece();
    }

    public Move getMove(Square from, Square to) {
        Piece movingPiece = board.getPiece(from);
        if (movingPiece == Piece.NONE) {
            return null;
        }
        if (isBackRankSquare(to) && movingPiece.getPieceType() == PieceType.PAWN) {
            return new Move(from, to, handlePromotion(movingPiece));
        }
        else {
            return new Move(from, to);
        }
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