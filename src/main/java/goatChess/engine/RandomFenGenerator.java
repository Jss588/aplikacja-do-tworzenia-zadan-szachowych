package goatChess.engine;

import com.github.bhlangonijr.chesslib.Board;
import com.github.bhlangonijr.chesslib.Piece;
import com.github.bhlangonijr.chesslib.move.Move;
import goatChess.Gra;
import goatChess.benchmark.MetricsContext;
import goatChess.benchmark.PipelineStage;
import goatChess.benchmark.PuzzleMetrics;
import goatChess.benchmark.RejectReason;
import goatChess.benchmark.StageTimer;
import goatChess.data.*;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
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
        return generateRandomValidFen(stockfish, null);
    }

    /**
     * Generuje zadanie, którego pozycja startowa jest budowana z zadanego zestawu figur.
     * Pozycja przechodzi tę samą walidację i weryfikację co w trybie losowym.
     *
     * @param stockfish klient Stockfish używany do oceny ruchów
     * @param pieceConfig liczba figur każdego rodzaju (bez królów); {@code null} oznacza pozycje w pełni losowe
     * @return wygenerowane zadanie wraz z rozwiązaniem, typem i szacowanym Elo
     */
    public static Puzzle generateRandomValidFen(StockfishClient stockfish, Map<Piece, Integer> pieceConfig) {
        PuzzleMetrics metrics = MetricsContext.current();
        long totalStart = StageTimer.start();
        try {
            Board board = new Board();
            while(true){
                metrics.checkDeadline();
                long gaStart = StageTimer.start();
                GeneticAlghoritm alghoritm = new GeneticAlghoritm(stockfish, pieceConfig);
                String fen = alghoritm.StartAlgorithm();
                StageTimer.stop(PipelineStage.GA, gaStart);
                metrics.incrementGaRuns();
                long validationStart = StageTimer.start();
                try {
                    board.loadFromFen(fen);

                    if (!fen.contains("K") || !fen.contains("k")) { reject(RejectReason.NO_KING, validationStart); continue; }

                    boolean sideToMoveChecked = board.isKingAttacked();

                    board.setSideToMove(board.getSideToMove().flip());
                    boolean opponentChecked = board.isKingAttacked();
                    board.setSideToMove(board.getSideToMove().flip());

                    if (sideToMoveChecked && opponentChecked) { reject(RejectReason.OPPONENT_IN_CHECK, validationStart); continue; }
                    if (opponentChecked) { reject(RejectReason.OPPONENT_IN_CHECK, validationStart); continue; }

                    List<Move> legalMoves = board.legalMoves();
                    if (legalMoves.size() < MINIMUM_PUZZLE_MOVES) { reject(RejectReason.TOO_FEW_MOVES, validationStart); continue; }
                    boolean hasLegalMoves = !board.legalMoves().isEmpty();

                    if (sideToMoveChecked && !hasLegalMoves) { reject(RejectReason.NO_LEGAL_MOVES, validationStart); continue; }
                    if (!sideToMoveChecked && !hasLegalMoves) { reject(RejectReason.NO_LEGAL_MOVES, validationStart); continue; }
                    StageTimer.stop(PipelineStage.VALIDATION, validationStart);
                    validationStart = 0;

                    long isAPuzzleStart = StageTimer.start();
                    MoveSequenceAndEstimation moveSequenceAndEstimation = isAPuzzle(stockfish, board);
                    StageTimer.stop(PipelineStage.IS_A_PUZZLE, isAPuzzleStart);
                    List<Move> correctMoveSequence = moveSequenceAndEstimation != null ? moveSequenceAndEstimation.sequence() : null;
                    int positionEstimation = moveSequenceAndEstimation != null ? moveSequenceAndEstimation.positionEstimation() : 0;

                    if (correctMoveSequence == null) { metrics.reject(RejectReason.NOT_A_PUZZLE); continue; }
                    int estimatedElo = estimatePuzzleRating(fen, correctMoveSequence);

                    List<PuzzleType> puzzleTypeList = classifyPuzzleTypes(board, correctMoveSequence, positionEstimation);
                    Puzzle puzzle = new Puzzle(fen, correctMoveSequence, puzzleTypeList, estimatedElo);
                    System.out.println(puzzle);
                    metrics.recordPuzzle(puzzle);
                    return puzzle;

                } catch (Exception ignored) {
                    if (validationStart != 0) {
                        StageTimer.stop(PipelineStage.VALIDATION, validationStart);
                    }
                    metrics.reject(RejectReason.EXCEPTION);
                }
            }
        } finally {
            StageTimer.stop(PipelineStage.TOTAL, totalStart);
        }
    }

    /**
     * Zamyka pomiar walidacji i zlicza odrzucenie kandydata (benchmark).
     */
    private static void reject(RejectReason reason, long validationStart) {
        StageTimer.stop(PipelineStage.VALIDATION, validationStart);
        MetricsContext.current().reject(reason);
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
        List<Move> correctMoveSequence = new ArrayList<>();
        int positionAdvantage = 0;
        while (true) {
            MetricsContext.current().incrementIsAPuzzleEngineCalls();
            MoveInfoAndResponse[] moves = stockfish.getTwoBestMovesWithResponses(tempBoard.getFen(), DEPTH);
            boolean hasTwoMoves = moves != null && moves[0] != null && moves[1] != null;
            if (hasTwoMoves) positionAdvantage = moves[0].score();

            if (!hasTwoMoves || !hasUniqueBestMove(moves[0].score(), moves[1].score())) {
                if (correctMoveSequence.isEmpty()) return null;
                // ostatnia odpowiedź przeciwnika nie ma już jednoznacznej kontynuacji, więc nie należy do rozwiązania
                correctMoveSequence.remove(correctMoveSequence.size() - 1);
                return new MoveSequenceAndEstimation(correctMoveSequence, positionAdvantage);
            }

            correctMoveSequence.add(moves[0].move());
            tempBoard.doMove(moves[0].move());

            Move opponentMove = moves[0].responseMove();
            if (opponentMove == null) return new MoveSequenceAndEstimation(correctMoveSequence, positionAdvantage);
            correctMoveSequence.add(opponentMove);
            tempBoard.doMove(opponentMove);
        }
    }

    /**
     * Sprawdza, czy najlepszy ruch jest wyraźnie lepszy od drugiego (jedyny ruch matujący,
     * jedyna obrona przed matem albo różnica co najmniej {@link #MOVES_CP_DIFFERENCE} cp).
     */
    private static boolean hasUniqueBestMove(int score1, int score2) {
        boolean onlyMoveAvoidsMate = score2 < -10000 && score1 > -100;
        boolean onlyMoveMates = score1 > 10000 && score2 < 100;
        return onlyMoveAvoidsMate || onlyMoveMates || Math.abs(score1 - score2) >= MOVES_CP_DIFFERENCE;
    }

    /**
     * Szacuje poziom Elo zadania na podstawie pierwszego poprawnego ruchu i klientów Maia.
     *
     * @param fen pozycja początkowa zadania
     * @param correctMoveSequence poprawna sekwencja ruchów
     * @return szacowany poziom Elo
     */
    private static int estimatePuzzleRating(String fen, List<Move> correctMoveSequence) {
        if (Gra.maiaClients == null || Gra.maiaClients.length == 0) {
            return MIN_MAIA_ELO;
        }

        PuzzleMetrics metrics = MetricsContext.current();
        long lockWaitStart = StageTimer.start();
        //noinspection SynchronizeOnNonFinalField
        synchronized (Gra.maiaClients) {
            StageTimer.stop(PipelineStage.MAIA_LOCK_WAIT, lockWaitStart);
            long ratingStart = StageTimer.start();
            int queries = 0;
            try {
                for (int i = 0; i < Gra.maiaClients.length; i++) {
                    if (Gra.maiaClients[i] != null) {
                        queries = i + 1;
                        MoveInfo maiaMove = Gra.maiaClients[i].getTopMove(fen);

                        if (maiaMove != null && maiaMove.move().equals(correctMoveSequence.get(0))) {
                            return MIN_MAIA_ELO + (i * ELO_STEP);
                        }
                    }
                }
            } catch (Exception e) {
                System.err.println("Error while communicating with Maia3 engine: " + e.getMessage());
                metrics.setStatus("maia_error");
            } finally {
                StageTimer.stop(PipelineStage.MAIA_RATING, ratingStart);
                metrics.setMaiaQueries(queries);
            }
        }
        return COMPUTER_PUZZLE_ELO; // Default rating if no Maia3 engine found the correct move
    }
}