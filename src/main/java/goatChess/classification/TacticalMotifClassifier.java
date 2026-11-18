package goatChess.classification;

import com.github.bhlangonijr.chesslib.*;
import com.github.bhlangonijr.chesslib.move.Move;
import goatChess.data.PuzzleSequence;

import java.util.*;

import static goatChess.classification.ChessUtils.*;

/** Detectors for tactical material and piece-placement motifs. */
public final class TacticalMotifClassifier {
    /**
     * Prevents instantiation because all motif checks are static utilities.
     */
    private TacticalMotifClassifier() {}

    /**
     * Checks whether an opponent piece is lured onto a square where the sequence exploits it.
     */
    public static boolean isAttractionPuzzle(PuzzleSequence puzzleSequence) {
        List<Board> boards = puzzleSequence.boardStates();
        List<Move> moves = puzzleSequence.moveSequence();
        if (boards.isEmpty() || moves.isEmpty()) return false;

        Side pov = boards.get(0).getSideToMove();

        for (int i = 0; i < moves.size(); i++) {
            Board currentBoard = boards.get(i);
            if (currentBoard.getSideToMove() != pov) {
                continue;
            }

            Move move = moves.get(i);
            Square firstMoveTo = move.getTo();

            if (i + 1 < moves.size()) {
                Move opponentReply = moves.get(i + 1);
                if (opponentReply != null && opponentReply.getTo().equals(firstMoveTo)) {
                    Board boardBeforeOpponent = boards.get(i + 1);
                    Piece attractedPiece = boardBeforeOpponent.getPiece(opponentReply.getFrom());

                    if (attractedPiece != null && isAttractionPiece(attractedPiece)) {
                        Square attractedSquare = opponentReply.getTo();

                        if (i + 2 < moves.size()) {
                            Move nextMove = moves.get(i + 2);
                            Board boardAfterNextMove = boards.get(i + 2).clone();
                            boardAfterNextMove.doMove(nextMove);

                            List<Square> attackers = getAttackers(boardAfterNextMove, attractedSquare, pov);

                            if (attackers.contains(nextMove.getTo())) {
                                if (attractedPiece.getPieceType() == PieceType.KING) {
                                    return true;
                                }

                                if (i + 4 < moves.size()) {
                                    Move nextNextMove = moves.get(i + 4);
                                    if (nextNextMove != null && nextNextMove.getTo().equals(attractedSquare)) {
                                        return true;
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
        return false;
    }

    /**
     * Checks for a capture or promotion that diverts a defender from a tactical square.
     */
    public static boolean isDeflectionPuzzle(PuzzleSequence puzzleSequence) {
        List<Board> boards = getAllBoardsToCheck(puzzleSequence);
        List<Move> moves = puzzleSequence.moveSequence();

        for (int i = 2; i < moves.size(); i += 2) {
            if (i >= boards.size() || i - 1 < 0) break;

            Move playerMove = moves.get(i);
            Board parentBoard = boards.get(i);

            Piece capturedPiece = parentBoard.getPiece(playerMove.getTo());
            boolean isPromotion = playerMove.getPromotion() != null && playerMove.getPromotion() != Piece.NONE;

            if (capturedPiece == Piece.NONE && !isPromotion) {
                continue;
            }

            Piece capturingPiece = parentBoard.getPiece(playerMove.getFrom());
            if (capturingPiece == null || capturingPiece == Piece.NONE) {
                continue;
            }

            if (capturedPiece != Piece.NONE && getPieceValue(capturedPiece) > getPieceValue(capturingPiece)) {
                continue;
            }

            Square square = playerMove.getTo();
            Move prevOpMove = moves.get(i - 1);
            Board grandpaBoard = boards.get(i - 1);
            Move prevPlayerMove = moves.get(i - 2);
            Board grandpaParentBoard = boards.get(i - 2);

            Piece prevPlayerCapture = grandpaParentBoard.getPiece(prevPlayerMove.getTo());
            Piece prevPlayerMovingPiece = grandpaParentBoard.getPiece(prevPlayerMove.getFrom());

            boolean condition1 = prevPlayerCapture == Piece.NONE || (prevPlayerMovingPiece != null && prevPlayerMovingPiece != Piece.NONE && getPieceValue(prevPlayerCapture) < getPieceValue(prevPlayerMovingPiece));
            boolean condition2 = !square.equals(prevOpMove.getTo());
            boolean condition3 = !square.equals(prevPlayerMove.getTo());
            boolean condition4 = prevOpMove.getTo().equals(prevPlayerMove.getTo()) || grandpaBoard.isKingAttacked();

            List<Square> grandpaAttacks = squareAttacks(grandpaBoard, prevOpMove.getFrom());
            boolean promotionCondition = isPromotion && playerMove.getTo().getFile() == prevOpMove.getFrom().getFile() && grandpaAttacks.contains(playerMove.getFrom());
            boolean condition5 = grandpaAttacks.contains(square) || promotionCondition;

            List<Square> parentAttacks = squareAttacks(grandpaBoard, prevOpMove.getTo());
            boolean condition6 = !parentAttacks.contains(square);

            if (condition1 && condition2 && condition3 && condition4 && condition5 && condition6) {
                return true;
            }
        }
        return false;
    }

    /**
     * Reserved detector for overloaded-piece motifs; it currently reports no matches.
     */
    public static boolean isOverloadingPuzzle(@SuppressWarnings("unused") PuzzleSequence puzzleSequence){
        return false;
    }

    /**
     * Checks for a significant material drop not explained by a promotion.
     */
    public static boolean isSacrifice(PuzzleSequence puzzleSequence) {
        List<Board> boards = puzzleSequence.boardStates();
        List<Move> moves = puzzleSequence.moveSequence();
        if (boards.isEmpty()) return false;
        Side pov = boards.get(0).getSideToMove();

        List<Integer> diffs = new ArrayList<>();
        for (Board b : boards) {
            diffs.add(countMaterial(b, pov) - countMaterial(b, pov.flip()));
        }
        int initial = diffs.get(0);

        for (int i = 2; i < moves.size(); i += 2) {
            int d = diffs.get(i);
            if (d - initial <= -2) {
                boolean hasPromotion = false;
                for (int mIdx = 1; mIdx < moves.size(); mIdx += 2) {
                    if (moves.get(mIdx).getPromotion() != Piece.NONE && moves.get(mIdx).getPromotion() != null) {
                        hasPromotion = true;
                        break;
                    }
                }
                if (!hasPromotion) {
                    return true;
                }
            }
        }
        return false;
    }

    /**
     * Checks whether a moved non-king piece attacks at least two valuable opposing targets.
     */
    public static boolean isForkPuzzle(PuzzleSequence puzzleSequence) {
        List<Board> boards = puzzleSequence.boardStates();
        List<Move> moves = puzzleSequence.moveSequence();
        if (boards.isEmpty()) return false;
        Side pov = boards.get(0).getSideToMove();

        int limit = moves.size() - 1;
        for (int i = 0; i < limit; i += 2) {
            Board board = boardAfterMove(puzzleSequence, i);
            Move move = moves.get(i);
            Piece movedPiece = board.getPiece(move.getTo());
            if (movedPiece == Piece.NONE || movedPiece.getPieceType() == PieceType.KING) continue;

            if (isInBadSpot(board, move.getTo())) continue;

            int nb = 0;
            List<Square> attackedSquares = opponentPiecesSquareAttacks(board, move.getTo());
            for (Square sq : attackedSquares) {
                Piece piece = board.getPiece(sq);
                if (piece == Piece.NONE || piece.getPieceSide() == pov) continue;
                if (piece.getPieceType() == PieceType.PAWN) continue;

                if (getKingValue(piece) > getKingValue(movedPiece)
                        || (isHanging(board, sq)
                        && getAttackers(board, move.getTo(), pov.flip()).isEmpty())) {
                    nb++;
                }
            }
            if (nb > 1) return true;
        }
        return false;
    }

    /**
     * Checks whether the first move captures or attacks an undefended non-pawn piece profitably.
     */
    public static boolean isHangingPiecePuzzle(PuzzleSequence puzzleSequence) {
        List<Board> boards = puzzleSequence.boardStates();
        List<Move> moves = puzzleSequence.moveSequence();
        if (boards.isEmpty() || moves.isEmpty()) return false;

        Side pov = boards.get(0).getSideToMove();
        Move playerMove = moves.get(0);
        Square to = playerMove.getTo();
        Board initialBoard = boards.get(0);
        Piece captured = initialBoard.getPiece(to);

        if (initialBoard.isKingAttacked() && (captured == Piece.NONE || captured.getPieceType() == PieceType.PAWN)) {
            return false;
        }

        if (captured != Piece.NONE && captured.getPieceType() != PieceType.PAWN) {
            if (isHanging(initialBoard, to)) {
                if (moves.size() < 3) {
                    return true;
                }
                Board afterReply = boards.size() > 3 ? boards.get(3) : boards.get(boards.size() - 1);
                Board afterFirstMove = boards.size() > 1 ? boards.get(1) : boards.get(0);

                int diff1 = materialDifferenceForSide(afterReply, pov);
                int diff1Alt = materialDifferenceForSide(afterFirstMove, pov);
                return diff1 >= diff1Alt;
            }
        }
        return false;
    }

    /**
     * Checks whether a non-pawn piece involved in the line is trapped in a bad position.
     */
    public static boolean isTrappedPiecePuzzle(PuzzleSequence puzzleSequence) {
        List<Board> boards = puzzleSequence.boardStates();
        List<Move> moves = puzzleSequence.moveSequence();
        for (int i = 2; i < moves.size(); i += 2) {
            Move nodeMove = moves.get(i);
            Square square = nodeMove.getTo();
            Board prevBoard = boards.get(i);
            Piece captured = prevBoard.getPiece(square);
            if (captured != Piece.NONE && captured.getPieceType() != PieceType.PAWN) {
                Move prevMove = moves.get(i - 1);
                if (prevMove.getTo().equals(square)) {
                    square = prevMove.getFrom();
                }
                Board grandpaBoard = boards.get(i - 1);
                if (isTrapped(grandpaBoard, square)) {
                    return true;
                }
            }
        }
        return false;
    }

    /**
     * Checks whether a move captures a hanging piece that was defending a tactical target.
     */
    public static boolean isCapturingDefender(PuzzleSequence puzzleSequence) {
        List<Board> boards = puzzleSequence.boardStates();
        List<Move> moves = puzzleSequence.moveSequence();
        Side pov = boards.isEmpty() ? Side.WHITE : boards.get(0).getSideToMove();
        for (int i = 2; i < moves.size(); i += 2) {
            Board board = boardAfterMove(puzzleSequence, i);
            Board prevBoard = boards.get(i);
            Move move = moves.get(i);
            Piece capture = prevBoard.getPiece(move.getTo());
            Piece moved = prevBoard.getPiece(move.getFrom());
            if (board.isMated()) continue;
            if (capture != Piece.NONE && moved.getPieceType() != PieceType.KING &&
                    getPieceValue(capture) <= getPieceValue(moved) &&
                    isHanging(prevBoard, move.getTo()) &&
                    !moves.get(i - 1).getTo().equals(move.getTo())) {
                Board grandpaBoard = boards.get(i - 2);
                Move prevMove = moves.get(i - 2);
                if (!grandpaBoard.isKingAttacked() && !prevMove.getTo().equals(move.getFrom())) {
                    Board initBoard = boards.get(0);
                    Square defenderSquare = prevMove.getTo();
                    List<Square> attackers = getAttackers(initBoard, move.getTo(), pov.flip());
                    if (attackers.contains(defenderSquare) && !initBoard.isKingAttacked()) {
                        return true;
                    }
                }
            }
        }
        return false;
    }
}
