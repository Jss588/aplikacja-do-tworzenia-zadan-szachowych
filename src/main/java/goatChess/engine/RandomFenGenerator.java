package goatChess.engine;

import com.github.bhlangonijr.chesslib.Board;
import com.github.bhlangonijr.chesslib.move.Move;
import goatChess.Gra;
import goatChess.data.*;

import java.util.List;
import java.util.Random;

import static goatChess.classification.PuzzleClassifier.classifyPuzzleTypes;
import static goatChess.engine.MaiaClient.*;

/**
 * Udostępnia narzędzia do losowania pozycji FEN i tworzenia na ich podstawie zadań.
 */
@SuppressWarnings("unused")
public class RandomFenGenerator {
    //genetical algorithm parameters
    private static final int POPULATION = 20;
    private static final double MUTATION_PROBABILITY = 0.9;
    private static final double CROSS_OVER_PROBABILITY = 0.85;

    //FEN generation parameters
    private static final String[] pieces = {"P", "N", "B", "R", "Q", "K", "p", "n", "b", "r", "q", "k"};
    private static Boolean blackKingPlaced = false;
    private static Boolean whiteKingPlaced = false;
    private static final int MAX_PIECES = 32;
    private static final float PIECE_PLACEMENT_PROBABILITY = 0.2f;

    //Puzzle moves parameters
    private static final int MOVES_CP_DIFFERENCE = 100;
    private static final double MOVES_CP_PROPORTIONS = 1.5;
    private static final int MIN_SECOND_MOVE_CP_VALUE = 200;
    private static final int DEPTH = 18;
    private static final int MINIMUM_PUZZLE_MOVES = 2;
    private static final String[] PIECES_EXCEPT_KINGS = {"Q", "R", "B", "N", "P", "q", "r", "b", "n", "p"};

    /**
     * Resetuje znaczniki używane podczas rozmieszczania królów w losowanej pozycji.
     */
    public static void resetKingPlacement() {
        blackKingPlaced = false;
        whiteKingPlaced = false;
    }

    /**
     * Rozgrywa losową liczbę legalnych ruchów od pozycji początkowej.
     *
     * @return pozycja końcowa losowej partii w formacie FEN
     */
    public static String generateFenListFromGame(){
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

    /**
     * Tworzy losową pozycję FEN z losowo rozmieszczonymi figurami.
     *
     * @return wygenerowana pozycja FEN
     */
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



    /**
     * Losuje i filtruje pozycje, aż znajdzie legalną pozycję zawierającą zadanie szachowe.
     *
     * @param stockfish klient Stockfish używany do oceny ruchów
     * @return wygenerowane zadanie wraz z rozwiązaniem, typem i szacowanym Elo
     */
    public static Puzzle generateRandomValidFen(StockfishClient stockfish) {
        Board board = new Board();
        while(true){
            GeneticAlghoritm alghoritm = new GeneticAlghoritm(stockfish);
            String fen = alghoritm.StartAlgorithm();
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

                MoveSequenceAndEstimation moveSequenceAndEstimation = isAPuzzle(stockfish, board);
                List<Move> correctMoveSequence = moveSequenceAndEstimation != null ? moveSequenceAndEstimation.sequence() : null;
                int positionEstimation = moveSequenceAndEstimation != null ? moveSequenceAndEstimation.positionEstimation() : 0;

                if (correctMoveSequence == null) continue;
                int estimatedElo = estimatePuzzleRating(fen, correctMoveSequence);

                List<PuzzleType> puzzleTypeList = classifyPuzzleTypes(board, correctMoveSequence, positionEstimation);
                System.out.println(new Puzzle(fen, correctMoveSequence, puzzleTypeList, estimatedElo));
                return new Puzzle(fen, correctMoveSequence, puzzleTypeList, estimatedElo);

            } catch (Exception ignored) {
            }
        }
    }

    /**
     * Analizuje pozycję i buduje sekwencję najlepszych ruchów tworzących zadanie.
     *
     * @param stockfish klient silnika używany do analizy
     * @param board plansza z analizowaną pozycją
     * @return sekwencja ruchów i ocena pozycji albo {@code null}, gdy pozycja nie jest zadaniem
     */
    private static MoveSequenceAndEstimation isAPuzzle(StockfishClient stockfish, Board board) {
        Board tempBoard = board.clone();
        List<Move> correctMoveSequence = new java.util.ArrayList<>();
        boolean endOfPuzzle = false;
        int positionAdvantage = 0;
        //noinspection ConstantValue
        while (!endOfPuzzle) {
            MoveInfoAndResponse[] moves = stockfish.getTwoBestMovesWithResponses(tempBoard.getFen(), DEPTH);
            if (moves == null || moves[0] == null || moves[1] == null) {
                endOfPuzzle = true;
            } else {
                positionAdvantage = moves[0].score();
                if (moves[0].score() == Integer.MAX_VALUE && moves[1].score() == Integer.MAX_VALUE) {
                    endOfPuzzle = true;
                }

                int score1 = moves[0].score();
                int score2 = moves[1].score();
                //TODO zobaczyc o co chodzi czy jest w ogole potrzebne?
                if (!((score2 < -10000 && score1 > -100) || (score1 > 10000 && score2 < 100))) {
                    if (Math.abs(score1 - score2) < MOVES_CP_DIFFERENCE) {
                        endOfPuzzle = true;
                    }
                }
            }
            if (endOfPuzzle) {
                if (!correctMoveSequence.isEmpty()) {
                    return new MoveSequenceAndEstimation(correctMoveSequence.subList(0, correctMoveSequence.size() - 1), positionAdvantage);
                }
                return null;
            }

            correctMoveSequence.add(moves[0].move());
            tempBoard.doMove(moves[0].move());

            Move opponentMove = moves[0].responseMove();
            if (opponentMove == null) {
                return new MoveSequenceAndEstimation(correctMoveSequence.subList(0, correctMoveSequence.size()), positionAdvantage);
            }

            correctMoveSequence.add(opponentMove);
            tempBoard.doMove(opponentMove);
        }

        return new MoveSequenceAndEstimation(correctMoveSequence.subList(0, correctMoveSequence.size() - 1), positionAdvantage);
    }

    /**
     * Szacuje poziom Elo zadania na podstawie pierwszego poprawnego ruchu i klientów Maia.
     *
     * @param fen pozycja początkowa zadania
     * @param correctMoveSequence poprawna sekwencja ruchów
     * @return szacowany poziom Elo
     */
    private static int estimatePuzzleRating(String fen, List<Move> correctMoveSequence) { //TODO: Add more sophisticated rating estimation based on Maia3 engine analysis of the entire move sequence, not just the first move
        if (Gra.maiaClients == null || Gra.maiaClients.length == 0) {
            return MIN_MAIA_ELO;
        }

        //noinspection SynchronizeOnNonFinalField
        synchronized (Gra.maiaClients) {
            try {
                for (int i = 0; i < Gra.maiaClients.length; i++) {
                    if (Gra.maiaClients[i] != null) {
                        MoveInfo maiaMove = Gra.maiaClients[i].getTopMove(fen);

                        if (maiaMove != null && maiaMove.move().equals(correctMoveSequence.get(0))) {
                            return MIN_MAIA_ELO + (i * ELO_STEP);
                        }
                    }
                }
            } catch (Exception e) {
                System.err.println("Error while communicating with Maia3 engine: " + e.getMessage());
            }
        }

        return COMPUTER_PUZZLE_ELO; // Default rating if no Maia3 engine found the correct move
    }
}