package goatChess.benchmark;

/**
 * Etapy pipeline'u generowania zadania, których czas jest mierzony.
 */
public enum PipelineStage {
    /** Całe {@code generateRandomValidFen}. */
    TOTAL("total_ms"),
    /** Konstruktor {@code GeneticAlghoritm} i {@code StartAlgorithm}, suma po uruchomieniach. */
    GA("ga_ms"),
    /** Sprawdzenia legalności kandydata. */
    VALIDATION("validation_ms"),
    /** {@code isAPuzzle}, suma po wszystkich kandydatach. */
    IS_A_PUZZLE("is_a_puzzle_ms"),
    /** Oczekiwanie na {@code synchronized(Gra.maiaClients)}. */
    MAIA_LOCK_WAIT("maia_lock_wait_ms"),
    /** Pętla po klientach Maia, bez czekania na blokadę. */
    MAIA_RATING("maia_rating_ms"),
    /** Całe {@code classifyPuzzleTypes}. */
    CLASSIFICATION("classification_ms"),
    CLASSIFICATION_MATE("classification_mate_ms"),
    CLASSIFICATION_POSITIONAL("classification_positional_ms"),
    /** Przewaga, długość i {@code generateBoardStates}. */
    CLASSIFICATION_OTHER("classification_other_ms"),
    /** Zapis zadania do pliku CSV. */
    CSV_SAVE("csv_save_ms");

    private final String csvColumn;

    PipelineStage(String csvColumn) {
        this.csvColumn = csvColumn;
    }

    /**
     * @return nazwa kolumny w {@code pipeline_metrics.csv}
     */
    public String csvColumn() {
        return csvColumn;
    }
}
