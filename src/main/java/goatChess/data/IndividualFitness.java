package goatChess.data;

public record IndividualFitness(String indiwidual, int fitness) {
    public IndividualFitness newScore(int newScore) {
        return new IndividualFitness(this.indiwidual, newScore);
    }

    public IndividualFitness newText(String newText) {
        return new IndividualFitness(newText, this.fitness);
    }
}
