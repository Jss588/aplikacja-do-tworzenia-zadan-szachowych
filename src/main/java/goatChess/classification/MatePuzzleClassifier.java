package goatChess.classification;

import com.github.bhlangonijr.chesslib.*;
import com.github.bhlangonijr.chesslib.move.Move;
import goatChess.data.PuzzleType;
import goatChess.data.PuzzleSequence;

import java.util.List;

import static goatChess.classification.ChessUtils.*;

/**
 * Classifies mating sequences and recognizes several named mating patterns.
 */
public class MatePuzzleClassifier {
    /**
     * Adds mate, mate-length, and the first matching named-mate types to the result list.
     */
    public static void classifyMatePuzzle(PuzzleSequence puzzleSequence, List<PuzzleType> puzzleTypeList) {
        if (isMateMove(puzzleSequence)) {
            puzzleTypeList.add(PuzzleType.MATE);
            puzzleTypeList.add(getMateInXMovesPuzzleType(puzzleSequence.moveSequence().size()));
            if (isSmotheredMate(puzzleSequence)) {
                puzzleTypeList.add(PuzzleType.SMOTHERED_MATE);
            } else if (isBackRankMate(puzzleSequence)) {
                puzzleTypeList.add(PuzzleType.BACK_RANK_MATE);
            } else if (isAnastasiaMate(puzzleSequence)) {
                puzzleTypeList.add(PuzzleType.ANASTASIA_MATE);
            } else if (isHookMate(puzzleSequence)) {
                puzzleTypeList.add(PuzzleType.HOOK_MATE);
            } else if (isArabianMate(puzzleSequence)) {
                 puzzleTypeList.add(PuzzleType.ARABIAN_MATE);
            } else if (isBodenMate(puzzleSequence, false)) {
                puzzleTypeList.add(PuzzleType.BODEN_MATE);
            } else if (isBodenMate(puzzleSequence, true)) {
                puzzleTypeList.add(PuzzleType.TWO_BISHOPS_MATE);
            } else if (isDoveTailMate(puzzleSequence)) {
                puzzleTypeList.add(PuzzleType.DOVE_TAIL_MATE);
            }
        }
    }

    /**
     * Maps the number of player moves in a sequence to its mate-length category.
     */
    private static PuzzleType getMateInXMovesPuzzleType(int size) {
        int numberOfMoves = (size + 1) / 2;
        return switch (numberOfMoves) {
            case 1 -> PuzzleType.MATE_IN_1;
            case 2 -> PuzzleType.MATE_IN_2;
            case 3 -> PuzzleType.MATE_IN_3;
            case 4 -> PuzzleType.MATE_IN_4;
            default -> PuzzleType.MATE_IN_5_OR_MORE;
        };
    }

    /**
     * Checks whether the final move of the sequence checkmates the defending king.
     */
    public static boolean isMateMove(PuzzleSequence puzzleSequence) {
        List<Board> boards = puzzleSequence.boardStates();
        List<Move> moves = puzzleSequence.moveSequence();
        if (boards.isEmpty() || moves.isEmpty()) return false;

        Board lastBoard = boards.get(boards.size() - 1).clone();
        lastBoard.doMove(moves.get(moves.size() - 1));
        return lastBoard.isMated();
    }

    /**
     * Checks for knight checkmate with every adjacent king square occupied or unavailable.
     */
    public static boolean isSmotheredMate(PuzzleSequence puzzleSequence) {
        List<Board> boards = puzzleSequence.boardStates();
        List<Move> moves = puzzleSequence.moveSequence();
        if (boards.isEmpty() || moves.isEmpty()) return false;

        int lastIdx = moves.size() - 1;
        Board boardBeforeLast = boards.get(lastIdx).clone();
        Move lastMove = moves.get(lastIdx);

        Side sideToMove = boardBeforeLast.getSideToMove();
        Square kingSquare = getKingSquare(boardBeforeLast, sideToMove.flip());
        if (kingSquare == null) return false;

        Board finalBoard = boardBeforeLast.clone();
        finalBoard.doMove(lastMove);

        Piece movedPiece = finalBoard.getPiece(lastMove.getTo());
        if (movedPiece == Piece.NONE || movedPiece.getPieceType() != PieceType.KNIGHT) {
            return false;
        }
        for (Square square : Square.values()) {
            if (squareDistance(square, kingSquare) == 1 &&
                    finalBoard.getPiece(square) == Piece.NONE &&
                    square != Square.NONE
            ) {
                return false;
            }
        }
        return !getAttackers(finalBoard, kingSquare, finalBoard.getSideToMove()).isEmpty();
    }

    /**
     * Checks for checkmate on a back-rank king caused by a back-rank attacker.
     */
    public static boolean isBackRankMate(PuzzleSequence puzzleSequence) {
        List<Board> boards = puzzleSequence.boardStates();
        List<Move> moves = puzzleSequence.moveSequence();
        if (boards.isEmpty() || moves.isEmpty()) return false;

        int lastIdx = moves.size() - 1;
        Board boardBeforeLast = boards.get(lastIdx).clone();
        Move lastMove = moves.get(lastIdx);
        Board finalBoard = boardBeforeLast.clone();
        finalBoard.doMove(lastMove);

        if (!finalBoard.isMated()) {
            System.out.println(finalBoard.getFen());
            return false;
        }

        Square kingSquare = getKingSquare(finalBoard, finalBoard.getSideToMove());
        if (kingSquare == null || !isBackRankSquare(kingSquare)) {
            return false;
        }

        for (Square checker : getAttackers(finalBoard, kingSquare, finalBoard.getSideToMove().flip())) {
            if (isBackRankSquare(checker)) {
                return true;
            }
        }
        return false;
    }

    /**
     * Checks for the rook-or-queen and knight arrangement characteristic of Anastasia mate.
     */
    public static boolean isAnastasiaMate(PuzzleSequence puzzleSequence){
        List<Board> boards = puzzleSequence.boardStates();
        List<Move> moves = puzzleSequence.moveSequence();
        if (boards.isEmpty() || moves.isEmpty()) return false;

        int lastIdx = moves.size() - 1;
        Board boardBeforeLast = boards.get(lastIdx).clone();
        Move lastMove = moves.get(lastIdx);
        Board finalBoard = boardBeforeLast.clone();
        finalBoard.doMove(lastMove);

        if (!finalBoard.isMated()) return false;

        Side defendingSide = finalBoard.getSideToMove();
        Square kingSquare = getKingSquare(finalBoard, defendingSide);
        if (kingSquare == null) return false;

        if (isSideFileSquare(kingSquare) && !isBackRankSquare(kingSquare)){
            Piece movedPiece = finalBoard.getPiece(lastMove.getTo());
            if (lastMove.getTo().getFile() == kingSquare.getFile()
                    && movedPiece != Piece.NONE
                    && (movedPiece.getPieceType() == PieceType.QUEEN
                    || movedPiece.getPieceType() == PieceType.ROOK)){
                Board workBoard = finalBoard.clone();
                if (kingSquare.getFile() != File.FILE_A){
                    workBoard = flipHorizontalBoard(workBoard);
                    kingSquare = getKingSquare(workBoard, defendingSide);
                }

                if (kingSquare == null) return false;

                int rankIdx = kingSquare.getRank().ordinal();
                int fileIdx = kingSquare.getFile().ordinal();

                int blockingIndex = rankIdx * 8 + fileIdx + 1;
                if (blockingIndex >= 64) return false;
                Piece blockerPiece = workBoard.getPiece(Square.values()[blockingIndex]);

                if (blockerPiece != Piece.NONE && blockerPiece.getPieceSide() == defendingSide){
                    int knightIndex = rankIdx * 8 + fileIdx + 3;
                    if (knightIndex >= 64) return false;
                    Piece knightPiece = workBoard.getPiece(Square.values()[knightIndex]);

                    return knightPiece.getPieceType() == PieceType.KNIGHT && knightPiece.getPieceSide() == defendingSide.flip();
                }
            }
        }
        return false;
    }

    /**
     * Checks for a mating rook supported by a nearby knight and pawn hook.
     */
    public static boolean isHookMate(PuzzleSequence puzzleSequence) {
        List<Board> boards = puzzleSequence.boardStates();
        List<Move> moves = puzzleSequence.moveSequence();
        if (boards.isEmpty() || moves.isEmpty()) return false;

        int lastIdx = moves.size() - 1;
        Board boardBeforeLast = boards.get(lastIdx).clone();
        Move lastMove = moves.get(lastIdx);
        Board finalBoard = boardBeforeLast.clone();
        finalBoard.doMove(lastMove);

        if (!finalBoard.isMated()) return false;

        Side defendingSide = finalBoard.getSideToMove();
        Side attackingSide = defendingSide.flip();
        Square kingSquare = getKingSquare(finalBoard, defendingSide);
        if (kingSquare == null) return false;

        if (finalBoard.getPiece(lastMove.getTo()).getPieceType() == PieceType.ROOK && squareDistance(lastMove.getTo(), kingSquare) == 1){
            for (Square rookDefenderSquare : getAttackers(finalBoard, lastMove.getTo(), attackingSide)){
                Piece rookDefenderPiece = finalBoard.getPiece(rookDefenderSquare);
                if (rookDefenderPiece.getPieceType() == PieceType.KNIGHT && squareDistance(rookDefenderSquare, kingSquare) == 1){
                    for (Square knightDefenderSquare : getAttackers(finalBoard, rookDefenderSquare, attackingSide)){
                        Piece knightDefenderPiece = finalBoard.getPiece(knightDefenderSquare);
                        if (knightDefenderPiece.getPieceType() == PieceType.PAWN){
                            return true;
                        }
                    }
                }
            }
        }
        return false;
    }

    /**
     * Checks for a mating rook supported by a knight at the characteristic diagonal distance.
     */
    public static boolean isArabianMate(PuzzleSequence puzzleSequence) {
        List<Board> boards = puzzleSequence.boardStates();
        List<Move> moves = puzzleSequence.moveSequence();
        if (boards.isEmpty() || moves.isEmpty()) return false;

        int lastIdx = moves.size() - 1;
        Board boardBeforeLast = boards.get(lastIdx).clone();
        Move lastMove = moves.get(lastIdx);
        Board finalBoard = boardBeforeLast.clone();
        finalBoard.doMove(lastMove);

        if (!finalBoard.isMated()) return false;

        Side defendingSide = finalBoard.getSideToMove();
        Side attackingSide = defendingSide.flip();
        Square kingSquare = getKingSquare(finalBoard, defendingSide);
        if (kingSquare == null) return false;

        Piece movedPiece = finalBoard.getPiece(lastMove.getTo());
        if (movedPiece.getPieceType() == PieceType.ROOK && squareDistance(lastMove.getTo(), kingSquare) == 1){
            for (Square rookDefenderSquare : getAttackers(finalBoard, lastMove.getTo(), attackingSide)){
                Piece rookDefenderPiece = finalBoard.getPiece(rookDefenderSquare);
                if (rookDefenderPiece.getPieceType() == PieceType.KNIGHT &&
                        horizontalDistance(rookDefenderSquare, kingSquare) == 2 &&
                        verticalDistance(rookDefenderSquare, kingSquare) == 2 ){
                    return true;
                }
            }
        }
        return false;
    }

    /**
     * Checks for a two-bishop mating net, optionally allowing the supporting king.
     */
    public static boolean isBodenMate(PuzzleSequence puzzleSequence, boolean checkForTwoBishopsMate) {
        List<Board> boards = puzzleSequence.boardStates();
        List<Move> moves = puzzleSequence.moveSequence();
        if (boards.isEmpty() || moves.isEmpty()) return false;

        int lastIdx = moves.size() - 1;
        Board boardBeforeLast = boards.get(lastIdx).clone();
        Move lastMove = moves.get(lastIdx);
        Board finalBoard = boardBeforeLast.clone();
        finalBoard.doMove(lastMove);

        if (!finalBoard.isMated()) return false;

        Side defendingSide = finalBoard.getSideToMove();
        Side attackingSide = defendingSide.flip();
        Square kingSquare = getKingSquare(finalBoard, defendingSide);
        List<Square> bishopSquares = getSquaresOfPiecesOfType(finalBoard, PieceType.BISHOP, attackingSide);
        if (kingSquare == null) return false;

        if (bishopSquares.size() < 2) {
            return false;
        }

        for (Square s : Square.values()) {
            if (squareDistance(s, kingSquare) < 2) {
                List<Piece> attackers = getAttackersPieces(finalBoard, s, attackingSide);
                if (!attackers.isEmpty()) {
                    for (Piece p : attackers) {
                        if (p.getPieceType() != PieceType.BISHOP) {
                            if (checkForTwoBishopsMate && p.getPieceType() == PieceType.KING) {
                                continue;
                            }
                            return false;
                        }
                    }
                }
            }
        }
        int kingFile = kingSquare.getFile().ordinal();
        int b1File = bishopSquares.get(0).getFile().ordinal();
        int b2File = bishopSquares.get(1).getFile().ordinal();

        boolean b1LeftOfKing = b1File < kingFile;
        boolean b2RightOfKing = b2File > kingFile;
        boolean b1RightOfKing = b1File > kingFile;
        boolean b2LeftOfKing = b2File < kingFile;

        boolean b1NotLeftOfKing = b1File >= kingFile;
        boolean b2NotRightOfKing = b2File <= kingFile;
        boolean b1NotRightOfKing = b1File <= kingFile;
        boolean b2NotLeftOfKing = b2File >= kingFile;

        if (!checkForTwoBishopsMate) {
            return (b1LeftOfKing && b2RightOfKing) || (b1RightOfKing && b2LeftOfKing);
        }
        return (b1LeftOfKing && b2NotRightOfKing) || (b1NotLeftOfKing && b2RightOfKing) || (b1RightOfKing && b2NotLeftOfKing) || (b1NotRightOfKing && b2LeftOfKing);
    }

    /**
     * Checks for the queen-based dovetail mating pattern around a centrally placed king.
     */
    public static boolean isDoveTailMate(PuzzleSequence puzzleSequence) {
        List<Board> boards = puzzleSequence.boardStates();
        List<Move> moves = puzzleSequence.moveSequence();
        if (boards.isEmpty() || moves.isEmpty()) return false;

        int lastIdx = moves.size() - 1;
        Board boardBeforeLast = boards.get(lastIdx).clone();
        Move lastMove = moves.get(lastIdx);
        Board finalBoard = boardBeforeLast.clone();
        finalBoard.doMove(lastMove);

        if (!finalBoard.isMated()) return false;

        Side defendingSide = finalBoard.getSideToMove();
        Side attackingSide = defendingSide.flip();
        Square kingSquare = getKingSquare(finalBoard, defendingSide);
        if (kingSquare == null) return false;

        if (isSideFileSquare(kingSquare) || isBackRankSquare(kingSquare)) {
            return false;
        }

        Square movedPieceSquare = lastMove.getTo();
        Piece movedPiece = finalBoard.getPiece(movedPieceSquare);

        if (movedPiece.getPieceType() != PieceType.QUEEN ||
                movedPieceSquare.getFile() == kingSquare.getFile() ||
                movedPieceSquare.getRank() == kingSquare.getRank() ||
                squareDistance(movedPieceSquare, kingSquare) > 1 ){
            return false;
        }

        for (Square s : Square.values()) {
            if (squareDistance(s, kingSquare) == 1) {
                if (s.equals(movedPieceSquare)) {
                    continue;
                }

                List<Square> attackerSquares = getAttackers(finalBoard, s, attackingSide);

                if (attackerSquares.size() == 1 && attackerSquares.get(0).equals(movedPieceSquare)) {
                    if (finalBoard.getPiece(s) != Piece.NONE) {
                        return false;
                    }
                } else if (!attackerSquares.isEmpty()) {
                    return false;
                }
            }
        }
        return true;
    }
}