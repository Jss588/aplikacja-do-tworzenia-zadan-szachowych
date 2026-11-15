package goatChess.classification;

import com.github.bhlangonijr.chesslib.*;
import com.github.bhlangonijr.chesslib.move.Move;
import goatChess.data.PuzzleSequence;

import java.util.*;

import static goatChess.classification.ChessUtils.*;

/** Detectors for checks, attacks, pins and king-side attack motifs. */
public final class CheckAndAttackMotifClassifier {
    /**
     * Prevents instantiation because all motif checks are static utilities.
     */
    private CheckAndAttackMotifClassifier() {}

    /**
     * Checks whether any player move leaves the opposing king attacked by at least two pieces.
     */
    public static boolean isDoubleCheckPuzzle(PuzzleSequence puzzleSequence) {
        List<Board> boards = puzzleSequence.boardStates();
        List<Move> moves = puzzleSequence.moveSequence();
        Side sideToMove = boards.isEmpty() ? Side.WHITE : boards.get(0).getSideToMove();

        for (int i = 0 ; i < moves.size(); i += 2) {
            Board boardAfter = boardAfterMove(puzzleSequence, i);
            if (boardAfter.getSideToMove() != sideToMove) {
                Side checkedSide = boardAfter.getSideToMove();
                Square kingSquare = boardAfter.getKingSquare(checkedSide);
                if (kingSquare != null
                        && getAttackers(boardAfter, kingSquare, checkedSide.flip()).size() >= 2) {
                    return true;
                }
            }
        }
        return false;
    }

    /**
     * Checks for a discovered check or a capture enabled by a preceding line-opening move.
     */
    public static boolean isDiscoveredAttackPuzzle(PuzzleSequence puzzleSequence) {
        if (isDiscoveredCheck(puzzleSequence)) return true;
        List<Board> boards = puzzleSequence.boardStates();
        List<Move> moves = puzzleSequence.moveSequence();
        for (int i = 2; i < moves.size(); i += 2) {
            Move nodeMove = moves.get(i);
            Board board = boards.get(i);
            if (isCaptureMove(board, nodeMove)) {
                Set<Square> between = getSquaresBetween(nodeMove.getFrom(), nodeMove.getTo());
                Move prevOpMove = moves.get(i - 1);
                if (prevOpMove.getTo().equals(nodeMove.getTo())) {
                    continue;
                }
                Move prevPlayerMove = moves.get(i - 2);
                if (between.contains(prevPlayerMove.getFrom()) &&
                        !nodeMove.getTo().equals(prevPlayerMove.getTo()) &&
                        !nodeMove.getFrom().equals(prevPlayerMove.getTo()) &&
                        !isCastlingMove(prevPlayerMove, boards.get(i - 2))) {
                    return true;
                }
            }
        }
        return false;
    }

    /**
     * Checks whether a player move reveals an attack on the opposing king from another piece.
     */
    public static boolean isDiscoveredCheck(PuzzleSequence puzzleSequence) {
        List<Move> moves = puzzleSequence.moveSequence();
        for (int i = 0; i < moves.size(); i += 2) {
            Board board = boardAfterMove(puzzleSequence, i);
            Square kingSquare = getKingSquare(board, board.getSideToMove());
            if (kingSquare == null) continue;

            List<Square> checkers = getAttackers(board, kingSquare, board.getSideToMove().flip());
            if (!checkers.isEmpty()) {
                Move move = moves.get(i);
                if (!checkers.contains(move.getTo())) {
                    return true;
                }
            }
        }
        return false;
    }

    /**
     * Checks whether the opposing king becomes exposed and later comes under attack.
     */
    public static boolean isExposedKingPuzzle(PuzzleSequence puzzleSequence) {
        List<Board> boards = puzzleSequence.boardStates();
        List<Move> moves = puzzleSequence.moveSequence();
        if (boards.isEmpty()) return false;

        Side pov = boards.get(0).getSideToMove();
        Board board = boards.get(0).clone();
        Side enemySide = pov.flip();
        Square king = getKingSquare(board, enemySide);
        if (king == null) return false;

        List<Square> checkSquares = new ArrayList<>();
        int kRank = king.getRank().ordinal();
        int kFile = king.getFile().ordinal();

        int pawnRankOffset = enemySide == Side.WHITE ? 1 : -1;
        int pawnRankIdx = kRank + pawnRankOffset;
        if (pawnRankIdx >= 0 && pawnRankIdx < 8) {
            checkSquares.add(Square.values()[pawnRankIdx * 8 + kFile]);
            if (kFile > 0) {
                checkSquares.add(Square.values()[pawnRankIdx * 8 + (kFile - 1)]);
            }
            if (kFile < 7) {
                checkSquares.add(Square.values()[pawnRankIdx * 8 + (kFile + 1)]);
            }
        }

        Piece enemyPawn = Piece.make(enemySide, PieceType.PAWN);
        for (Square sq : checkSquares) {
            if (board.getPiece(sq) == enemyPawn) {
                return false;
            }
        }

        for (int i = 2; i < moves.size() - 1; i += 2) {
            Board b = boardAfterMove(puzzleSequence, i);
            if (b.isKingAttacked()) {
                return true;
            }
        }
        return false;
    }

    /**
     * Checks for a line attack that forces a valuable piece to move and exposes a lower-value piece.
     */
    public static boolean isSkewerPuzzle(PuzzleSequence puzzleSequence) {
        List<Board> boards = getAllBoardsToCheck(puzzleSequence);
        List<Move> moves = puzzleSequence.moveSequence();

        for (int i = 2; i < moves.size(); i += 2) {
            if (i >= boards.size() || i + 1 >= boards.size()) break;

            Move playerMove = moves.get(i);
            Board prevBoard = boards.get(i);
            Board currentBoard = boards.get(i + 1);

            Piece capture = prevBoard.getPiece(playerMove.getTo());
            Piece movedPiece = prevBoard.getPiece(playerMove.getFrom());

            if (capture != Piece.NONE && movedPiece != Piece.NONE && isRayPieceType(movedPiece.getPieceType()) && !currentBoard.isMated()) {
                Set<Square> between = getSquaresBetween(playerMove.getFrom(), playerMove.getTo());
                Move opMove = moves.get(i - 1);

                if (opMove.getTo().equals(playerMove.getTo()) || !between.contains(opMove.getFrom())) {
                    continue;
                }

                Piece opMovedPiece = prevBoard.getPiece(opMove.getTo());
                if (opMovedPiece != Piece.NONE
                        && getKingValue(opMovedPiece) > getKingValue(capture)
                        && isInBadSpot(prevBoard, playerMove.getTo())) {
                    return true;
                }
            }
        }
        return false;
    }

    /**
     * Checks whether a pinned opposing piece cannot make a valuable attack outside its pin line.
     */
    public static boolean isPinPreventsAttack(PuzzleSequence puzzleSequence) {
        List<Board> boards = getAllBoardsToCheck(puzzleSequence);
        Side pov = boards.isEmpty() ? Side.WHITE : boards.get(0).getSideToMove();

        for (Board board : boards) {
            for (Square square : Square.values()) {
                Piece piece = board.getPiece(square);
                if (piece == Piece.NONE || piece.getPieceSide() == pov) continue;

                Set<Square> pinRay = getPinRay(board, square);
                if (pinRay == null) continue;

                for (Square attack : squareAttacks(board, square)) {
                    Piece attacked = board.getPiece(attack);
                    if (attacked != Piece.NONE
                            && attacked.getPieceSide() == pov
                            && !pinRay.contains(attack)) {
                        if (getPieceValue(attacked) > getPieceValue(piece) || isHanging(board, attack)) {
                            return true;
                        }
                    }
                }
            }
        }
        return false;
    }

    /**
     * Checks whether a pinned piece restricts an opposing attack or escape option.
     */
    public static boolean isPinPreventsEscape(PuzzleSequence puzzleSequence) {
        List<Board> boards = getAllBoardsToCheck(puzzleSequence);
        Side pov = boards.isEmpty() ? Side.WHITE : boards.get(0).getSideToMove();

        for (Board board : boards) {
            for (Square pinnedSquare : Square.values()) {
                Piece pinnedPiece = board.getPiece(pinnedSquare);
                if (pinnedPiece == Piece.NONE || pinnedPiece.getPieceSide() == pov) continue;

                Set<Square> pinRay = getPinRay(board, pinnedSquare);
                if (pinRay == null) continue;

                for (Square attackerSquare : getAttackers(board, pinnedSquare, pov)) {
                    if (!pinRay.contains(attackerSquare)) continue;

                    Piece attacker = board.getPiece(attackerSquare);
                    if (attacker != Piece.NONE) {
                        if (getPieceValue(pinnedPiece) > getPieceValue(attacker)) {
                            return true;
                        }
                        if (isHanging(board, pinnedSquare) && getAttackers(board, attackerSquare, pov.flip()).isEmpty()) {
                            for (Square targetSq : squareAttacks(board, pinnedSquare)) {
                                if (!pinRay.contains(targetSq)) {
                                    return true;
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
     * Checks whether a move attacks the f2 or f7 weakness next to the opposing king.
     */
    public static boolean isAttackingF2F7(PuzzleSequence puzzleSequence) {
        List<Board> boards = puzzleSequence.boardStates();
        List<Move> moves = puzzleSequence.moveSequence();
        Side pov = boards.isEmpty() ? Side.WHITE : boards.get(0).getSideToMove();
        for (int i = 0; i < moves.size(); i += 2) {
            Move move = moves.get(i);
            Square square = move.getTo();
            if (boards.get(i).getPiece(square) != Piece.NONE && (square == Square.F2 || square == Square.F7)) {
                Square kingSq = (square == Square.F7) ? Square.E8 : Square.E1;
                Piece king = boardAfterMove(puzzleSequence, i).getPiece(kingSq);
                if (king != Piece.NONE && king.getPieceType() == PieceType.KING && king.getPieceSide() != pov) {
                    return true;
                }
            }
        }
        return false;
    }

    /**
     * Evaluates whether the sequence contains a sustained attack against a king-side castled position.
     */
    public static boolean isKingsideAttack(PuzzleSequence puzzleSequence) {
        return isSideAttack(puzzleSequence, 7, List.of(6, 7), 20);
    }

    /**
     * Evaluates whether the sequence contains a sustained attack against a queen-side castled position.
     */
    public static boolean isQueensideAttack(PuzzleSequence puzzleSequence) {
        return isSideAttack(puzzleSequence, 0, List.of(0, 1, 2), 18);
    }

    /**
     * Scores checks and nearby captures to identify a concentrated attack on one side of the board.
     */
    private static boolean isSideAttack(PuzzleSequence puzzleSequence, int cornerFile, List<Integer> kingFiles, int nbPieces) {
        List<Board> boards = puzzleSequence.boardStates();
        List<Move> moves = puzzleSequence.moveSequence();
        if (boards.isEmpty()) return false;
        Side pov = boards.get(0).getSideToMove();
        Board initBoard = boards.get(0);
        Square kingSquare = getKingSquare(initBoard, pov.flip());
        int backRank = pov == Side.WHITE ? 0 : 7;
        if (kingSquare == null || kingSquare.getRank().ordinal() != backRank || !kingFiles.contains(kingSquare.getFile().ordinal())) {
            return false;
        }
        int totalPieces = 0;
        for (Square s : Square.values()) {
            if (initBoard.getPiece(s) != Piece.NONE) totalPieces++;
        }
        if (totalPieces < nbPieces) return false;
        boolean hasCheck = false;
        for (int i = 0; i < moves.size(); i += 2) {
            if (boardAfterMove(puzzleSequence, i).isKingAttacked()) {
                hasCheck = true;
                break;
            }
        }
        if (!hasCheck) return false;

        int score = 0;
        Square corner = Square.values()[backRank * 8 + cornerFile];
        for (int i = 0; i < moves.size(); i += 2) {
            Move move = moves.get(i);
            int cornerDist = Math.max(Math.abs(corner.getFile().ordinal() - move.getTo().getFile().ordinal()),
                    Math.abs(corner.getRank().ordinal() - move.getTo().getRank().ordinal()));
            if (boardAfterMove(puzzleSequence, i).isKingAttacked()) {
                score += 1;
            }
            if (isCaptureMove(boards.get(i), move) && cornerDist <= 3) {
                score += 1;
            } else if (cornerDist >= 5) {
                score -= 1;
            }
        }
        return score >= 2;
    }
}
