package goatChess.classification;

import com.github.bhlangonijr.chesslib.*;
import com.github.bhlangonijr.chesslib.move.Move;
import goatChess.data.PuzzleSequence;

import java.util.*;

import static goatChess.classification.ChessUtils.*;

/** Detectors for move-based positional motifs. */
public final class MoveMotifClassifier {
    /**
     * Prevents instantiation because all motif checks are static utilities.
     */
    private MoveMotifClassifier() {}

    /**
     * Checks whether the sequence contains a very advanced pawn move.
     */
    public static boolean isAdvancedPawnPuzzle(PuzzleSequence puzzleSequence) {
        List<Board> boards = puzzleSequence.boardStates();
        List<Move> moves = puzzleSequence.moveSequence();

        assert !boards.isEmpty();
        assert !moves.isEmpty();

        for (int i = 0 ; i < moves.size(); i++) {
            Move playerMove = moves.get(i);
            Board boardBefore = null;
            if (i < boards.size()) {
                boardBefore = boards.get(i);
            }

            if (boardBefore != null && isVeryAdvancedPawnMove(playerMove, boardBefore)) {
                return true;
            }
        }
        return false;
    }

    /**
     * Checks for a non-capturing, non-checking, non-king move that creates a subtle threat.
     */
    public static boolean isQuietMovePuzzle(PuzzleSequence puzzleSequence) {
        List<Board> boards = puzzleSequence.boardStates();
        List<Move> moves = puzzleSequence.moveSequence();
        if (boards.isEmpty()) return false;

        Side sideToMove = boards.get(0).getSideToMove();
        for (int i = 0; i < moves.size(); i += 2) {
            Board currentBoard = boards.get(i);
            Board prevBoard = i > 0 ? boards.get(i - 1) : currentBoard;
            Move playerMove = moves.get(i);

            if (currentBoard.getSideToMove() == sideToMove &&
                    moves.size() > 2 &&
                    i <= moves.size() - 2 &&
                    !currentBoard.isKingAttacked() &&
                    !prevBoard.isKingAttacked() &&
                    !isCaptureMove(currentBoard, playerMove) &&
                    opponentPiecesSquareAttacks(currentBoard, playerMove.getTo()).isEmpty() &&
                    !isAdvancedPawnMove(playerMove, currentBoard) &&
                    !isKingMove(playerMove, currentBoard)
            ) {
                return true;
            }
        }
        return false;
    }

    /**
     * Checks whether the final player move calmly removes a threat without capturing or checking.
     */
    public static boolean isDefensiveMovePuzzle(PuzzleSequence puzzleSequence) {
        List<Board> boards = puzzleSequence.boardStates();
        List<Move> moves = puzzleSequence.moveSequence();
        if (moves.isEmpty() || boards.size() < moves.size()) return false;

        Board boardBeforeLastMove = boards.get(moves.size() - 1);
        Side pov = boards.get(0).getSideToMove();
        if (boardBeforeLastMove.getSideToMove() != pov) {
            return false;
        }
        if (boardBeforeLastMove.legalMoves().size() < 3) {
            return false;
        }

        Move lastMove = moves.get(moves.size() - 1);
        Board boardAfterLastMove = boardBeforeLastMove.clone();
        boardAfterLastMove.doMove(lastMove);

        if (boardAfterLastMove.isKingAttacked() || isCaptureMove(boardBeforeLastMove, lastMove)) {
            return false;
        }
        if (!opponentPiecesSquareAttacks(boardAfterLastMove, lastMove.getTo()).isEmpty()) {
            return false;
        }
        return !isAdvancedPawnMove(lastMove, boardBeforeLastMove);
    }

    /**
     * Checks whether a legal non-capturing move gives check after a position without an initial check.
     */
    public static boolean isCheckEscapePuzzle(PuzzleSequence puzzleSequence) {
        List<Board> boards = puzzleSequence.boardStates();
        List<Move> moves = puzzleSequence.moveSequence();
        if (boards.isEmpty()) return false;

        for (int i = 0; i < moves.size(); i += 2) {
            Move playerMove = moves.get(i);
            Board currentBoard = boards.get(i);
            Board nextBoard = boardAfterMove(puzzleSequence, i);

            if (isCaptureMove(currentBoard, playerMove)) {
                return false;
            }
            if (currentBoard.isKingAttacked()) {
                return false;
            }
            if (currentBoard.legalMoves().size() < 3) {
                return false;
            } else if (nextBoard.isKingAttacked()) {
                return true;
            }
        }
        return false;
    }

    /**
     * Checks for repeated occupation of a line where a later capture reveals an attack through the intervening piece.
     */
    public static boolean isXRayPuzzle(PuzzleSequence puzzleSequence) {
        List<Board> boards = puzzleSequence.boardStates();
        List<Move> moves = puzzleSequence.moveSequence();
        for (int i = 2; i < moves.size(); i += 2) {
            Board board = boards.get(i);
            Move nodeMove = moves.get(i);
            if (!isCaptureMove(board, nodeMove)) continue;

            Move prevOpMove = moves.get(i - 1);
            Board prevOpBoard = boards.get(i - 1);
            if (!prevOpMove.getTo().equals(nodeMove.getTo())) continue;
            Piece prevOpPiece = prevOpBoard.getPiece(prevOpMove.getFrom());
            if (prevOpPiece != Piece.NONE && prevOpPiece.getPieceType() == PieceType.KING) continue;

            Move prevPlMove = moves.get(i - 2);
            if (!prevPlMove.getTo().equals(prevOpMove.getTo())) continue;

            Set<Square> between = getSquaresBetween(nodeMove.getFrom(), nodeMove.getTo());
            if (between.contains(prevOpMove.getFrom())) {
                return true;
            }
        }
        return false;
    }

    /**
     * Checks for a non-capturing sliding-piece move that aligns with an opposing sliding piece.
     */
    public static boolean isCollinearPuzzle(PuzzleSequence puzzleSequence) {
        List<Board> boards = puzzleSequence.boardStates();
        List<Move> moves = puzzleSequence.moveSequence();
        Side pov = boards.isEmpty() ? Side.WHITE : boards.get(0).getSideToMove();

        for (int i = 0; i < moves.size(); i += 2) {
            Board prevBoard = boards.get(i);
            Move move = moves.get(i);
            Piece movingPiece = prevBoard.getPiece(move.getFrom());
            if (movingPiece == Piece.NONE || !isStraightMovingPiece(movingPiece)) continue;
            if (isCaptureMove(prevBoard, move)) continue;

            Square fromSq = move.getFrom();
            Square toSq = move.getTo();

            List<Square> attackedSquares = squareAttacks(prevBoard, fromSq);
            for (Square sq : attackedSquares) {
                Piece piece = prevBoard.getPiece(sq);
                if (piece == Piece.NONE || piece.getPieceSide() == pov || !isStraightMovingPiece(piece)) continue;

                if (!squaresAreCollinear(fromSq, sq, toSq)) continue;

                boolean isOrthogonal = fromSq.getRank() == sq.getRank() || fromSq.getFile() == sq.getFile();
                if (isOrthogonal && piece.getPieceType() == PieceType.BISHOP) continue;
                if (!isOrthogonal && piece.getPieceType() == PieceType.ROOK) continue;

                Move capMove = new Move(fromSq, sq);
                if (prevBoard.isMoveLegal(capMove, true)) {
                    return true;
                }
            }
        }
        return false;
    }

    /**
     * Checks whether a preceding move blocks the movers own line defender before a capture.
     */
    public static boolean isSelfInterference(PuzzleSequence puzzleSequence) {
        List<Board> boards = puzzleSequence.boardStates();
        List<Move> moves = puzzleSequence.moveSequence();
        for (int i = 2; i < moves.size(); i += 2) {
            Board prevBoard = boards.get(i);
            Move move = moves.get(i);
            Square square = move.getTo();
            Piece capture = prevBoard.getPiece(square);
            if (capture != Piece.NONE && isHanging(prevBoard, square)) {
                Board initBoard = boards.get(i - 2);
                List<Square> defenders = getAttackers(initBoard, square, capture.getPieceSide());
                Square defender = defenders.isEmpty() ? null : defenders.get(0);
                Piece defenderPiece = defender != null ? initBoard.getPiece(defender) : Piece.NONE;
                if (defender != null && defenderPiece != Piece.NONE && isRayPieceType(defenderPiece.getPieceType())) {
                    Move parentMove = moves.get(i - 1);
                    if (parentMove != null && getSquaresBetween(square, defender).contains(parentMove.getTo())) {
                        return true;
                    }
                }
            }
        }
        return false;
    }

    /**
     * Checks whether an intervening move blocks a defenders line and enables a later capture.
     */
    public static boolean isInterference(PuzzleSequence puzzleSequence) {
        List<Board> boards = puzzleSequence.boardStates();
        List<Move> moves = puzzleSequence.moveSequence();
        for (int i = 2; i < moves.size(); i += 2) {
            Board prevBoard = boards.get(i);
            Move move = moves.get(i);
            Square square = move.getTo();
            Piece capture = prevBoard.getPiece(square);
            Move parentMove = moves.get(i - 1);
            if (capture != Piece.NONE && !square.equals(parentMove.getTo()) && isHanging(prevBoard, square)) {
                if (i >= 4) {
                    Board initBoard = boards.get(i - 3);
                    List<Square> defenders = getAttackers(initBoard, square, capture.getPieceSide());
                    Square defender = defenders.isEmpty() ? null : defenders.get(0);
                    Piece defenderPiece = defender != null ? initBoard.getPiece(defender) : Piece.NONE;
                    if (defender != null && defenderPiece != Piece.NONE && isRayPieceType(defenderPiece.getPieceType())) {
                        Move interferingMove = moves.get(i - 2);
                        if (interferingMove != null && getSquaresBetween(square, defender).contains(interferingMove.getTo())) {
                            return true;
                        }
                    }
                }
            }
        }
        return false;
    }

    /**
     * Checks for an unexpected legal capture inserted before the expected recapture.
     */
    public static boolean isIntermezzo(PuzzleSequence puzzleSequence) { // Intermezzo - wtrącenie
        List<Board> boards = puzzleSequence.boardStates();
        List<Move> moves = puzzleSequence.moveSequence();
        Side pov = boards.isEmpty() ? Side.WHITE : boards.get(0).getSideToMove();
        for (int i = 4; i < moves.size(); i += 2) {
            Move move = moves.get(i);
            if (isCaptureMove(boards.get(i), move)) {
                Square captureSquare = move.getTo();
                Move opMove = moves.get(i - 1);
                Board prevPovBoard = boards.get(i - 2);
                if (!getAttackers(prevPovBoard, captureSquare, pov.flip()).contains(opMove.getFrom())) {
                    if (!moves.get(i - 2).getTo().equals(captureSquare)) {
                        Move prevOpMove = moves.get(i - 3);
                        if (prevOpMove.getTo().equals(captureSquare) && isCaptureMove(boards.get(i - 3), prevOpMove)) {
                            Board prevOpBoard = boards.get(i - 3);
                            if (prevOpBoard.isMoveLegal(move, true)) {
                                return true;
                            }
                        }
                    }
                }
            }
        }
        return false;
    }

    /**
     * Checks whether a move vacates a line or square so a later sliding move can use it.
     */
    public static boolean isClearance(PuzzleSequence puzzleSequence) {
        List<Board> boards = puzzleSequence.boardStates();
        List<Move> moves = puzzleSequence.moveSequence();
        for (int i = 2; i < moves.size(); i += 2) {
            Board board = boardAfterMove(puzzleSequence, i);
            Board prevBoard = boards.get(i);
            Move move = moves.get(i);
            if (prevBoard.getPiece(move.getTo()) == Piece.NONE) {
                Piece piece = board.getPiece(move.getTo());
                if (piece != Piece.NONE && isRayPieceType(piece.getPieceType())) {
                    Move prevMove = moves.get(i - 2);
                    if ((prevMove.getPromotion() == null || prevMove.getPromotion() == Piece.NONE)
                            && !prevMove.getTo().equals(move.getFrom())
                            && !prevMove.getTo().equals(move.getTo())
                            && (!board.isKingAttacked() || !isKingMove(prevMove, boards.get(i - 2)))) {
                        Set<Square> between = getSquaresBetween(move.getFrom(), move.getTo());
                        if (prevMove.getFrom().equals(move.getTo()) || between.contains(prevMove.getFrom())) {
                            Board grandpaBoard = boards.get(i - 2);
                            if (grandpaBoard.getPiece(prevMove.getTo()) == Piece.NONE || isInBadSpot(grandpaBoard, prevMove.getTo())) {
                                return true;
                            }
                        }
                    }
                }
            }
        }
        return false;
    }
}
