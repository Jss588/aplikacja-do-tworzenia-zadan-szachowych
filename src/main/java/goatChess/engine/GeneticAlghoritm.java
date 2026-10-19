package goatChess.engine;

import com.github.bhlangonijr.chesslib.Board;
import com.github.bhlangonijr.chesslib.move.Move;
import goatChess.data.IndividualFitness;
import goatChess.data.MoveInfo;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Random;

public class GeneticAlghoritm {
    private ArrayList<IndividualFitness> population = new ArrayList<>();
    private ArrayList<String> newPopulation = new ArrayList<>();
    private final int NUMBEROFPUPULATIONS = 100;
    private final float CROSSOVER_PROBABILITY = 0.9F;
    private final float PARENTS_PORTION = 0.3F;
    private final float ELITE_RATIO = 0.1F;
    private final float MUTATIONCHANCE = 0.05F;
    private final int SIZEOFPOPULATION = 20;
    private StockfishClient stockfishClient;
    Random rand = new Random();
//TODO usunac magiczne liczby
    GeneticAlghoritm(StockfishClient stockfishClient){
        this.stockfishClient = stockfishClient;
        for (int i =0; i<SIZEOFPOPULATION; i++){
            String randomFen = RandomFenGenerator.generateRandomFen();
            population.add(new IndividualFitness(randomFen, FenToFitness(randomFen)));
        }
    }

    public String StartAlghoritm(){
        while (true){
           population.sort(Comparator.comparingDouble(IndividualFitness::fitness));
           if(population.get(0).fitness() < 1){ //TODO do przetestowania
               return population.get(0).individual();
           }
           crossOver();
           mutation();
           nextPopulation();
        }
    }

    public float FenToFitness(String fen){
        MoveInfo[] moves;
        Board board = new Board();
        if (!fen.contains("K") || !fen.contains("k")) {
            return 10;
        }
        try {
            board.loadFromFen(fen);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
        boolean sideToMoveChecked = board.isKingAttacked();

        board.setSideToMove(board.getSideToMove().flip());
        boolean opponentChecked = board.isKingAttacked();
        board.setSideToMove(board.getSideToMove().flip());
        if (opponentChecked){
            return 10;
        }
        List<Move> legalMoves = board.legalMoves();
        if(legalMoves.isEmpty()){
            return 9;
        }
        if(legalMoves.size() == 1){
            return 8;
        }
        try {
            moves = stockfishClient.getBestMoves(fen, 8, 2);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
        try {
            if(moves[0].score().equals(moves[1].score())){
            return 7;
        }
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
        return Math.min(6,
                Math.max(moves[1].score(), 0.0F) +
                Math.abs(Math.min(0.0F, moves[0].score())  + Math.abs(1/ (moves[0].score() - moves[1].score()))));
    }

    public static String crossoverFen(String parent1Fen, String parent2Fen) {
        String[] parts1 = parent1Fen.trim().split(" ");
        String[] parts2 = parent2Fen.trim().split(" ");
        String[] board1Ranks = parts1[0].split("/");
        String[] board2Ranks = parts2[0].split("/");
        String[] childRanks = new String[8];

        for (int rank = 0; rank < 8; rank++) {
            if (rank == 2 || rank == 3 || rank == 4 || rank == 5) {
                childRanks[rank] = board2Ranks[rank];
            } else {
                childRanks[rank] = board1Ranks[rank];
            }
        }

        StringBuilder childBoard = new StringBuilder();
        for (int i = 0; i < 8; i++) {
            childBoard.append(childRanks[i]);
            if (i < 7) {
                childBoard.append("/");
            }
        }
        String activeColor = parts1.length > 1 ? parts1[1] : "w";

        return childBoard.toString() + " " + activeColor + " - - 0 1";
    }

    public void crossOver(){
        newPopulation.add(population.get(0).individual()); //TODO bedzie liczone dwa razy :(
        for (int i =0; i<19; i++){
            int secondParent;
            int firstParent = rand.nextInt(6);
            do {
                secondParent = rand.nextInt(6);
            } while (secondParent == firstParent);
            String child = crossoverFen(population.get(firstParent).individual(),
                    population.get(secondParent).individual());
            newPopulation.add(child);
        }
    }


    //TODO chat cos odwalil, ze nie dziala goacik
    public static String mutationFEN(String fen) {
        String pieces = "pnrqbkPNRQBK";
        Random rand = new Random();

        String[] parts = fen.trim().split(" ");
        StringBuilder board = new StringBuilder(parts[0]);

        int action = rand.nextInt(3);
        int pos = rand.nextInt(board.length());

        switch (action) {
            case 0 -> {
                char randomPiece = pieces.charAt(rand.nextInt(pieces.length()));
                board.setCharAt(pos, randomPiece);
            }
            case 1 -> {
                if (board.length() > 5) {
                    board.deleteCharAt(pos);
                }
            }
            case 2 -> {
                char randomPiece = pieces.charAt(rand.nextInt(pieces.length()));
                board.insert(pos, randomPiece);
            }
        }

        parts[0] = board.toString();
        return String.join(" ", parts);
    }


    private void mutation(){
        for (int i = 1; i<SIZEOFPOPULATION; i++){
            if(rand.nextDouble() < MUTATIONCHANCE){
               this.newPopulation.set(i, mutationFEN(this.newPopulation.get(i)));
            }
        }
        //TODO
    }

    private void nextPopulation(){
        for (int i =0; i<SIZEOFPOPULATION; i++){
            this.population.set(i, new IndividualFitness(this.newPopulation.get(i),
                    FenToFitness(this.newPopulation.get(i))));
        }
        this.newPopulation.clear();
        System.out.println();
    }
}
