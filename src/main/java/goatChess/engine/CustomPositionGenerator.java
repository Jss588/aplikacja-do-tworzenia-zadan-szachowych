package goatChess.engine;

import com.github.bhlangonijr.chesslib.*;
import java.util.*;

public class CustomPositionGenerator {

    public enum EndgamePreset {
        NONE("Brak"),
        PAWN("Pionkówka"),
        KNIGHT("Skoczkówka"),
        BISHOP("Gońcówka"),
        ROOK("Wieżówka"),
        QUEEN("Hetmanówka");

        private final String label;

        EndgamePreset(String label) {
            this.label = label;
        }

        public String getLabel() {
            return label;
        }
    }


    public static Map<Piece, Integer> generatePresetConfig(EndgamePreset preset) {
        Random rand = new Random();
        Map<Piece, Integer> config = new HashMap<>();

        config.put(Piece.WHITE_PAWN, rand.nextInt(8) + 1);
        config.put(Piece.BLACK_PAWN, rand.nextInt(8) + 1);

        switch (preset) {
            case KNIGHT -> {
                config.put(Piece.WHITE_KNIGHT, rand.nextInt(2) + 1);
                config.put(Piece.BLACK_KNIGHT, rand.nextInt(2) + 1);
            }
            case BISHOP -> {
                config.put(Piece.WHITE_BISHOP, rand.nextInt(2) + 1);
                config.put(Piece.BLACK_BISHOP, rand.nextInt(2) + 1);
            }
            case ROOK -> {
                config.put(Piece.WHITE_ROOK, rand.nextInt(2) + 1);
                config.put(Piece.BLACK_ROOK, rand.nextInt(2) + 1);
            }
            case QUEEN -> {
                config.put(Piece.WHITE_QUEEN, 1);
                config.put(Piece.BLACK_QUEEN, 1);
            }
            case PAWN, NONE -> {
            }
        }
        return config;
    }
    public static String generateCustomFen(Map<Piece, Integer> config) {
        Random rand = new Random();

        while (true) {
            Board board = new Board();
            board.clear();

            List<Square> allSquares = new ArrayList<>(Arrays.asList(Square.values()));
            allSquares.remove(Square.NONE);
            Collections.shuffle(allSquares, rand);

            Square wkSquare = allSquares.remove(0);
            Square bkSquare = null;

            for (int i = 0; i < allSquares.size(); i++) {
                Square sq = allSquares.get(i);
                if (Math.max(Math.abs(wkSquare.getFile().ordinal() - sq.getFile().ordinal()),
                        Math.abs(wkSquare.getRank().ordinal() - sq.getRank().ordinal())) > 1) {
                    bkSquare = allSquares.remove(i);
                    break;
                }
            }
            if (bkSquare == null) continue;

            board.setPiece(Piece.WHITE_KING, wkSquare);
            board.setPiece(Piece.BLACK_KING, bkSquare);

            boolean pawnsValid = true;
            for (Side side : Side.values()) {
                Piece pawn = (side == Side.WHITE) ? Piece.WHITE_PAWN : Piece.BLACK_PAWN;
                int count = config.getOrDefault(pawn, 0);
                for (int i = 0; i < count; i++) {
                    Square sq = popValidPawnSquare(allSquares);
                    if (sq == null) {
                        pawnsValid = false;
                        break;
                    }
                    board.setPiece(pawn, sq);
                }
            }
            if (!pawnsValid) continue;

            boolean othersValid = true;
            for (Map.Entry<Piece, Integer> entry : config.entrySet()) {
                Piece piece = entry.getKey();
                if (piece.getPieceType() == PieceType.PAWN || piece.getPieceType() == PieceType.KING) continue;

                int count = entry.getValue();
                for (int i = 0; i < count; i++) {
                    if (allSquares.isEmpty()) {
                        othersValid = false;
                        break;
                    }
                    board.setPiece(piece, allSquares.remove(0));
                }
            }
            if (!othersValid) continue;

            Side sideToMove = rand.nextBoolean() ? Side.WHITE : Side.BLACK;
            board.setSideToMove(sideToMove);

            Side opponent = (sideToMove == Side.WHITE) ? Side.BLACK : Side.WHITE;
            board.setSideToMove(opponent);
            boolean isOpponentInCheck = board.isKingAttacked();
            board.setSideToMove(sideToMove);

            if (isOpponentInCheck) continue;

            board.loadFromFen(stripCastlingRights(board.getFen()));

            if (board.legalMoves().isEmpty()) continue;


            return board.getFen();

        }
    }
    public static String stripCastlingRights(String fen) {
        String[] parts = fen.trim().split("\\s+");
        if (parts.length != 6) {
            throw new IllegalArgumentException("Nieprawidłowy format FEN.");
        }

        parts[2] = "-";
        return String.join(" ", parts);
    }

    private static Square popValidPawnSquare(List<Square> squares) {
        for (int i = 0; i < squares.size(); i++) {
            Square sq = squares.get(i);
            if (sq.getRank() != Rank.RANK_1 && sq.getRank() != Rank.RANK_8) {
                return squares.remove(i);
            }
        }
        return null;
    }
}