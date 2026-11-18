package goatChess.data;

import com.github.bhlangonijr.chesslib.move.Move;

import java.util.List;

/**
 * Kompletne zadanie szachowe przeznaczone do wygenerowania, zapisania lub
 * rozegrania.
 *
 * <p>Obiekt powstaje w {@code RandomFenGenerator} po analizie pozycji przez
 * Stockfish i sklasyfikowaniu jej za pomocą {@code PuzzleClassifier}.
 * {@code PuzzleWorker} zapisuje wygenerowane zadania przez {@code CsvParser},
 * który również odtwarza je z plików CSV. Wczytane zadanie jest używane przez
 * {@code Gra}, {@code BoardState}, {@code BoardController}, menu wyboru zadań
 * oraz menu pozycji FEN do ustawienia planszy i przebiegu rozwiązania.</p>
 */
public record Puzzle(String FEN, List<Move> moveSequence, List<PuzzleType> puzzleTypes, Integer estimatedELORating) {
    @Override
    public String toString() {
        return "FEN='" + FEN + "\n" +
                "bestMove=" + moveSequence + "\n" +
                "puzzleType=" + puzzleTypes + "\n" +
                "estimatedELORating=" + estimatedELORating;
    }
}
