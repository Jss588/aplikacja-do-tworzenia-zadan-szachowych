package goatChess.classification;

import com.github.bhlangonijr.chesslib.*;
import com.github.bhlangonijr.chesslib.move.Move;

import java.util.*;

public class ChessUtils {
    private static final Set<PieceType> RAY_PIECE_TYPES = EnumSet.of(
            PieceType.QUEEN, PieceType.ROOK, PieceType.BISHOP
    );

    public static int getPieceValue(Piece piece){
        return getPieceValue(piece.getPieceType());
    }

    public static int getPieceValue(PieceType type) {
        return switch (type) {
            case PAWN -> 1;
            case KNIGHT, BISHOP -> 3;
            case ROOK -> 5;
            case QUEEN -> 9;
            default -> 0;
        };
    }

    public static Boolean isAdvancedPawnMove(Move move, Board board) {
        if (move.getPromotion() != Piece.NONE) return true;
        if (!isPawnMove(move, board)) return false;
        Piece piece = board.getPiece(move.getFrom());
        if (piece == Piece.WHITE_PAWN && move.getTo().getRank() == Rank.RANK_7) return true;
        return piece == Piece.BLACK_PAWN && move.getTo().getRank() == Rank.RANK_2;
    }

    public static Boolean isVeryAdvancedPawnMove(Move move, Board board) {
        if (!isAdvancedPawnMove(move, board)) return false;
        Piece piece = board.getPiece(move.getFrom());
        if (piece == Piece.WHITE_PAWN && move.getTo().getRank() == Rank.RANK_7) return true;
        return piece == Piece.BLACK_PAWN && move.getTo().getRank() == Rank.RANK_2;
    }

    public static Boolean isPawnMove(Move move, Board board) {
        Piece piece = board.getPiece(move.getFrom());
        return piece == Piece.WHITE_PAWN || piece == Piece.BLACK_PAWN;
    }

    public static Boolean isKingMove(Move move, Board board) {
        Piece piece = board.getPiece(move.getFrom());
        return piece == Piece.WHITE_KING || piece == Piece.BLACK_KING;
    }

    public static Boolean isCastlingMove(Move move, Board board) {
        Piece piece = board.getPiece(move.getFrom());
        int fileDifference = Math.abs(move.getFrom().getFile().ordinal() - move.getTo().getFile().ordinal());
        return (piece == Piece.WHITE_KING || piece == Piece.BLACK_KING) && fileDifference > 1;
    }

    public static Boolean isCaptureMove(Move move, Board board) {
        return board.getPiece(move.getTo()) != Piece.NONE;
    }

    public static Integer materialDifference(Board board) {
        int whiteMaterial = countMaterial(board, Side.WHITE);
        int blackMaterial = countMaterial(board, Side.BLACK);

        return whiteMaterial - blackMaterial;
    }

    public static int countMaterial(Board board, Side side) {
        int total = 0;
        for (Square square : Square.values()) {
            Piece piece = board.getPiece(square);
            if (piece != Piece.NONE && piece.getPieceSide() == side) {
                total += getPieceValue(piece);
            }
        }
        return total;
    }

    public static List<Piece> attackedOpponentPieces(Board board, Side side) {
        List<Piece> attackedOpponentPieces = new java.util.ArrayList<>();
        List<Square> attackedOpponentSquares = attackedOpponentSquares(board, side);
        for (Square square : attackedOpponentSquares) {
            Piece piece = board.getPiece(square);
            if (piece != Piece.NONE && piece.getPieceSide() != side) {
                attackedOpponentPieces.add(piece);
            }
        }
        return attackedOpponentPieces;
    }

    public static List<Square> attackedOpponentSquares(Board board, Side side) {
        List<Square> attackedOpponentSquares = new java.util.ArrayList<>();
        for (Square square : Square.values()) {
            Piece piece = board.getPiece(square);
            if (piece != Piece.NONE && piece.getPieceSide() == side) {
                List<Move> legalMoves = board.legalMoves();
                for (Move move : legalMoves) {
                    if (move.getFrom() == square && board.getPiece(move.getTo()).getPieceSide() != side && board.getPiece(move.getTo()) != Piece.NONE) {
                        attackedOpponentSquares.add(move.getTo());
                    }
                }
            }
        }
        return attackedOpponentSquares;
    }

    public static boolean isDefended(Board board, Square square) {
        Piece targetPiece = board.getPiece(square);
        if (targetPiece == Piece.NONE) return false;

        Side targetPieceSide = targetPiece.getPieceSide();
        Side opponentColor = targetPieceSide.flip();

        if (!getAttackers(board, square, targetPieceSide).isEmpty()) {
            return true;
        }

        for (Square attackerSq : getAttackers(board, square, opponentColor)) {
            Piece attackerPiece = board.getPiece(attackerSq);

            if (RAY_PIECE_TYPES.contains(attackerPiece.getPieceType())) {
                Board tempBoard = board.clone();
                tempBoard.setPiece(Piece.NONE, attackerSq);

                if (!getAttackers(tempBoard, square, targetPieceSide).isEmpty()) {
                    return true;
                }
            }
        }
        return false;
    }

    public static List<Square> getAttackers(Board board, Square square, Side targetPieceSide) { //To optimise: can use bitboards
        List<Square> attackers = new java.util.ArrayList<>();
        for (Square sq : Square.values()) {
            Piece piece = board.getPiece(sq);
            if (piece != Piece.NONE && piece.getPieceSide() == targetPieceSide) {
                List<Move> legalMoves = board.legalMoves();
                for (Move move : legalMoves) {
                    if (move.getFrom() == sq && move.getTo() == square) {
                        attackers.add(sq);
                    }
                }
            }
        }
        return attackers;
    }

    public static Boolean isHanging(Board board, Move move) {
        return isHanging(board, move.getTo());
    }

    public static  Boolean isHanging(Board board, Square square) {
        Piece piece = board.getPiece(square);
        if (piece == Piece.NONE) return false;

        Side pieceSide = piece.getPieceSide();
        Side opponentColor = pieceSide.flip();

        List<Square> attackers = getAttackers(board, square, opponentColor);
        if (attackers.isEmpty()) return false;

        return !isDefended(board, square);
    }

    public static Boolean canBeTakenByLowerValuePiece(Board board, Move move) {
        Piece targetPiece = board.getPiece(move.getTo());
        if (targetPiece == Piece.NONE) return false;

        Side targetPieceSide = targetPiece.getPieceSide();
        Side opponentColor = targetPieceSide.flip();

        List<Square> attackers = getAttackers(board, move.getTo(), opponentColor);
        for (Square attackerSq : attackers) {
            Piece attackerPiece = board.getPiece(attackerSq);
            if (getPieceValue(attackerPiece) < getPieceValue(targetPiece)) {
                return true;
            }
        }
        return false;
    }

    public static Boolean isInBadSpot(Board board, Move move) {
        Piece targetPiece = board.getPiece(move.getTo());
        if (targetPiece == Piece.NONE) return false;

        Side opponentSide = targetPiece.getPieceSide().flip();

        List<Square> attackers = getAttackers(board, move.getTo(), opponentSide);

        if (attackers.isEmpty()) {
            return false;
        }

        return isHanging(board, move) || canBeTakenByLowerValuePiece(board, move);
    }

    //isTrapped, squaresAreCollinear, attackerPieces
}