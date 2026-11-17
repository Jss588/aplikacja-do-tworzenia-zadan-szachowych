package goatChess.data;

/**
 * Osobnik populacji algorytmu genetycznego wraz z wartością jego przystosowania.
 *
 * <p>Rekord jest przechowywany w populacji i sortowany przez
 * {@code GeneticAlghoritm}; reprezentuje wygenerowany zapis FEN oraz wynik
 * funkcji {@code FenToFitness}. Metody {@link #newScore(int)} i
 * {@link #newText(String)} służą temu algorytmowi do tworzenia nowych,
 * niemutowalnych wersji osobnika po mutacji lub ponownej ocenie.</p>
 */
public record IndividualFitness(String individual, float fitness) {
    public IndividualFitness newScore(int newScore) {
        return new IndividualFitness(this.individual, newScore);
    }

    public IndividualFitness newText(String newText) {
        return new IndividualFitness(newText, this.fitness);
    }
}
