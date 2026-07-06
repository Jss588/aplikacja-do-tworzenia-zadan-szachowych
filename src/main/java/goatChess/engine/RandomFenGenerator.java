package goatChess.engine;

import com.github.bhlangonijr.chesslib.Board;
import com.github.bhlangonijr.chesslib.move.Move;
import goatChess.Gra;
import goatChess.data.MoveInfo;
import goatChess.data.Puzzle;
import goatChess.data.PuzzleType;

import java.util.List;
import java.util.Random;

public class RandomFenGenerator {
    private static final String[] pieces = {"P", "N", "B", "R", "Q", "K", "p", "n", "b", "r", "q", "k"};
    private static final int DEPTH = 18;
    public static final int MINIMUM_PUZZLE_MOVES = 4;
    private static Boolean blackKingPlaced = false;
    private static Boolean whiteKingPlaced = false;
    private static final int MAX_PIECES = 32;
    private static final float PIECE_PLACEMENT_PROBABILITY = 0.4f;

    public static void resetKingPlacement() {
        blackKingPlaced = false;
        whiteKingPlaced = false;
    }

    public static String generateFenListFromGame(){
        List<String> fenList = new java.util.ArrayList<>();
        Board board = new Board();
        Random random = new Random();
        int moveCount = random.nextInt(40) + 5;
        for (int i = 0; i < moveCount; i++) {
            List<Move> legalMoves = board.legalMoves();
            if (legalMoves.isEmpty()) {
                break;
            }
            Move randomMove = legalMoves.get(random.nextInt(legalMoves.size()));
            board.doMove(randomMove);
        }
       return board.getFen();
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

    public static Puzzle generateRandomValidFen(StockfishClient stockfish) {
        Board board = new Board();
        while (true) {
            String fen;
            if (false){
                fen = generateRandomFen();
            }
            else {
                fen = generateFenListFromGame();
            }

            try {
                board.loadFromFen(fen);

                if (!fen.contains("K") || !fen.contains("k")) continue;

                boolean sideToMoveChecked = board.isKingAttacked();

                board.setSideToMove(board.getSideToMove().flip());
                boolean opponentChecked = board.isKingAttacked();
                board.setSideToMove(board.getSideToMove().flip());

                if (sideToMoveChecked && opponentChecked) continue;
                if (opponentChecked) continue;

                List<Move> legalMoves = board.legalMoves();
                if (legalMoves.size() < MINIMUM_PUZZLE_MOVES) continue;
                boolean hasLegalMoves = !board.legalMoves().isEmpty();

                if (sideToMoveChecked && !hasLegalMoves) continue;
                if (!sideToMoveChecked && !hasLegalMoves) continue;

                Move correctMove = isAPuzzle(stockfish, fen);

                if (correctMove == null) continue;
                int estimatedElo = estimatePuzzleRating(fen, correctMove);
                return new Puzzle(fen, correctMove, PuzzleType.randomPuzzleType(),estimatedElo);

            } catch (Exception ignored) {
            }
        }
    }

    private static Move isAPuzzle(StockfishClient stockfish, String fen) {
        MoveInfo bestMove = null;
        MoveInfo secondBestMove = null;
        try {
             MoveInfo[] moves = stockfish.getBestMoves(fen, DEPTH,2);
            if (moves != null && moves[0] != null && moves[1] != null) {
                if (moves[0].score() == Integer.MAX_VALUE && moves[1].score() == Integer.MAX_VALUE) {
                    return null;
                }
                if ((Math.abs(moves[0].score() - moves[1].score()) < 100 || // Różnica mniejsza niż 1 pionek
                        Math.abs(((float)(moves[0].score()))/((float)moves[1].score())) < 1.5 ) || // Różnica mniejsza niż 2-krotność drugiego ruchu
                        Math.abs(moves[1].score()) > 200  // Drugi ruch jest zbyt silny, co sugeruje, że pozycja jest zbytnio nierównoważona
                ) {
                    return null;
                }
                bestMove = moves[0];
                secondBestMove = moves[1];
            }

        } catch (Exception e) {
            System.out.println("An error occurred while communicating with Stockfish. Make sure the Stockfish engine is running and accessible.");
        }
        if (bestMove == null || secondBestMove == null) {
            return null;
        }

        return bestMove.move();
    }

    private static int estimatePuzzleRating(String fen, Move correctMove) {
        if (Gra.maiaClients == null || Gra.maiaClients.length == 0) {
            return 600;
        }

        synchronized (Gra.maiaClients) {
            try {
                for (int i = 0; i < Gra.maiaClients.length; i++) {
                    if (Gra.maiaClients[i] != null) {
                        MoveInfo maiaMove = Gra.maiaClients[i].getTopMove(fen);

                        if (maiaMove != null && maiaMove.move().equals(correctMove)) {
                            return 600 + (i * 100);
                        }
                    }
                }
            } catch (Exception e) {
                System.err.println("Error while communicating with Maia3 engine: " + e.getMessage());
            }
        }

        return 2700; // Default rating if no Maia3 engine found the correct move
    }
}