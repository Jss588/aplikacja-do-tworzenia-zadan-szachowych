package goatChess.classification;

import com.github.bhlangonijr.chesslib.*;
import com.github.bhlangonijr.chesslib.move.Move;
import goatChess.data.PuzzleSequence;

import java.util.*;

import static goatChess.classification.ChessUtils.*;

/** Detectors for move-based positional motifs. */
public final class MoveMotifClassifier {
    private MoveMotifClassifier() {}

    public static boolean isAdvancedPawnPuzzle(PuzzleSequence puzzleSequence) {
            List<Board> boards = puzzleSequence.boardStates();
            List<Move> moves = puzzleSequence.moveSequence();
            Side sideToMove = boards.isEmpty() ? Side.WHITE : boards.get(0).getSideToMove();
    
            for (int i = 0 ; i < moves.size(); i += 2) {
                Move playerMove = moves.get(i);
                Board boardBefore = i < boards.size() ? boards.get(i) : null;
                Board boardAfter = i + 1 < boards.size() ? boards.get(i + 1) : boards.get(i).clone();
                if (i + 1 >= boards.size()) {
                    boardAfter.doMove(playerMove);
                }
                if (boardAfter.getSideToMove() == sideToMove) {
                    continue;
                } else {
                    if (boardBefore != null && isAdvancedPawnMove(playerMove, boardBefore)) {
                        return true;
                    }
                }
            }
            return false;
        }

    public static boolean isQuietMovePuzzle(PuzzleSequence puzzleSequence) {
            List<Board> boards = puzzleSequence.boardStates();
            List<Move> moves = puzzleSequence.moveSequence();
            if (boards.isEmpty()) return false;
    
            Side sideToMove = boards.get(0).getSideToMove();
            for (int i = 0; i < moves.size(); i++) {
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

    public static boolean isDefensiveMovePuzzle(PuzzleSequence puzzleSequence) {
            List<Board> boards = puzzleSequence.boardStates();
            List<Move> moves = puzzleSequence.moveSequence();
            if (moves.isEmpty() || boards.size() < moves.size()) return false;
    
            // boardBeforeLastMove odpowiada mainline[-2].board() z Pythona
            Board boardBeforeLastMove = boards.get(moves.size() - 1);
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

    public static boolean isCheckEscapePuzzle(PuzzleSequence puzzleSequence) {
            List<Board> boards = puzzleSequence.boardStates();
            List<Move> moves = puzzleSequence.moveSequence();
            if (boards.isEmpty()) return false;
    
            Side sideToMove = boards.get(0).getSideToMove();
    
            for (int i = 0; i < moves.size(); i++) {
                Move playerMove = moves.get(i);
                Board prevBoard = boards.get(i);
                Board nextBoard = i + 1 < boards.size() ? boards.get(i + 1) : prevBoard.clone();
                if (i + 1 >= boards.size()) {
                    nextBoard.doMove(playerMove);
                }
    
                if (isCaptureMove(prevBoard, playerMove)) {
                    return false;
                }
                if (nextBoard.getSideToMove() != sideToMove) {
                    continue;
                }
                if (prevBoard.isKingAttacked()) {
                    return false;
                }
                if (prevBoard.legalMoves().size() < 3) {
                    return false;
                } else if (nextBoard.isKingAttacked()) {
                    return true;
                }
            }
            return false;
        }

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

    public static boolean isCollinearPuzzle(PuzzleSequence puzzleSequence) {
            List<Board> boards = puzzleSequence.boardStates();
            List<Move> moves = puzzleSequence.moveSequence();
            Side pov = boards.isEmpty() ? Side.WHITE : boards.get(0).getSideToMove();
    
            for (int i = 1; i < moves.size(); i += 2) {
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

    public static boolean isSelfInterference(PuzzleSequence puzzleSequence) {
            List<Board> boards = puzzleSequence.boardStates();
            List<Move> moves = puzzleSequence.moveSequence();
            for (int i = 3; i < moves.size(); i += 2) {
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

    public static boolean isInterference(PuzzleSequence puzzleSequence) {
            List<Board> boards = puzzleSequence.boardStates();
            List<Move> moves = puzzleSequence.moveSequence();
            for (int i = 3; i < moves.size(); i += 2) {
                Board prevBoard = boards.get(i);
                Move move = moves.get(i);
                Square square = move.getTo();
                Piece capture = prevBoard.getPiece(square);
                Move parentMove = moves.get(i - 1);
                if (capture != Piece.NONE && !square.equals(parentMove.getTo()) && isHanging(prevBoard, square)) {
                    if (i >= 5) {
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

    public static boolean isIntermezzo(PuzzleSequence puzzleSequence) {
            List<Board> boards = puzzleSequence.boardStates();
            List<Move> moves = puzzleSequence.moveSequence();
            Side pov = boards.isEmpty() ? Side.WHITE : boards.get(0).getSideToMove();
            for (int i = 3; i < moves.size(); i += 2) {
                Move move = moves.get(i);
                if (isCaptureMove(boards.get(i), move)) {
                    Square captureSquare = move.getTo();
                    Move opMove = moves.get(i - 1);
                    Board prevPovBoard = boards.get(i - 2);
                    if (!getAttackers(prevPovBoard, captureSquare, pov.flip()).contains(opMove.getFrom())) {
                        if (!prevPovBoard.getPiece(moves.get(i - 2).getTo()).equals(captureSquare)) {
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

    public static boolean isClearance(PuzzleSequence puzzleSequence) {
            List<Board> boards = puzzleSequence.boardStates();
            List<Move> moves = puzzleSequence.moveSequence();
            for (int i = 3; i < moves.size(); i += 2) {
                Board board = boards.get(i + 1);
                Board prevBoard = boards.get(i);
                Move move = moves.get(i);
                if (prevBoard.getPiece(move.getTo()) == Piece.NONE) {
                    Piece piece = board.getPiece(move.getTo());
                    if (piece != Piece.NONE && isRayPieceType(piece.getPieceType())) {
                        Move prevMove = moves.get(i - 2);
                        if (prevMove.getPromotion() == Piece.NONE && !prevMove.getTo().equals(move.getFrom()) && !prevMove.getTo().equals(move.getTo()) && !board.isKingAttacked()) {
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
