package goatChess.engine;

import goatChess.data.IndividualFitness;
import goatChess.data.MoveInfo;

import java.util.ArrayList;

public class GeneticAlghoritm {
    private ArrayList<IndividualFitness> population = new ArrayList<>();
    private final int NUMBEROFPUPULATIONS = 100;
    private final float MUTATIONCHANCE = 0.9F;
    private final int SIZEOFPOPULATION = 100;
    private StockfishClient stockfishClient;

    GeneticAlghoritm(StockfishClient stockfishClient){
        for (int i =0; i<SIZEOFPOPULATION; i++){
            String randomFen = RandomFenGenerator.generateRandomFen();
            population.add(new IndividualFitness(randomFen, FenToFitness(randomFen)));
        }
        this.stockfishClient = stockfishClient;
        Alghoritm();
    }

    public void Alghoritm(){
        for (int i =0; i<SIZEOFPOPULATION; i++){
            population.set(i, population.get(i).newScore(1));
        }
    }

    public int FenToFitness(String FEN){
        MoveInfo[] moves = new MoveInfo[2];
        moves = stockfishClient.getBestMoves(FEN, 10, 2);
        return 0; //TODO
    }

    private void crossOver(){
        //TODO
    }

    private void mutation(){
        //TODO
    }

    private void nextPopulation(){
        //TODO
    }
}
