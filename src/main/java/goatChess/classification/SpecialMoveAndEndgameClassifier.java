package goatChess.classification;

import com.github.bhlangonijr.chesslib.*;
import com.github.bhlangonijr.chesslib.move.Move;
import goatChess.data.PuzzleSequence;

import java.util.*;

import static goatChess.classification.ChessUtils.*;

/** Detectors for special moves and material-limited endgames. */
public final class SpecialMoveAndEndgameClassifier {
    /**
     * Prevents instantiation because all detectors are static utilities.
     */
    private SpecialMoveAndEndgameClassifier() {}

    /**
     * Checks whether any player move is a legal en passant capture.
     */
    public static boolean isEnPassant(PuzzleSequence puzzleSequence) {
        List<Board> boards = puzzleSequence.boardStates();
        List<Move> moves = puzzleSequence.moveSequence();
        for (int i = 0; i < moves.size(); i += 2) {
            Move move = moves.get(i);
            Board prevBoard = boards.get(i);
            Piece moved = prevBoard.getPiece(move.getFrom());
            if (moved != Piece.NONE && moved.getPieceType() == PieceType.PAWN &&
                    move.getFrom().getFile() != move.getTo().getFile() &&
                    prevBoard.getPiece(move.getTo()) == Piece.NONE &&
                    prevBoard.isMoveLegal(move, true)
                    && (prevBoard.getEnPassantTarget() == move.getTo()
                    || prevBoard.getPiece(Square.values()[move.getFrom().getRank().ordinal() * 8
                    + move.getTo().getFile().ordinal()]).getPieceType() == PieceType.PAWN)) {
                return true;
            }
        }
        return false;
    }

    /**
     * Checks whether any player move is recognized as castling.
     */
    public static boolean isCastling(PuzzleSequence puzzleSequence) {
        List<Board> movesList = puzzleSequence.boardStates();
        for (int i = 0; i < puzzleSequence.moveSequence().size(); i += 2) {
            if (isCastlingMove(puzzleSequence.moveSequence().get(i), movesList.get(i))) {
                return true;
            }
        }
        return false;
    }

    /**
     * Checks whether any player move contains a promotion piece.
     */
    public static boolean isPromotion(PuzzleSequence puzzleSequence) {
        for (int i = 0; i < puzzleSequence.moveSequence().size(); i += 2) {
            Move m = puzzleSequence.moveSequence().get(i);
            if (m.getPromotion() != Piece.NONE && m.getPromotion() != null) {
                return true;
            }
        }
        return false;
    }

    /**
     * Checks whether a promotion uses a non-queen piece, including a mating knight promotion.
     */
    public static boolean isUnderPromotion(PuzzleSequence puzzleSequence) {
        for (int i = 0; i < puzzleSequence.moveSequence().size(); i += 2) {
            Move m = puzzleSequence.moveSequence().get(i);
            Board b = boardAfterMove(puzzleSequence, i);
            if (b.isMated()) {
                return m.getPromotion() != null && m.getPromotion().getPieceType() == PieceType.KNIGHT;
            } else if (m.getPromotion() != Piece.NONE && m.getPromotion() != null) {
                PieceType promoType = m.getPromotion().getPieceType();
                if (promoType != PieceType.QUEEN) {
                    return true;
                }
            }
        }
        return false;
    }

    /**
     * Checks whether both initial sides contain only kings, pawns, and the requested piece type.
     */
    public static boolean isPieceEndgame(PuzzleSequence puzzleSequence, PieceType pieceType) {
        List<Board> boards = puzzleSequence.boardStates();
        if (boards.size() < 2) return false;
        for (int idx : List.of(0, 1)) {
            Board board = boards.get(idx);
            boolean hasPiece = false;
            for (Square s : Square.values()) {
                Piece p = board.getPiece(s);
                if (p != Piece.NONE && p.getPieceType() == pieceType) {
                    hasPiece = true;
                    break;
                }
            }
            if (!hasPiece) return false;
            for (Square s : Square.values()) {
                Piece p = board.getPiece(s);
                if (p != Piece.NONE) {
                    PieceType t = p.getPieceType();
                    if (t != PieceType.KING && t != PieceType.PAWN && t != pieceType) {
                        return false;
                    }
                }
            }
        }
        return true;
    }

    /**
     * Checks whether both initial positions contain exactly one queen, at least one rook, kings, and pawns only.
     */
    public static boolean isQueenRookEndgame(PuzzleSequence puzzleSequence) {
        List<Board> boards = puzzleSequence.boardStates();
        if (boards.size() < 2) return false;
        for (int idx : List.of(0, 1)) {
            Board board = boards.get(idx);
            int queens = 0;
            boolean hasRook = false;
            boolean valid = true;
            for (Square s : Square.values()) {
                Piece p = board.getPiece(s);
                if (p != Piece.NONE) {
                    PieceType t = p.getPieceType();
                    if (t == PieceType.QUEEN) queens++;
                    else if (t == PieceType.ROOK) hasRook = true;
                    else if (t != PieceType.PAWN && t != PieceType.KING) valid = false;
                }
            }
            if (!valid || queens != 1 || !hasRook) return false;
        }
        return true;
    }
}
