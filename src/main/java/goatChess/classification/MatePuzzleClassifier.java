package goatChess.classification;

import com.github.bhlangonijr.chesslib.*;
import com.github.bhlangonijr.chesslib.move.Move;
import goatChess.data.PuzzleType;

import java.util.List;

import static goatChess.classification.ChessUtils.*;
import static goatChess.classification.ChessUtils.squareDistance;

public class MatePuzzleClassifier {
    public static void classifyMatePuzzle(Board board, List<Move> sequence, List<PuzzleType> puzzleTypeList) {
        if (ChessUtils.isMateMove(board, sequence)) {
            puzzleTypeList.add(PuzzleType.MATE);
            puzzleTypeList.add(getMateInXMovesPuzzleType(sequence.size()));
            if (isSmotheredMate(board, sequence)) {
                puzzleTypeList.add(PuzzleType.SMOTHERED_MATE);
            } else if (isBackRankMate(board, sequence)) {
                puzzleTypeList.add(PuzzleType.BACK_RANK_MATE);
            } else if (isAnastasiaMate(board, sequence)) {
                puzzleTypeList.add(PuzzleType.ANASTASIA_MATE);
            } else if (isHookMate(board, sequence)) {
                puzzleTypeList.add(PuzzleType.HOOK_MATE);
            } else if (isArabianMate(board, sequence)) {
                puzzleTypeList.add(PuzzleType.ARABIAN_MATE);
            } else if (isBodenMate(board, sequence, false)) {
                puzzleTypeList.add(PuzzleType.BODEN_MATE);
            } else if (isBodenMate(board, sequence, true)) {
                puzzleTypeList.add(PuzzleType.TWO_BISHOPS_MATE);
            } else if (isDoveTailMate(board, sequence)) {
                puzzleTypeList.add(PuzzleType.DOVE_TAIL_MATE);
            }
        }
    }

    private static PuzzleType getMateInXMovesPuzzleType(int size) {
        int numberOfMoves = (size + 1) / 2; // Each move consists of two half-moves (one for each player)
        return switch (numberOfMoves) {
            case 1 -> PuzzleType.MATE_IN_1;
            case 2 -> PuzzleType.MATE_IN_2;
            case 3 -> PuzzleType.MATE_IN_3;
            case 4 -> PuzzleType.MATE_IN_4;
            default -> PuzzleType.MATE_IN_5_OR_MORE;
        };
    }

    public static boolean isSmotheredMate(Board board, List<Move> sequence) {
        Move lastMove = sequence.get(sequence.size() - 1);
        Board tempBoard = board.clone();
        doMovesTillOneMoveBeforeEndOfMoveSequence(tempBoard, sequence);
        Square kingSquare = getKingSquare(tempBoard, tempBoard.getSideToMove().flip());
        assert kingSquare != null;

        //check if before mating move king has no possible square to move
        if (tempBoard.legalMoves().stream().anyMatch(Move -> Move.getFrom() == kingSquare)) return false;

        tempBoard.doMove(lastMove);

        Piece movedPiece = tempBoard.getPiece(lastMove.getTo());

        return (movedPiece == Piece.WHITE_KNIGHT || movedPiece == Piece.BLACK_KNIGHT);
    }

    public static boolean isBackRankMate(Board board, List<Move> sequence) {
        Board tempBoard = board.clone();
        Square kingSquare = getKingSquare(tempBoard, tempBoard.getSideToMove().flip());
        Move lastMove = sequence.get(sequence.size() - 1);
        doMovesTillEndOfMoveSequence(tempBoard, sequence);
        assert kingSquare != null;
        if (!isBackRankSquare(kingSquare)){
            return false;
        }
        Piece movePieceType = tempBoard.getPiece(lastMove.getTo());
        return isStraightMovingPiece(movePieceType) && isBackRankSquare(lastMove.getTo());
    }

    public static boolean isAnastasiaMate(Board board, List<Move> sequence){
        Board tempBoard = board.clone();
        Side sideToMove = tempBoard.getSideToMove();
        doMovesTillEndOfMoveSequence(tempBoard, sequence);
        Square kingSquare = getKingSquare(tempBoard, sideToMove.flip());
        Move lastMove = sequence.get(sequence.size() - 1);
        assert kingSquare != null;

        if (isSideFileSquare(kingSquare) && !isBackRankSquare(kingSquare)){
            if (lastMove.getTo().getFile() == kingSquare.getFile() && isStraightMovingPiece(tempBoard.getPiece(lastMove.getTo()))){
                if (kingSquare.getFile() != File.FILE_A){
                    tempBoard = flipHorizontalBoard(tempBoard);
                    kingSquare = getKingSquare(tempBoard, sideToMove.flip());
                }

                if (kingSquare == null) return false;

                int rankIdx = kingSquare.getRank().ordinal();
                int fileIdx = kingSquare.getFile().ordinal();

                int blockingIndex = rankIdx * 8 + fileIdx + 1;
                if (blockingIndex >= 64) return false;
                Piece blockerPiece = tempBoard.getPiece(Square.values()[blockingIndex]);

                if (blockerPiece != Piece.NONE && blockerPiece.getPieceSide().flip() == sideToMove){
                    int knightIndex = rankIdx * 8 + fileIdx + 3;
                    if (knightIndex >= 64) return false;
                    Piece knightPiece = tempBoard.getPiece(Square.values()[knightIndex]);

                    return knightPiece.getPieceType() == PieceType.KNIGHT && knightPiece.getPieceSide() == sideToMove;
                }
            }
        }
        return false;
    }

    public static boolean isHookMate(Board board, List<Move> sequence) {
        Board tempBoard = board.clone();
        Side sideToMove = tempBoard.getSideToMove();
        Move lastMove = sequence.get(sequence.size() - 1);
        doMovesTillEndOfMoveSequence(tempBoard, sequence);
        Square kingSquare = getKingSquare(tempBoard, sideToMove.flip());
        assert kingSquare != null;

        if (tempBoard.getPiece(lastMove.getTo()).getPieceType() == PieceType.ROOK && squareDistance(lastMove.getTo(), kingSquare) == 1){
            for (Square rookDefenderSquare : getAttackers(tempBoard, lastMove.getTo(), sideToMove)){
                Piece rookDefenderPiece = tempBoard.getPiece(rookDefenderSquare);
                if (rookDefenderPiece.getPieceType() == PieceType.KNIGHT && squareDistance(rookDefenderSquare, kingSquare) == 1){
                    for (Square knightDefenderSquare : getAttackers(tempBoard, rookDefenderSquare, sideToMove)){
                        Piece knightDefenderPiece = tempBoard.getPiece(knightDefenderSquare);
                        if (knightDefenderPiece.getPieceType() == PieceType.PAWN){
                            return true;
                        }
                    }
                }
            }
        }
        return false;
    }

    public static boolean isArabianMate(Board board, List<Move> sequence) {
        Board tempBoard = board.clone();
        Side sideToMove = tempBoard.getSideToMove();
        Move lastMove = sequence.get(sequence.size() - 1);
        doMovesTillEndOfMoveSequence(tempBoard, sequence);
        Square kingSquare = getKingSquare(tempBoard, sideToMove.flip());
        assert kingSquare != null;

        Piece movedPiece = tempBoard.getPiece(lastMove.getTo());
        if (movedPiece.getPieceType() == PieceType.ROOK && squareDistance(lastMove.getTo(), kingSquare) == 1){
            for (Square rookDefenderSquare : getAttackers(tempBoard, lastMove.getTo(), sideToMove)){
                Piece rookDefenderPiece = tempBoard.getPiece(rookDefenderSquare);
                if (rookDefenderPiece.getPieceType() == PieceType.KNIGHT &&
                    horizontalDistance(rookDefenderSquare, kingSquare) == 2 &&
                    verticalDistance(rookDefenderSquare, kingSquare) == 2 ){
                    return true;
                }
            }
        }
        return false;
    }

    public static boolean isBodenMate(Board board, List<Move> sequence, boolean checkForTwoBishopsMate) {
        //enable flag to check for two bishops mate
        Board tempBoard = board.clone();
        Side sideToMove = tempBoard.getSideToMove();
        Move lastMove = sequence.get(sequence.size() - 1);
        doMovesTillEndOfMoveSequence(tempBoard, sequence);
        Square kingSquare = getKingSquare(tempBoard, sideToMove.flip());
        List<Square> bishopSquares = getSquaresOfPiecesOfType(tempBoard, PieceType.BISHOP, sideToMove);
        assert kingSquare != null;

        if (bishopSquares.size() < 2 || tempBoard.getPiece(lastMove.getTo()).getPieceType() != PieceType.BISHOP) {
            return false;
        }

        // Check if all squares adjacent to the king are either occupied by the king's own pieces or attacked by the opponent's pieces, and that the only attackers are bishops.
        for (Square s : Square.values()) {
            if (squareDistance(s, kingSquare) < 2) {
                List<Piece> attackers = getAttackersPieces(tempBoard, s, sideToMove);
                if (!attackers.isEmpty()) {
                    for (Piece p : attackers) {
                        if (p.getPieceType() != PieceType.BISHOP) {
                            if (checkForTwoBishopsMate && p.getPieceType() == PieceType.KING) {
                                continue; // Allow the king to attack adjacent squares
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

    public static boolean isDoveTailMate(Board board, List<Move> sequence) {
        Board tempBoard = board.clone();
        Side sideToMove = tempBoard.getSideToMove();
        Move lastMove = sequence.get(sequence.size() - 1);
        doMovesTillEndOfMoveSequence(tempBoard, sequence);
        Square kingSquare = getKingSquare(tempBoard, sideToMove.flip());
        assert kingSquare != null;

        if (isSideFileSquare(kingSquare) || isBackRankSquare(kingSquare)) {
            return false;
        }

        Square movedPieceSquare = lastMove.getTo();
        Piece movedPiece = tempBoard.getPiece(movedPieceSquare);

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

                List<Square> attackerSquares = getAttackers(tempBoard, s, sideToMove);

                if (attackerSquares.size() == 1 && attackerSquares.get(0).equals(movedPieceSquare)) {
                    if (tempBoard.getPiece(s) != Piece.NONE) {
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
