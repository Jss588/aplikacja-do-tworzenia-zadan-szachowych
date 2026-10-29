package goatChess.engine;

import com.github.bhlangonijr.chesslib.Board;
import com.github.bhlangonijr.chesslib.move.Move;
import goatChess.data.IndividualFitness;
import goatChess.data.MoveInfo;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Random;

import static goatChess.engine.RandomFenGenerator.generateRandomFen;

public class GeneticAlghoritm {
    private ArrayList<IndividualFitness> population = new ArrayList<>();
    private ArrayList<String> newPopulation = new ArrayList<>();
    private final int POPULATION_SIZE = 20;
    private final float MUTATION_CHANCE = 0.3F;
    private final int NEW_POPULATION = 5;
    private final StockfishClient stockfishClient;
    private final int ACCEPTABLE_FITNESS = 10;
    private final Random rand = new Random();

    public GeneticAlghoritm(StockfishClient stockfishClient) {
        this.stockfishClient = stockfishClient;
        for (int i = 0; i < POPULATION_SIZE; i++) {
            String randomFen = generateRandomFen();
            population.add(new IndividualFitness(randomFen, FenToFitness(randomFen)));
        }
    }

    public String StartAlghoritm() {
        int generation = 0;
        while (true) {
            population.sort(Comparator.comparingDouble(IndividualFitness::fitness));
            System.out.println("Generacja " + generation + " | Najlepszy fitness: " + population.get(0).fitness());

            if (population.get(0).fitness() < ACCEPTABLE_FITNESS) {
                System.out.println(population.get(0).individual());
              //  return "7N/3b3B/8/4K3/8/3R1Pnk/1n4b1/2q2R2 w - - 0 1";
                return population.get(0).individual();
            }

            crossOver();
            mutation();
            nextPopulation();
            generation++;
        }
    }

    boolean hasTwoKings(String fen) {
        String p = fen.split(" ")[0];
        return p.length() - p.replace("K", "").length() == 1 &&
                p.length() - p.replace("k", "").length() == 1; // 1 + 1 = 2
    }

    public static float fitnessFromLegalPosition(int move0, int move1){
        return Math.min(600.0F,
                Math.max(move1, 0.0F) +
                        Math.abs(Math.min(0.0F,move0) + Math.abs(1000.0F / (move0 - move1))));
    }

    public float FenToFitness(String fen) {
        if (!fen.contains("K") || !fen.contains("k") || !hasTwoKings(fen)) {
            return 1100.0F;
        }
        // pionki na ostatniej linii i pierwszej
        String[] ranks = fen.trim().split(" ")[0].split("/");
        if (ranks[0].contains("P") || ranks[0].contains("p") ||
                ranks[7].contains("P") || ranks[7].contains("p")) {
            return 1100.0F;
        }

       // try {
            Board board = new Board();
            board.loadFromFen(fen);

            //TODO jest duzo zadan gdzie jestesmy szachowani czy my sie tym przejmujemy?
//            if (board.isKingAttacked()) {
//                return 1000.0F;
//            }

            board.setSideToMove(board.getSideToMove().flip());
            boolean opponentChecked = board.isKingAttacked();
            board.setSideToMove(board.getSideToMove().flip());

            if (opponentChecked) {
                return 1000.0F;
            }

            List<Move> legalMoves = board.legalMoves();
            if (legalMoves.isEmpty()) return 900.0F;
            if (legalMoves.size() == 1) return 800.0F;

            MoveInfo[] moves = stockfishClient.getBestMoves(fen, 8, 2);
          //  if (moves == null || moves.length < 2) return 1100.0F;
            if (moves == null || moves.length == 0 || moves[0] == null) {
                System.out.println("moves[0] jest null lub tablica jest pusta");
                moves = stockfishClient.getBestMoves(fen, 8, 2);
            }
            if (moves[0].score().equals(moves[1].score())) {
                return 700.0F;
            }

            String p = fen.split(" ")[0];
            int kara = p.length() - p.replace("n", "").length();
            kara += p.length() - p.replace("N", "").length();

            return fitnessFromLegalPosition(moves[0].score(), moves[1].score())  + 400 - kara * 10;
//            return Math.min(600.0F,
//                    Math.max(moves[1].score(), 0.0F) +
//                            Math.abs(Math.min(0.0F, moves[0].score()) + Math.abs(1000.0F / (moves[0].score() - moves[1].score()))));
//        } catch (Exception e) {
//            return 1100.0F;
//        }
    }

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

    private void mutation() {
        for (int i = 1; i < POPULATION_SIZE - NEW_POPULATION; i++) { //skip index 0 specjalnie
            if (rand.nextFloat() < MUTATION_CHANCE) {
                String mutatedFen = mutateFenBoard(newPopulation.get(i));
                newPopulation.set(i, mutatedFen);
            }
        }
    }

    private String mutateFenBoard(String fen) {
        String[] parts = fen.split(" ");
        char[] board = fenToBoard64(parts[0]);

        int pos = rand.nextInt(64);
        if (board[pos] != 'K' && board[pos] != 'k') {
            //char[] possiblePieces = {'.', '.', '.', 'p', 'r', 'n', 'b', 'q', 'P', 'R', 'N', 'B', 'Q'};
            char[] possiblePieces = {'.', '.', '.', 'n', 'n', 'n', 'n', 'n', 'N', 'N', 'N', 'N', 'N'};
            board[pos] = possiblePieces[rand.nextInt(possiblePieces.length)];
        }

        return board64ToFen(board) + " " + parts[1] + " - - 0 1";
    }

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

    private void nextPopulation() {
        for (int i = 0; i < POPULATION_SIZE - NEW_POPULATION; i++) {
            population.set(i, new IndividualFitness(newPopulation.get(i), FenToFitness(newPopulation.get(i))));
        }
        for (int i = POPULATION_SIZE - NEW_POPULATION; i < POPULATION_SIZE; i++){
            String fen = generateRandomFen();
            population.set(i, new IndividualFitness(fen, FenToFitness(fen)));
        }
    }
}