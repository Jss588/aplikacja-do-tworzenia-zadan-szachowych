package goatChess.classification;

import com.github.bhlangonijr.chesslib.*;
import com.github.bhlangonijr.chesslib.move.Move;
import goatChess.data.PuzzleType;
import goatChess.data.PuzzleSequence;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import static goatChess.classification.ChessUtils.*;

public class PositionalMotifPuzzleClassifier {

    public static void classifyPositionalMotifPuzzle(PuzzleSequence puzzleSequence, List<PuzzleType> puzzleTypeList) {
        if (isAttractionPuzzle(puzzleSequence)) {
            puzzleTypeList.add(PuzzleType.ATTRACTION);
        }

        if (isDeflectionPuzzle(puzzleSequence)) {
            puzzleTypeList.add(PuzzleType.DEFLECTION);
        } else if (isOverloadingPuzzle(puzzleSequence)) {
            puzzleTypeList.add(PuzzleType.OVERLOADING);
        }

        if (isAdvancedPawnPuzzle(puzzleSequence)) {
            puzzleTypeList.add(PuzzleType.ADVANCED_PAWN);
        }

        if (isDoubleCheckPuzzle(puzzleSequence)) {
            puzzleTypeList.add(PuzzleType.DOUBLE_CHECK);
        }

        if (isQuietMovePuzzle(puzzleSequence)) {
            puzzleTypeList.add(PuzzleType.QUIET_MOVE);
        }

        if (isDefensiveMovePuzzle(puzzleSequence) || isCheckEscapePuzzle(puzzleSequence)) {
            puzzleTypeList.add(PuzzleType.DEFENSIVE_MOVE);
        }

        if (isSacrifice(puzzleSequence)) {
            puzzleTypeList.add(PuzzleType.SACRIFICE);
        }

        if (isXRayPuzzle(puzzleSequence)) {
            puzzleTypeList.add(PuzzleType.X_RAY_ATTACK);
        }

        if (isForkPuzzle(puzzleSequence)) {
            puzzleTypeList.add(PuzzleType.FORK);
        }

        if (isHangingPiecePuzzle(puzzleSequence)) {
            puzzleTypeList.add(PuzzleType.HANGING_PIECE);
        }

        if (isTrappedPiecePuzzle(puzzleSequence)) {
            puzzleTypeList.add(PuzzleType.TRAPPED_PIECE);
        }

        if (isDiscoveredAttackPuzzle(puzzleSequence)) {
            puzzleTypeList.add(PuzzleType.DISCOVERED_ATTACK);
        }

        if (isExposedKingPuzzle(puzzleSequence)) {
            puzzleTypeList.add(PuzzleType.EXPOSED_KING);
        }

        if (isSkewerPuzzle(puzzleSequence)) {
            puzzleTypeList.add(PuzzleType.SKEWER);
        }

        if (isCollinearPuzzle(puzzleSequence)) {
            puzzleTypeList.add(PuzzleType.COLLINEAR_MOVE);
        }

        if (isSelfInterference(puzzleSequence) || isInterference(puzzleSequence)) {
            puzzleTypeList.add(PuzzleType.INTERFERENCE);
        }

        if (isIntermezzo(puzzleSequence)) {
                puzzleTypeList.add(PuzzleType.INTERMEZZO);
        }

        if (isPinPreventsAttack(puzzleSequence) || isPinPreventsEscape(puzzleSequence)) {
            puzzleTypeList.add(PuzzleType.PIN);
        }

        if (isAttackingF2F7(puzzleSequence)) {
            puzzleTypeList.add(PuzzleType.ATTACKING_F2_F7);
        }

        if (isClearance(puzzleSequence)) {
            puzzleTypeList.add(PuzzleType.CLEARANCE);
        }

        if (isEnPassant(puzzleSequence)) {
            puzzleTypeList.add(PuzzleType.EN_PASSANT);
        }

        if (isCastling(puzzleSequence)) {
            puzzleTypeList.add(PuzzleType.CASTLING);
        }

        if (isPromotion(puzzleSequence)) {
            puzzleTypeList.add(PuzzleType.PROMOTION);
        }

        if (isUnderPromotion(puzzleSequence)) {
            puzzleTypeList.add(PuzzleType.UNDER_PROMOTION);
        }

        if (isCapturingDefender(puzzleSequence)) {
            puzzleTypeList.add(PuzzleType.CAPTURING_DEFENDER);
        }

        if (isPieceEndgame(puzzleSequence, PieceType.PAWN)) {
            puzzleTypeList.add(PuzzleType.PAWN_ENDGAME);
        } else if (isPieceEndgame(puzzleSequence, PieceType.QUEEN)) {
            puzzleTypeList.add(PuzzleType.QUEEN_ENDGAME);
        } else if (isPieceEndgame(puzzleSequence, PieceType.ROOK)) {
            puzzleTypeList.add(PuzzleType.ROOK_ENDGAME);
        } else if (isPieceEndgame(puzzleSequence, PieceType.BISHOP)) {
            puzzleTypeList.add(PuzzleType.BISHOP_ENDGAME);
        } else if (isPieceEndgame(puzzleSequence, PieceType.KNIGHT)) {
            puzzleTypeList.add(PuzzleType.KNIGHT_ENDGAME);
        } else if (isQueenRookEndgame(puzzleSequence)) {
            puzzleTypeList.add(PuzzleType.QUEEN_ROOK_ENDGAME);
        }

        if (!puzzleTypeList.contains(PuzzleType.BACK_RANK_MATE) && !puzzleTypeList.contains(PuzzleType.FORK)) {
            if (isKingsideAttack(puzzleSequence)) {
                puzzleTypeList.add(PuzzleType.KINGSIDE_ATTACK);
            } else if (isQueensideAttack(puzzleSequence)) {
                puzzleTypeList.add(PuzzleType.QUEENSIDE_ATTACK);
            }
        }
    }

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
                            Board boardAfterNextMove;
                            if (i + 3 < boards.size()) {
                                boardAfterNextMove = boards.get(i + 3);
                            } else {
                                boardAfterNextMove = boards.get(i + 2).clone();
                                boardAfterNextMove.doMove(nextMove);
                            }

                            List<Square> attackers = getAttackers(boardAfterNextMove, attractedSquare, pov);

                            if (nextMove.getTo().equals(attractedSquare) || attackers.contains(nextMove.getTo())) {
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

    public static boolean isDeflectionPuzzle(PuzzleSequence puzzleSequence) {
        List<Board> boards = puzzleSequence.boardStates();
        List<Move> moves = puzzleSequence.moveSequence();

        for (int i = 2; i < moves.size(); i += 2){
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

            Board parentBoardAfterMove = i + 1 < boards.size() ? boards.get(i + 1) : parentBoard.clone();
            if (i + 1 >= boards.size()) {
                parentBoardAfterMove.doMove(playerMove);
            }
            List<Square> parentAttacks = squareAttacks(parentBoardAfterMove, prevOpMove.getTo());
            boolean condition6 = !parentAttacks.contains(square);

            if (condition1 && condition2 && condition3 && condition4 && condition5 && condition6) {
                return true;
            }
        }
        return false;
    }

    public static boolean isOverloadingPuzzle(PuzzleSequence puzzleSequence){
        return false;
    }

    public static boolean isAdvancedPawnPuzzle(PuzzleSequence puzzleSequence) {
        List<Board> boards = puzzleSequence.boardStates();
        List<Move> moves = puzzleSequence.moveSequence();
        Side sideToMove = boards.isEmpty() ? Side.WHITE : boards.get(0).getSideToMove();

        for (int i = 0 ; i < moves.size(); i += 2) {
            Move playerMove = moves.get(i);
            Board boardAfter = i + 1 < boards.size() ? boards.get(i + 1) : boards.get(i).clone();
            if (i + 1 >= boards.size()) {
                boardAfter.doMove(playerMove);
            }
            if (boardAfter.getSideToMove() == sideToMove) {
                continue;
            } else {
                if (isAdvancedPawnMove(playerMove, boardAfter)) {
                    return true;
                }
            }
        }
        return false;
    }

    public static boolean isDoubleCheckPuzzle(PuzzleSequence puzzleSequence) {
        List<Board> boards = puzzleSequence.boardStates();
        List<Move> moves = puzzleSequence.moveSequence();
        Side sideToMove = boards.isEmpty() ? Side.WHITE : boards.get(0).getSideToMove();

        for (int i = 0 ; i < moves.size(); i += 2) {
            Move playerMove = moves.get(i);
            Board boardAfter = i + 1 < boards.size() ? boards.get(i + 1) : boards.get(i).clone();
            if (i + 1 >= boards.size()) {
                boardAfter.doMove(playerMove);
            }
            if (boardAfter.getSideToMove() == sideToMove) {
                continue;
            } else {
                Square kingSquare = boardAfter.getKingSquare(sideToMove);
                List<Square> attackers = getAttackers(boardAfter, kingSquare, sideToMove.flip());
                if (attackers.size() >= 2) {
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
        return !isAdvancedPawnMove(lastMove, boardAfterLastMove);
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

        for (int i = 3; i < boards.size(); i += 2) {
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

    public static boolean isForkPuzzle(PuzzleSequence puzzleSequence) {
        List<Board> boards = puzzleSequence.boardStates();
        List<Move> moves = puzzleSequence.moveSequence();
        if (boards.isEmpty()) return false;
        Side pov = boards.get(0).getSideToMove();

        int limit = moves.size() % 2 == 0 ? moves.size() - 2 : moves.size() - 1;
        for (int i = 0; i < limit; i += 2) {
            Board board = boards.get(i + 1);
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

                int movedValue = getPieceValue(movedPiece);
                int targetValue = getPieceValue(piece);

                if (targetValue > movedValue || (isHanging(board, sq) && getAttackers(board, move.getTo(), pov.flip()).isEmpty())) {
                    nb++;
                }
            }
            if (nb > 1) return true;
        }
        return false;
    }

    public static boolean isHangingPiecePuzzle(PuzzleSequence puzzleSequence) {
        List<Board> boards = puzzleSequence.boardStates();
        List<Move> moves = puzzleSequence.moveSequence();
        if (boards.size() < 4 || moves.isEmpty()) return false;

        Side pov = boards.get(0).getSideToMove();
        Move opMove = moves.get(0);
        Square to = opMove.getTo();
        Board initialBoard = boards.get(0);
        Piece captured = initialBoard.getPiece(to);

        if (initialBoard.isKingAttacked() && (captured == Piece.NONE || captured.getPieceType() == PieceType.PAWN)) {
            return false;
        }

        if (captured != Piece.NONE && captured.getPieceType() != PieceType.PAWN) {
            if (isHanging(initialBoard, to)) {
                Piece opCapture = initialBoard.getPiece(opMove.getTo());
                if (opCapture != Piece.NONE && getPieceValue(opCapture) >= getPieceValue(captured) && opMove.getTo().equals(to)) {
                    return false;
                }
                if (moves.size() < 4) {
                    return true;
                }
                int diff1 = countMaterial(boards.get(3), pov) - countMaterial(boards.get(3), pov.flip());
                int diff1Alt = countMaterial(boards.get(1), pov) - countMaterial(boards.get(1), pov.flip());
                if (diff1 >= diff1Alt) {
                    return true;
                }
            }
        }
        return false;
    }

    public static boolean isTrappedPiecePuzzle(PuzzleSequence puzzleSequence) {
        List<Board> boards = puzzleSequence.boardStates();
        List<Move> moves = puzzleSequence.moveSequence();
        for (int i = 3; i < moves.size(); i += 2) {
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

    public static boolean isDiscoveredAttackPuzzle(PuzzleSequence puzzleSequence) {
        if (isDiscoveredCheck(puzzleSequence)) return true;
        List<Board> boards = puzzleSequence.boardStates();
        List<Move> moves = puzzleSequence.moveSequence();
        for (int i = 3; i < moves.size(); i += 2) {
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

    public static boolean isDiscoveredCheck(PuzzleSequence puzzleSequence) {
        List<Board> boards = puzzleSequence.boardStates();
        List<Move> moves = puzzleSequence.moveSequence();
        for (int i = 1; i < moves.size(); i += 2) {
            Board board = boards.get(i + 1);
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

    public static boolean isExposedKingPuzzle(PuzzleSequence puzzleSequence) {
        List<Board> boards = puzzleSequence.boardStates();
        List<Move> moves = puzzleSequence.moveSequence();
        if (boards.isEmpty()) return false;

        Side pov = boards.get(0).getSideToMove();
        Board board = boards.get(0).clone();
        Side enemySide = pov.flip();
        Square king = getKingSquare(board, enemySide);
        if (king == null) return false;

        if (king.getRank().ordinal() < 4) {
            return false;
        }

        List<Square> checkSquares = new ArrayList<>();
        int kRank = king.getRank().ordinal();
        int kFile = king.getFile().ordinal();

        if (kRank > 0) {
            int downRankIdx = kRank - 1;
            checkSquares.add(Square.values()[downRankIdx * 8 + kFile]);
            if (kFile > 0) {
                checkSquares.add(Square.values()[downRankIdx * 8 + (kFile - 1)]);
            }
            if (kFile < 7) {
                checkSquares.add(Square.values()[downRankIdx * 8 + (kFile + 1)]);
            }
        }

        Piece enemyPawn = Piece.make(enemySide, PieceType.PAWN);
        for (Square sq : checkSquares) {
            if (board.getPiece(sq) == enemyPawn) {
                return false;
            }
        }

        for (int i = 3; i < moves.size() - 1; i += 2) {
            Board b = boards.get(i + 1);
            if (b.isKingAttacked()) {
                return true;
            }
        }
        return false;
    }

    public static boolean isSkewerPuzzle(PuzzleSequence puzzleSequence) {
        List<Board> boards = puzzleSequence.boardStates();
        List<Move> moves = puzzleSequence.moveSequence();
        for (int i = 3; i < moves.size(); i += 2) {
            Board prevBoard = boards.get(i);
            Move nodeMove = moves.get(i);
            Piece capture = prevBoard.getPiece(nodeMove.getTo());
            Piece movedPiece = prevBoard.getPiece(nodeMove.getFrom());
            Board currentBoard = boards.get(i + 1);

            if (capture != Piece.NONE && isStraightMovingPiece(movedPiece) && !currentBoard.isMated()) {
                Set<Square> between = getSquaresBetween(nodeMove.getFrom(), nodeMove.getTo());
                Move opMove = moves.get(i - 1);
                if (opMove.getTo().equals(nodeMove.getTo()) || !between.contains(opMove.getFrom())) {
                    continue;
                }
                Piece opMovedPiece = prevBoard.getPiece(opMove.getFrom());
                if (opMovedPiece != Piece.NONE && getPieceValue(opMovedPiece) > getPieceValue(capture) && isInBadSpot(prevBoard, nodeMove.getTo())) {
                    return true;
                }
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

    private static Set<Square> getSquaresBetween(Square a, Square b) {
        Set<Square> between = new HashSet<>();
        if (a == b) return between;
        int rankStep = Integer.compare(b.getRank().ordinal(), a.getRank().ordinal());
        int fileStep = Integer.compare(b.getFile().ordinal(), a.getFile().ordinal());

        int rankDiff = Math.abs(b.getRank().ordinal() - a.getRank().ordinal());
        int fileDiff = Math.abs(b.getFile().ordinal() - a.getFile().ordinal());
        if (rankDiff != 0 && fileDiff != 0 && rankDiff != fileDiff) {
            return between;
        }

        int curRank = a.getRank().ordinal() + rankStep;
        int curFile = a.getFile().ordinal() + fileStep;
        while (curRank != b.getRank().ordinal() || curFile != b.getFile().ordinal()) {
            between.add(Square.values()[curRank * 8 + curFile]);
            curRank += rankStep;
            curFile += fileStep;
        }
        return between;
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

    public static boolean isPinPreventsAttack(PuzzleSequence puzzleSequence) {
        List<Board> boards = puzzleSequence.boardStates();
        List<Move> moves = puzzleSequence.moveSequence();
        Side pov = boards.isEmpty() ? Side.WHITE : boards.get(0).getSideToMove();
        for (int i = 1; i < moves.size(); i += 2) {
            Board board = boards.get(i);
            for (Square square : Square.values()) {
                Piece piece = board.getPiece(square);
                if (piece == Piece.NONE || piece.getPieceSide() == pov) continue;
                if (isPinned(board, square)) {
                    for (Square attack : squareAttacks(board, square)) {
                        Piece attacked = board.getPiece(attack);
                        if (attacked != Piece.NONE && attacked.getPieceSide() == pov) {
                            if (getPieceValue(attacked) > getPieceValue(piece) || isHanging(board, attack)) {
                                return true;
                            }
                        }
                    }
                }
            }
        }
        return false;
    }

    public static boolean isPinPreventsEscape(PuzzleSequence puzzleSequence) {
        List<Board> boards = puzzleSequence.boardStates();
        List<Move> moves = puzzleSequence.moveSequence();
        Side pov = boards.isEmpty() ? Side.WHITE : boards.get(0).getSideToMove();
        for (int i = 1; i < moves.size(); i += 2) {
            Board board = boards.get(i);
            for (Square pinnedSquare : Square.values()) {
                Piece pinnedPiece = board.getPiece(pinnedSquare);
                if (pinnedPiece == Piece.NONE || pinnedPiece.getPieceSide() == pov) continue;
                if (isPinned(board, pinnedSquare)) {
                    for (Square attackerSquare : getAttackers(board, pinnedSquare, pov)) {
                        Piece attacker = board.getPiece(attackerSquare);
                        if (attacker != Piece.NONE) {
                            if (getPieceValue(pinnedPiece) > getPieceValue(attacker)) {
                                return true;
                            }
                            if (isHanging(board, pinnedSquare) && getAttackers(board, attackerSquare, pov.flip()).isEmpty()) {
                                for (Move m : board.legalMoves()) {
                                    if (m.getFrom() == pinnedSquare && !isPinned(board, m.getTo())) {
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

    public static boolean isAttackingF2F7(PuzzleSequence puzzleSequence) {
        List<Board> boards = puzzleSequence.boardStates();
        List<Move> moves = puzzleSequence.moveSequence();
        Side pov = boards.isEmpty() ? Side.WHITE : boards.get(0).getSideToMove();
        for (int i = 1; i < moves.size(); i += 2) {
            Move move = moves.get(i);
            Square square = move.getTo();
            if (boards.get(i).getPiece(square) != Piece.NONE && (square == Square.F2 || square == Square.F7)) {
                Square kingSq = (square == Square.F7) ? Square.E8 : Square.E1;
                Piece king = boards.get(i + 1).getPiece(kingSq);
                if (king != Piece.NONE && king.getPieceType() == PieceType.KING && king.getPieceSide() != pov) {
                    return true;
                }
            }
        }
        return false;
    }

    public static boolean isKingsideAttack(PuzzleSequence puzzleSequence) {
        return isSideAttack(puzzleSequence, 7, List.of(6, 7), 20);
    }

    public static boolean isQueensideAttack(PuzzleSequence puzzleSequence) {
        return isSideAttack(puzzleSequence, 0, List.of(0, 1, 2), 18);
    }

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
        for (int i = 1; i < moves.size(); i += 2) {
            if (boards.get(i + 1).isKingAttacked()) {
                hasCheck = true;
                break;
            }
        }
        if (!hasCheck) return false;

        int score = 0;
        Square corner = Square.values()[backRank * 8 + cornerFile];
        for (int i = 1; i < moves.size(); i += 2) {
            Move move = moves.get(i);
            int cornerDist = Math.max(Math.abs(corner.getFile().ordinal() - move.getTo().getFile().ordinal()),
                    Math.abs(corner.getRank().ordinal() - move.getTo().getRank().ordinal()));
            if (boards.get(i + 1).isKingAttacked()) {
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

    public static boolean isEnPassant(PuzzleSequence puzzleSequence) {
        List<Board> boards = puzzleSequence.boardStates();
        List<Move> moves = puzzleSequence.moveSequence();
        for (int i = 1; i < moves.size(); i += 2) {
            Move move = moves.get(i);
            Board prevBoard = boards.get(i);
            Piece moved = prevBoard.getPiece(move.getFrom());
            if (moved != Piece.NONE && moved.getPieceType() == PieceType.PAWN &&
                    move.getFrom().getFile() != move.getTo().getFile() &&
                    prevBoard.getPiece(move.getTo()) == Piece.NONE) {
                return true;
            }
        }
        return false;
    }

    public static boolean isCastling(PuzzleSequence puzzleSequence) {
        List<Board> movesList = puzzleSequence.boardStates();
        for (int i = 1; i < puzzleSequence.moveSequence().size(); i += 2) {
            if (isCastlingMove(puzzleSequence.moveSequence().get(i), movesList.get(i))) {
                return true;
            }
        }
        return false;
    }

    public static boolean isPromotion(PuzzleSequence puzzleSequence) {
        for (int i = 1; i < puzzleSequence.moveSequence().size(); i += 2) {
            Move m = puzzleSequence.moveSequence().get(i);
            if (m.getPromotion() != Piece.NONE && m.getPromotion() != null) {
                return true;
            }
        }
        return false;
    }

    public static boolean isUnderPromotion(PuzzleSequence puzzleSequence) {
        for (int i = 1; i < puzzleSequence.moveSequence().size(); i += 2) {
            Move m = puzzleSequence.moveSequence().get(i);
            Board b = puzzleSequence.boardStates().get(i + 1);
            if (b.isMated()) {
                if (m.getPromotion() == Piece.WHITE_KNIGHT || m.getPromotion() == Piece.BLACK_KNIGHT) {
                    return true;
                }
                return false;
            } else if (m.getPromotion() != Piece.NONE && m.getPromotion() != null) {
                PieceType promoType = m.getPromotion().getPieceType();
                if (promoType != PieceType.QUEEN) {
                    return true;
                }
            }
        }
        return false;
    }

    public static boolean isCapturingDefender(PuzzleSequence puzzleSequence) {
        List<Board> boards = puzzleSequence.boardStates();
        List<Move> moves = puzzleSequence.moveSequence();
        Side pov = boards.isEmpty() ? Side.WHITE : boards.get(0).getSideToMove();
        for (int i = 3; i < moves.size(); i += 2) {
            Board board = boards.get(i + 1);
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
                    Board initBoard = boards.get(i - 3);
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

    public static boolean isPieceEndgame(PuzzleSequence puzzleSequence, PieceType pieceType) {
        List<Board> boards = puzzleSequence.boardStates();
        for (int idx : List.of(0, 1)) {
            if (idx >= boards.size()) continue;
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

    public static boolean isQueenRookEndgame(PuzzleSequence puzzleSequence) {
        List<Board> boards = puzzleSequence.boardStates();
        for (int idx : List.of(0, 1)) {
            if (idx >= boards.size()) continue;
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