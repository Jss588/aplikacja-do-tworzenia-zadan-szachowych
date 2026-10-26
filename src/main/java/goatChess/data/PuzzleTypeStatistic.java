package goatChess.data;

public record PuzzleTypeStatistic(PuzzleType puzzleType, int properlyClassified, int allOccurrences, int falsePositives, String fenOfFirstOccurrence) {
    @Override
    public String toString() {
        return "puzzleType=" + puzzleType + "\n" +
                "properlyClassified=" + properlyClassified + "\n" +
                "allOccurrences=" + allOccurrences + "\n" +
                "falsePositives=" + falsePositives + "\n" +
                "fenOfFirstOccurrence=" + fenOfFirstOccurrence;
    }

    public float calculatePercentage() {
        if (allOccurrences == 0) {
            return 0;
        } else {
            return ((float) properlyClassified / allOccurrences) * 100;
        }
    }

    public String getPercentageString() {
        return String.format("%.2f%%", calculatePercentage());
    }

    public int getMisclassified() {
        return allOccurrences - properlyClassified;
    }
}