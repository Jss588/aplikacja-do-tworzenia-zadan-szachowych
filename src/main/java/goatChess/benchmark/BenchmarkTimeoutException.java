package goatChess.benchmark;

/**
 * Rzucany, gdy generowanie jednego zadania przekroczy limit czasu benchmarku.
 * Pozwala przerwać pętlę {@code while(true)} algorytmu genetycznego bez blokowania serii.
 */
public class BenchmarkTimeoutException extends RuntimeException {
    public BenchmarkTimeoutException() {
        super("Przekroczono limit czasu generowania zadania");
    }
}
