package goatChess.engine;

import com.github.bhlangonijr.chesslib.Board;
import goatChess.Gra;
import goatChess.data.MoveInfo;

import java.io.FileNotFoundException;
import java.io.FileReader;
import java.io.IOException;
import java.io.Reader;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.List;
import java.util.Objects;
import java.util.Random;

import static goatChess.Gra.stockfish;

public class RandomFenGenerator {
    private static final String[] pieces = {"P", "N", "B", "R", "Q", "K", "p", "n", "b", "r", "q", "k"};
    private static final int DEPTH = 18;
    public static final int MINIMUM_PUZZLE_MOVES = 4;
    private static Boolean blackKingPlaced = false;
    private static Boolean whiteKingPlaced = false;
    private static final int MAX_ATTEMPTS = 1000;
    private static final int MAX_PIECES = 32;
    private static final float PIECE_PLACEMENT_PROBABILITY = 0.4f;

    public static void resetKingPlacement() {
        blackKingPlaced = false;
        whiteKingPlaced = false;
    }

    public static String generateRandomFen() {
        Random rand = new Random();
        StringBuilder fen = new StringBuilder();

        int numPieces = 0;
        for (int rank = 0; rank < 8; rank++) {
            int empty = 0;
            for (int file = 0; file < 8; file++) {
                if (rand.nextFloat() < PIECE_PLACEMENT_PROBABILITY && numPieces < MAX_PIECES) {
                    if (empty > 0) {
                        fen.append(empty);
                        empty = 0;
                    }
                    String piece = pieces[rand.nextInt(pieces.length)];
                    while ((piece.equals("K") && whiteKingPlaced) ||
                            (piece.equals("k") && blackKingPlaced) ||
                            ((piece.equals("P") || piece.equals("p")) && (rank == 0 || rank == 7))) {
                        piece = pieces[rand.nextInt(pieces.length)];
                    }
                    if (piece.equals("K")) whiteKingPlaced = true;
                    if (piece.equals("k")) blackKingPlaced = true;
                    numPieces++;
                    fen.append(piece);
                } else {
                    empty++;
                }
            }
            if (empty > 0) fen.append(empty);
            if (rank < 7) fen.append("/");
        }

        fen.append(rand.nextBoolean() ? " w " : " b ");
        fen.append("- - 0 1");

        resetKingPlacement();

        return fen.toString();
    }

    public static String generateRandomValidFen(StockfishClient stockfish) {
        int attempts = 0;
        while (attempts < MAX_ATTEMPTS) {
            String fen = generateRandomFen();
            Board board = new Board();
            attempts++;
            try {
                board.loadFromFen(fen);

                if (!fen.contains("K") || !fen.contains("k")) continue;

                boolean sideToMoveChecked = board.isKingAttacked();

                board.setSideToMove(board.getSideToMove().flip());
                boolean opponentChecked = board.isKingAttacked();
                board.setSideToMove(board.getSideToMove().flip());

                if (sideToMoveChecked && opponentChecked) continue;
                if (opponentChecked) continue;

                boolean hasLegalMoves = !board.legalMoves().isEmpty();

                if (sideToMoveChecked && !hasLegalMoves) continue;
                if (!sideToMoveChecked && !hasLegalMoves) continue;

                if (isAPuzzle(stockfish, fen)) continue;
                if (board.legalMoves().size() < MINIMUM_PUZZLE_MOVES) continue;
                //System.out.println("Generated FEN: " + fen);
                return fen;

            } catch (Exception e) {
                continue;
            }
        }
        return "Failed to generate valid FEN after " + MAX_ATTEMPTS + " attempts.";
    }

    private static boolean isAPuzzle(StockfishClient stockfish, String fen) {
        MoveInfo bestMove = null;
        MoveInfo secondBestMove = null;
        try {
             MoveInfo[] moves = stockfish.getBestMoves(fen, DEPTH,2);
            if (moves != null && moves[0] != null && moves[1] != null) {
                if (moves[0].score() == Integer.MAX_VALUE && moves[1].score() == Integer.MAX_VALUE) {
                    //System.out.println("Generated FEN leads to a checkmate. Regenerating...");
                    return true;
                }
                if ((Math.abs(moves[0].score() - moves[1].score()) < 100 || // Różnica mniejsza niż 1 pionek
                        Math.abs(((float)(moves[0].score()))/((float)moves[1].score())) < 1.5 ) || // Różnica mniejsza niż 2-krotność drugiego ruchu
                        Math.abs(moves[1].score()) > 200  // Drugi ruch jest zbyt silny, co sugeruje, że pozycja jest zbytnio nierównoważona
                ) {
                    //System.out.println("Generated FEN is not a puzzle Regenerating...");
                    return true;
                }
                bestMove = moves[0];
                secondBestMove = moves[1];
            }

        } catch (Exception exception) {
            //System.out.println("An error occurred while communicating with Stockfish. Make sure the Stockfish engine is running and accessible.");
            exception.printStackTrace();
        }
        if (bestMove == null || secondBestMove == null) {
            //System.out.println("Failed to get best moves from Stockfish. Regenerating...");
            return true;
        }

        //System.out.println("Najlepszy ruch: " + bestMove);
        //System.out.println("Drugi najlepszy ruch: " + secondBestMove);
        return false;
    }

    public static String loadFenFromFile(){
        return loadFenFromFile("generated_fens.txt");
    }

    public static String loadFenFromFile(String filename) {
        try {
            Path path = Paths.get(filename);
            List<String> lines = Files.readAllLines(path);

            if (lines.isEmpty() || Objects.equals(lines.get(0), "Failed to generate valid FEN after 1000 attempts.")) {
                return generateRandomValidFen(stockfish);
            }
            String firstFen = lines.get(0).trim();
            lines.remove(0);
            Files.write(path, lines);
            System.out.println("Wczytuje FEN: " + firstFen);

            return firstFen;

        } catch (IOException e) {
            //System.err.println("Błąd podczas operacji na pliku: " + filename);
            return generateRandomValidFen(stockfish);
        }
    }
}