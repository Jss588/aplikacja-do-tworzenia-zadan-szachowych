package goatChess.classification;

import com.github.bhlangonijr.chesslib.*;
import com.github.bhlangonijr.chesslib.move.Move;
import goatChess.data.PuzzleType;

import java.util.List;

import static goatChess.classification.ChessUtils.*;

public class MatePuzzleClassifier {
    public static void classifyMatePuzzle(Board board, List<Move> sequence, List<PuzzleType> puzzleTypeList) {
        if (isScholarsMate(board, sequence)) {
            puzzleTypeList.add(PuzzleType.SCHOLARS_MATE);
        }
        else if (isSmotheredMate(board, sequence)){
            puzzleTypeList.add(PuzzleType.SMOTHERED_MATE);
        }
        else if (isBackRankMate(board, sequence)) {
            puzzleTypeList.add(PuzzleType.BACK_RANK_MATE);
        }
    }

    public static boolean isScholarsMate(Board board, List<Move> sequence) {
        Move lastMove = sequence.get(sequence.size() - 1);
        Board tempBoard = board.clone();
        doMovesTillEndOfMoveSequence(tempBoard, sequence);

        if (!tempBoard.isMated()) return false;

        Piece movedPiece = tempBoard.getPiece(lastMove.getTo());
        return (movedPiece == Piece.WHITE_QUEEN || movedPiece == Piece.BLACK_QUEEN) &&
                (lastMove.getTo() == Square.F7) ||
                (lastMove.getTo() == Square.F2);
    }

    public static boolean isSmotheredMate(Board board, List<Move> sequence) {
        Move lastMove = sequence.get(sequence.size() - 1);
        Board tempBoard = board.clone();
        doMovesTillOneMoveBeforeEndOfMoveSequence(tempBoard, sequence);
        Square kingSquare = getKingSquare(tempBoard, tempBoard.getSideToMove().flip());
        if (kingSquare == null) return false;
        //check if before mating move king has no possible square to move
        if (tempBoard.legalMoves().stream().anyMatch(Move -> Move.getFrom() == kingSquare)) return false;

        tempBoard.doMove(lastMove);

        Piece movedPiece = tempBoard.getPiece(lastMove.getTo());

        return (movedPiece == Piece.WHITE_KNIGHT || movedPiece == Piece.BLACK_KNIGHT);
    }

    public static boolean isBackRankMate(Board board, List<Move> sequence) {
        Board tempBoard = board.clone();
        Square kingSquare = getKingSquare(tempBoard, tempBoard.getSideToMove().flip());
        if (kingSquare == null || !isBackRankSquare(kingSquare)){
            return false;
        }
        Move lastMove = sequence.get(sequence.size() - 1);
        Piece movePieceType = tempBoard.getPiece(lastMove.getFrom());
        return isStraightMovingPiece(movePieceType) && isBackRankSquare(lastMove.getTo());
    }

    public static boolean isAnastasiaMate(Board board, List<Move> sequence){
        Board tempBoard = board.clone();
        Square kingSquare = getKingSquare(tempBoard, tempBoard.getSideToMove().flip());
        doMovesTillOneMoveBeforeEndOfMoveSequence(board, sequence);
        Move lastMove = sequence.get(sequence.size() - 1);
        if (kingSquare != null && isSideFileSquare(kingSquare) && !isBackRankSquare(kingSquare)){
            if (lastMove.getTo().getFile() == kingSquare.getFile() && isStraightMovingPiece(board.getPiece(lastMove.getFrom()))){
                if (kingSquare.getFile() != File.FILE_A){
                    //tempBoard = flipHorizontaly(tempBoard);
                    System.out.println("empty");
                }
            }
        }
        return  false;
    }
}
