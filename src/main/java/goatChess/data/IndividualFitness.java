package goatChess.data;

public record IndividualFitness(String individual, float fitness) {
    public IndividualFitness newScore(int newScore) {
        return new IndividualFitness(this.individual, newScore);
    }

    public IndividualFitness newText(String newText) {
        return new IndividualFitness(newText, this.fitness);
    }
}
