package goatChess.classification;

import com.github.bhlangonijr.chesslib.*;
import com.github.bhlangonijr.chesslib.move.Move;
import goatChess.data.PuzzleType;

import java.util.List;

import static goatChess.classification.ChessUtils.*;

public class PositionalMotifPuzzleClassifier {

    public static void classifyPositionalMotifPuzzle(Board board, List<Move> bestMoveSequence, List<PuzzleType> puzzleTypeList) {
        if (isAttractionPuzzle(board, bestMoveSequence)) {
            puzzleTypeList.add(PuzzleType.ATTRACTION);
        }

        if (isDeflectionPuzzle(board, bestMoveSequence)) {
            puzzleTypeList.add(PuzzleType.DEFLECTION);
        }
        else if (isOverloadingPuzzle(board, bestMoveSequence)) {
            puzzleTypeList.add(PuzzleType.OVERLOADING);
        }

        if (isDefensiveMovePuzzle(board, bestMoveSequence) || isCheckEscapePuzzle(board, bestMoveSequence)) {
            puzzleTypeList.add(PuzzleType.DEFENSIVE_MOVE);
        }
    }

    public static boolean isAttractionPuzzle(Board board, List<Move> sequence) {
        Side sideToMove = board.getSideToMove();
        Board tempBoard = board.clone();

        for (int i = 0; i < sequence.size(); i++) {
            Move move = sequence.get(i);
            tempBoard.doMove(move);

            if (tempBoard.getSideToMove() == sideToMove) {
                continue;
            }

            if (i + 1 >= sequence.size()) {
                break;
            }
            Move opponentMove = sequence.get(i + 1);

            if (opponentMove != null && opponentMove.getTo().equals(move.getTo())) {
                Piece attractedPiece = tempBoard.getPiece(opponentMove.getFrom());

                if (attractedPiece != null && isAttractionPiece(attractedPiece)) {
                    Square attractedSquare = opponentMove.getTo();

                    if (i + 2 >= sequence.size()) {
                        break;
                    }
                    Move followingMove = sequence.get(i + 2);

                    if (followingMove != null) {


                        Board tempBoard2 = board.clone();
                        for (int j = 0; j <= i + 2; j++) {
                            tempBoard2.doMove(sequence.get(j));
                        }

                        List<Square> movesToAttractedSquare = getAttackers(tempBoard2, attractedSquare, sideToMove);

                        if (movesToAttractedSquare.contains(followingMove.getTo())) {

                            if (attractedPiece.getPieceType() == PieceType.KING) {
                                return true;
                            }

                            if (i + 4 < sequence.size()) {
                                Move nextNextMove = sequence.get(i + 4);
                                if (nextNextMove != null && nextNextMove.getTo().equals(attractedSquare)) {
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

    public static boolean isDeflectionPuzzle(Board board, List<Move> sequence) {
        for (int i = 2; i < sequence.size(); i += 2){
            Move playerMove = sequence.get(i);
            Board parentBoard = board.clone();

            for (int j = 0; j < i; j++) {
                parentBoard.doMove(sequence.get(j));
            }

            Piece capturedPiece = parentBoard.getPiece(playerMove.getTo());

            boolean isPromotion = playerMove.getPromotion() != null && playerMove.getPromotion().getPieceType() != PieceType.NONE;

            if (capturedPiece == Piece.NONE && !isPromotion) {
                continue;
            }

            Piece capturingPiece = parentBoard.getPiece(playerMove.getFrom());

            if (capturingPiece == null || capturingPiece == Piece.NONE) {
                continue;
            }

            if (capturedPiece != Piece.NONE
                    && getPieceValue(capturedPiece.getPieceType())
                    > getPieceValue(capturingPiece.getPieceType())) {
                continue;
            }

            Square square = playerMove.getTo();

            Move prevOpMove = sequence.get(i - 1);

            Board grandpaBoard = board.clone();
            for (int j = 0; j < i - 1; j++) {
                grandpaBoard.doMove(sequence.get(j));
            }

            Move prevPlayerMove = sequence.get(i - 2);

            Board grandpaParentBoard = board.clone();
            for (int j = 0; j < i - 2; j++) {
                grandpaParentBoard.doMove(sequence.get(j));
            }

            Piece prevPlayerCapture = grandpaParentBoard.getPiece(prevPlayerMove.getTo());

            Piece prevPlayerMovingPiece = grandpaParentBoard.getPiece(prevPlayerMove.getFrom());

            boolean condition1 = prevPlayerCapture == Piece.NONE || (prevPlayerMovingPiece != null && prevPlayerMovingPiece != Piece.NONE && getPieceValue(prevPlayerCapture.getPieceType()) < getPieceValue(prevPlayerMovingPiece.getPieceType()));

            boolean condition2 = !square.equals(prevOpMove.getTo());

            boolean condition3 = !square.equals(prevPlayerMove.getTo());

            boolean condition4 = prevOpMove.getTo().equals(prevPlayerMove.getTo()) || grandpaBoard.isKingAttacked();

            List<Square> grandpaAttacks = squareAttacks(grandpaBoard, prevOpMove.getFrom());

            boolean promotionCondition = isPromotion && playerMove.getTo().getFile() == prevOpMove.getFrom().getFile() && grandpaAttacks.contains(playerMove.getFrom());

            boolean condition5 = grandpaAttacks.contains(square) || promotionCondition;

            List<Square> parentAttacks = squareAttacks(parentBoard, prevOpMove.getTo());

            boolean condition6 = !parentAttacks.contains(square);

//            System.out.println("Deflection [" + i + "] conditions: " + condition1 + ", " + condition2 + ", " + condition3 + ", " + condition4 + ", " + condition5 + ", " + condition6);

            if (condition1 && condition2 && condition3 && condition4 && condition5 && condition6) {
                return true;
            }
        }

        return false;
    }

    public static boolean isOverloadingPuzzle(Board board, List<Move> sequence){
        return false;
    }

    public static boolean isAdvancedPawnPuzzle(Board board, List<Move> sequence) {
        Board tempBoard = board.clone();
        Side sideToMove = board.getSideToMove();
        for (int i = 0 ; i < sequence.size(); i = i + 2) {
            Move playerMove = sequence.get(i);
            tempBoard.doMove(playerMove);
            if (tempBoard.getSideToMove() != sideToMove) {
                continue;
            }
            else{
                if (isAdvancedPawnMove(playerMove, tempBoard)) {
                    return true;
                }
            }

        }
        return false;
    }

    public static boolean isDoubleCheckPuzzle(Board board, List<Move> sequence) {
        Board tempBoard = board.clone();
        Side sideToMove = board.getSideToMove();
        for (int i = 0 ; i < sequence.size(); i = i + 2) {
            Move playerMove = sequence.get(i);
            tempBoard.doMove(playerMove);
            if (tempBoard.getSideToMove() != sideToMove) {
                continue;
            }
            else{
                Square kingSquare = tempBoard.getKingSquare(sideToMove);
                List<Square> attackers = getAttackers(tempBoard, kingSquare, sideToMove.flip());
                if (attackers.size() >= 2) {
                    return true;
                }
            }

        }
        return false;
    }

    public static boolean isQuietMovePuzzle(Board board, List<Move> sequence) {
        Board tempBoard = board.clone();
        Side sideToMove = board.getSideToMove();
        for (int i = 0 ; i < sequence.size(); i++) {
            Move playerMove = sequence.get(i);
            Board prevBoard = tempBoard.clone();
            if (tempBoard.getSideToMove() == sideToMove &&
                    sequence.size() > 2 &&
                    i <= sequence.size() - 2 && // Not the last move
                    !tempBoard.isKingAttacked() &&
                    !prevBoard.isKingAttacked() &&
                    !isCaptureMove(tempBoard, playerMove) &&
                    opponentPiecesSquareAttacks(tempBoard, playerMove.getTo()).isEmpty() &&
                    !isAdvancedPawnMove(playerMove, tempBoard) &&
                    !isKingMove(playerMove, tempBoard)
            ) {
                return true;
            }
            tempBoard.doMove(playerMove);
        }
        return false;
    }

    public static boolean isDefensiveMovePuzzle(Board board, List<Move> sequence) {
        Board tempBoard = board.clone();
        for (int i = 0 ; i < sequence.size() - 1; i++) {
            Move playerMove = sequence.get(i);
            tempBoard.doMove(playerMove);
        }
        if (tempBoard.legalMoves().size() < 3) {
            return false;
        }
        boolean isCaptureMove = isCaptureMove(tempBoard, sequence.get(sequence.size() - 1));
        Move lastOpponentMove = sequence.get(sequence.size() - 1);
        tempBoard.doMove(lastOpponentMove);
        if (tempBoard.isKingAttacked() || isCaptureMove) {
            return false;
        }
        if (!opponentPiecesSquareAttacks(tempBoard, lastOpponentMove.getTo()).isEmpty()) {
            return false;
        }
        return !isAdvancedPawnMove(lastOpponentMove, tempBoard);
    }

    public static boolean isCheckEscapePuzzle(Board board, List<Move> sequence) {
        Board tempBoard = board.clone();
        Side sideToMove = board.getSideToMove();
        Board prevBoard;
        for (Move playerMove : sequence) {
            prevBoard = tempBoard.clone();
            if (isCaptureMove(tempBoard, playerMove)) {
                return false;
            }
            tempBoard.doMove(playerMove);
            if (tempBoard.getSideToMove() != sideToMove) {
                continue;
            }
            if (prevBoard.isKingAttacked()) {
                return false;
            }
            if (prevBoard.legalMoves().size() < 3) {
                return false;
            } else if (tempBoard.isKingAttacked()) {
                return true;
            }
        }
        return false;
    }
}
