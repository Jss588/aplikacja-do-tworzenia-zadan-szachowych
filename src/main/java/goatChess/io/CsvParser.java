package goatChess.io;

import com.github.bhlangonijr.chesslib.Square;
import com.github.bhlangonijr.chesslib.move.Move;
import goatChess.Gra;
import goatChess.data.Puzzle;
import goatChess.data.PuzzleType;
import goatChess.engine.RandomFenGenerator;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardOpenOption;
import java.util.List;

public class CsvParser {
    private static final String GENERATED_PUZZLE_CSV = "generated_puzzles.csv";

    public static void saveToFile(Puzzle puzzle){
        saveToFile(puzzle, GENERATED_PUZZLE_CSV);
    }

    public static void saveToFile(Puzzle puzzle, String filename) {
        try {
            Path path = Paths.get(filename);

            String csvLine = String.format("%s;%s;%s;%d",
                    puzzle.FEN(),
                    puzzle.bestMove().toString(),
                    puzzle.puzzleType().name(),
                    puzzle.estimatedELORating()
            );

            Files.writeString(
                    path,
                    csvLine + System.lineSeparator(),
                    StandardOpenOption.CREATE,
                    StandardOpenOption.APPEND
            );
        } catch (IOException e) {
            System.err.println("Error while trying to save to file: " + e.getMessage());
        }
    }

    public static List<Puzzle> loadAllPuzzles(){
        return loadAllPuzzles(GENERATED_PUZZLE_CSV);
    }

    public static List<Puzzle> loadAllPuzzles(String filename){
        try {
            Path path = Paths.get(filename);

            if (!Files.exists(path)) {
                return List.of(RandomFenGenerator.generateRandomValidFen(Gra.stockfish));
            }

            List<String> lines = Files.readAllLines(path);
            List<Puzzle> puzzleList = new java.util.ArrayList<>();

            for (String line : lines){
                if (line.trim().isEmpty()) {
                    continue;
                }

                Puzzle parsed = parsePuzzleCsv(line);
                if (parsed != null) {
                    puzzleList.add(parsed);
                }
            }

            if (puzzleList.isEmpty()) {
                return List.of(RandomFenGenerator.generateRandomValidFen(Gra.stockfish));
            }

            return puzzleList;

        } catch (Exception e) {
            System.err.println("Error with loading puzzle from file: " + e.getMessage() + ". Generating random puzzle instead.");
            return List.of(RandomFenGenerator.generateRandomValidFen(Gra.stockfish));
        }
    }

    public static Puzzle loadPuzzleFromFile(){
        return loadPuzzleFromFile(GENERATED_PUZZLE_CSV);
    }

    public static Puzzle loadPuzzleFromFile(String filename) {
        try {
            Path path = Paths.get(filename);

            if (!Files.exists(path)) {
                return RandomFenGenerator.generateRandomValidFen(Gra.stockfish);
            }

            List<String> lines = Files.readAllLines(path);

            if (lines.isEmpty()) {
                return RandomFenGenerator.generateRandomValidFen(Gra.stockfish);
            }

            String firstLine = lines.get(0).trim();

            lines.remove(0);
            Files.write(path, lines);

            return parsePuzzleCsv(firstLine);

        } catch (Exception e) {
            System.err.println("Error with loading puzzle from file: " + e.getMessage() + ". Generating random puzzle instead.");
            return RandomFenGenerator.generateRandomValidFen(Gra.stockfish);
        }
    }

    private static Puzzle parsePuzzleCsv(String csvLine) {
        String[] parts = csvLine.trim().split(";");

        if (parts.length < 4) {
            System.err.println("Skipped corrupted CSV line: " + csvLine);
            return null;
        }

        String fen = parts[0];
        String moveStr = parts[1];
        PuzzleType type = PuzzleType.valueOf(parts[2]);
        Integer elo = Integer.parseInt(parts[3]);

        Square from = Square.fromValue(moveStr.substring(0, 2).toUpperCase());
        Square to = Square.fromValue(moveStr.substring(2, 4).toUpperCase());

        Move bestMove = new Move(from, to);
        return new Puzzle(fen, bestMove, type, elo);
    }
}