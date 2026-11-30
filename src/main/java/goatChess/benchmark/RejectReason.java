package goatChess.benchmark;

/**
 * Przyczyny odrzucenia kandydata w {@code RandomFenGenerator.generateRandomValidFen}.
 * Po jednej wartości na każde {@code continue} lub {@code catch}.
 */
public enum RejectReason {
    NO_KING("reject_no_king"),
    OPPONENT_IN_CHECK("reject_opponent_in_check"),
    TOO_FEW_MOVES("reject_too_few_moves"),
    NO_LEGAL_MOVES("reject_no_legal_moves"),
    NOT_A_PUZZLE("reject_not_a_puzzle"),
    EXCEPTION("reject_exception");

    private final String csvColumn;

    RejectReason(String csvColumn) {
        this.csvColumn = csvColumn;
    }

    /**
     * @return nazwa kolumny w {@code pipeline_metrics.csv}
     */
    public String csvColumn() {
        return csvColumn;
    }
}
