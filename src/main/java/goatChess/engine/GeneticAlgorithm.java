package goatChess.engine;

import com.github.bhlangonijr.chesslib.Board;
import com.github.bhlangonijr.chesslib.Piece;
import com.github.bhlangonijr.chesslib.move.Move;
import goatChess.benchmark.MetricsContext;
import goatChess.benchmark.PuzzleMetrics;
import goatChess.data.IndividualFitness;
import goatChess.data.MoveInfo;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Random;

import static goatChess.engine.CustomPositionGenerator.generateCustomFen;
import static goatChess.engine.RandomFenGenerator.generateRandomFen;

/**
 * Wyszukuje pozycję FEN o pożądanych cechach za pomocą algorytmu genetycznego.
 */
public class GeneticAlgorithm {
    private final ArrayList<IndividualFitness> population = new ArrayList<>();
    private final ArrayList<String> newPopulation = new ArrayList<>();
    private static final int POPULATION_SIZE = 20;
    private static final float MUTATION_CHANCE = 0.15F;
    private static final int NEW_POPULATION = 5;
    private final StockfishClient stockfishClient;
    private static final int ACCEPTABLE_FITNESS = 10;
    private static final int FITNESS_DEPTH = 8;
    /** Wyłącza wypisywanie każdej generacji (benchmark), bo {@code println} zawyża czas AG. */
    private static volatile boolean quiet = false;
    private final Random rand = new Random();
    /**
     * Konfiguracja figur dla nowych losowych osobników albo {@code null},
     * gdy pozycje mają być losowane bez ograniczeń.
     */
    private final Map<Piece, Integer> pieceConfig;

    /**
     * Tworzy algorytm i inicjalizuje początkową populację losowych pozycji.
     *
     * @param stockfishClient klient Stockfish używany do obliczania dopasowania
     */
    public GeneticAlgorithm(StockfishClient stockfishClient) {
        this(stockfishClient, null);
    }

    /**
     * Tworzy algorytm, którego populacja początkowa (oraz osobniki dolosowywane
     * w kolejnych generacjach) zawiera zadany zestaw figur.
     *
     * @param stockfishClient klient Stockfish używany do obliczania dopasowania
     * @param pieceConfig liczba figur każdego rodzaju (bez królów, które są dodawane zawsze);
     *                    {@code null} oznacza pozycje w pełni losowe
     */
    public GeneticAlgorithm(StockfishClient stockfishClient, Map<Piece, Integer> pieceConfig) {
        this.stockfishClient = stockfishClient;
        this.pieceConfig = pieceConfig;
        for (int i = 0; i < POPULATION_SIZE; i++) {
            String randomFen = newRandomIndividual();
            population.add(new IndividualFitness(randomFen, FenToFitness(randomFen)));
        }
    }

    /**
     * Losuje nowego osobnika zgodnie z trybem algorytmu.
     *
     * @return pozycja FEN z zadanym zestawem figur albo w pełni losowa
     */
    private String newRandomIndividual() {
        return pieceConfig != null ? generateCustomFen(pieceConfig) : generateRandomFen();
    }

    /**
     * Wykonuje kolejne generacje aż do znalezienia pozycji o akceptowalnym dopasowaniu.
     *
     * @return najlepsza znaleziona pozycja FEN
     */
    public String StartAlgorithm() {
        PuzzleMetrics metrics = MetricsContext.current();
        int generation = 0;
        while (true) {
            metrics.checkDeadline();
            population.sort(Comparator.comparingDouble(IndividualFitness::fitness));
            if (!quiet) {
                System.out.println("Generacja " + generation + " | Najlepszy fitness: " + population.get(0).fitness());
            }

            if (population.get(0).fitness() < ACCEPTABLE_FITNESS) {
                if (!quiet) {
                    System.out.println(population.get(0).individual());
                }
              //  return "7N/3b3B/8/4K3/8/3R1Pnk/1n4b1/2q2R2 w - - 0 1";
                metrics.recordGaGenerations(generation);
                return population.get(0).individual();
            }

            crossOver();
            mutation();
            nextPopulation();
            generation++;
        }
    }

    /**
     * Włącza lub wyłącza wypisywanie postępu algorytmu na konsolę.
     *
     * @param quiet {@code true}, aby nie wypisywać generacji
     */
    public static void setQuiet(boolean quiet) {
        GeneticAlgorithm.quiet = quiet;
    }

    /**
     * Sprawdza, czy zapis FEN zawiera dokładnie jednego białego i jednego czarnego króla.
     *
     * @param fen pozycja FEN
     * @return {@code true}, jeśli pozycja ma dokładnie dwóch królów
     */
    boolean hasTwoKings(String fen) {
        String p = fen.split(" ")[0];
        return p.length() - p.replace("K", "").length() == 1 &&
                p.length() - p.replace("k", "").length() == 1; // 1 + 1 = 2
    }

    /**
     * Oblicza wartość dopasowania na podstawie ocen dwóch najlepszych ruchów.
     *
     * @param move0 ocena najlepszego ruchu
     * @param move1 ocena drugiego ruchu
     * @return wartość dopasowania; mniejsza oznacza lepszą pozycję
     */
    public static float fitnessFromLegalPosition(int move0, int move1){
        return Math.min(600.0F,
                Math.max(move1, 0.0F) +
                        Math.abs(Math.min(0.0F,move0) + Math.abs(1000.0F / (move0 - move1))));
    }

    /**
     * Ocenia jakość pozycji FEN pod kątem wykorzystania jej w zadaniu szachowym.
     *
     * @param fen analizowana pozycja FEN
     * @return wartość dopasowania pozycji
     */
    public float FenToFitness(String fen) {
        MetricsContext.current().incrementFitnessEvaluations();
        if (!fen.contains("K") || !fen.contains("k") || !hasTwoKings(fen)) {
            return 1100.0F;
        }
        String[] ranks = fen.trim().split(" ")[0].split("/");
        if (ranks[0].contains("P") || ranks[0].contains("p") ||
                ranks[7].contains("P") || ranks[7].contains("p")) {
            return 1100.0F;
        }

            Board board = new Board();
            board.loadFromFen(fen);

            board.setSideToMove(board.getSideToMove().flip());
            boolean opponentChecked = board.isKingAttacked();
            board.setSideToMove(board.getSideToMove().flip());

            if (opponentChecked) {
                return 1000.0F;
            }

            List<Move> legalMoves = board.legalMoves();
            if (legalMoves.isEmpty()) return 900.0F;
            if (legalMoves.size() == 1) return 800.0F;

            MoveInfo[] moves = stockfishClient.getBestMoves(fen, FITNESS_DEPTH, 2);

            if (moves[0].score().equals(moves[1].score())) {
                return 700.0F;
            }

            return fitnessFromLegalPosition(moves[0].score(), moves[1].score());
    }

    /**
     * Tworzy potomną pozycję, łącząc losowy fragment planszy dwóch rodziców.
     *
     * @param parent1Fen pierwsza pozycja rodzicielska
     * @param parent2Fen druga pozycja rodzicielska
     * @return potomna pozycja FEN
     */
    public String crossoverFen(String parent1Fen, String parent2Fen) {
        String[] ranks1 = parent1Fen.trim().split(" ")[0].split("/");
        String[] ranks2 = parent2Fen.trim().split(" ")[0].split("/");

        int start = rand.nextInt(8);
        int length = rand.nextInt(8) + 1;

        StringBuilder childBoard = new StringBuilder();

        for (int i = 0; i < 8; i++) {
            boolean isFromParent2 = false;
            for (int k = 0; k < length; k++) {
                if ((start + k) % 8 == i) {
                    isFromParent2 = true;
                    break;
                }
            }

            childBoard.append(isFromParent2 ? ranks2[i] : ranks1[i]);
            if (i < 7) childBoard.append("/");
        }

        String activeColor = parent1Fen.trim().split(" ")[1];
        return childBoard + " " + activeColor + " - - 0 1";
    }

    /**
     * Tworzy nową populację potomną na podstawie aktualnej populacji.
     */
    public void crossOver() {
        newPopulation.clear();
        newPopulation.add(population.get(0).individual());

        while (newPopulation.size() < POPULATION_SIZE - NEW_POPULATION) {
            int p1 = selectParent();
            int p2 = selectParent();

            if (p1 == p2) continue;

            String child = crossoverFen(population.get(p1).individual(), population.get(p2).individual());
            newPopulation.add(child);
        }
    }

    // wybieram 3 losowych ziutkow z czego najlepszy z nich staje sie rodzicem
    /**
     * Wybiera rodzica metodą turniejową spośród losowych osobników.
     *
     * @return indeks wybranego osobnika
     */
    private int selectParent() {
        int tournamentSize = 3;
        int bestIdx = rand.nextInt(POPULATION_SIZE);

        for (int i = 1; i < tournamentSize; i++) {
            int nextIdx = rand.nextInt(POPULATION_SIZE);
            if (population.get(nextIdx).fitness() < population.get(bestIdx).fitness()) {
                bestIdx = nextIdx;
            }
        }
        return bestIdx;
    }

    /**
     * Mutuje część osobników nowej populacji zgodnie z prawdopodobieństwem mutacji.
     */
    private void mutation() {
        for (int i = 1; i < POPULATION_SIZE - NEW_POPULATION; i++) { //skip index 0 specjalnie
            if (rand.nextFloat() < MUTATION_CHANCE) {
                String mutatedFen = mutateFenBoard(newPopulation.get(i));
                newPopulation.set(i, mutatedFen);
            }
        }
    }

    /**
     * Losowo zmienia jedno pole planszy, nie zastępując znajdującego się na nim króla.
     *
     * @param fen pozycja poddawana mutacji
     * @return zmodyfikowana pozycja FEN
     */
    private String mutateFenBoard(String fen) {
        String[] parts = fen.split(" ");
        char[] board = fenToBoard64(parts[0]);

        int pos = rand.nextInt(64);
        if (board[pos] != 'K' && board[pos] != 'k') {
            char[] possiblePieces = {'.', '.', '.', 'p', 'r', 'n', 'b', 'q', 'P', 'R', 'N', 'B', 'Q'};
            board[pos] = possiblePieces[rand.nextInt(possiblePieces.length)];
        }

        return board64ToFen(board) + " " + parts[1] + " - - 0 1";
    }

    /**
     * Rozwija zapis planszy FEN do tablicy 64 pól.
     *
     * @param fenBoard część FEN opisująca planszę
     * @return tablica znaków reprezentująca pola planszy
     */
    private char[] fenToBoard64(String fenBoard) {
        char[] board = new char[64];
        int idx = 0;
        for (char c : fenBoard.toCharArray()) {
            if (c == '/') continue;
            if (Character.isDigit(c)) {
                int emptyCount = Character.getNumericValue(c);
                for (int i = 0; i < emptyCount; i++) board[idx++] = '.';
            } else {
                board[idx++] = c;
            }
        }
        return board;
    }

    /**
     * Kompresuje tablicę 64 pól do planszowej części zapisu FEN.
     *
     * @param board tablica znaków reprezentująca planszę
     * @return planszowa część pozycji FEN
     */
    private String board64ToFen(char[] board) {
        StringBuilder fen = new StringBuilder();
        for (int rank = 0; rank < 8; rank++) {
            int emptyCount = 0;
            for (int file = 0; file < 8; file++) {
                char piece = board[rank * 8 + file];
                if (piece == '.') {
                    emptyCount++;
                } else {
                    if (emptyCount > 0) {
                        fen.append(emptyCount);
                        emptyCount = 0;
                    }
                    fen.append(piece);
                }
            }
            if (emptyCount > 0) fen.append(emptyCount);
            if (rank < 7) fen.append("/");
        }
        return fen.toString();
    }

    /**
     * Przelicza dopasowanie potomków i uzupełnia populację nowymi losowymi osobnikami.
     */
    private void nextPopulation() {
        for (int i = 0; i < POPULATION_SIZE - NEW_POPULATION; i++) {
            population.set(i, new IndividualFitness(newPopulation.get(i), FenToFitness(newPopulation.get(i))));
        }
        for (int i = POPULATION_SIZE - NEW_POPULATION; i < POPULATION_SIZE; i++){
            String fen = newRandomIndividual();
            population.set(i, new IndividualFitness(fen, FenToFitness(fen)));
        }
    }
}