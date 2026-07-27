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
import java.util.ArrayList;
import java.util.List;

public class CsvParser {
    private static final String GENERATED_PUZZLE_CSV = "generated_puzzles.csv";

    public static void saveToFile(Puzzle puzzle){
        saveToFile(puzzle, GENERATED_PUZZLE_CSV);
    }

    public static void saveToFile(Puzzle puzzle, String filename) {
        try {
            Path path = Paths.get(filename);

            String moveSequence = String.join(",", puzzle.moveSequence().stream()
                    .map(move -> move.getFrom().name().toLowerCase() + move.getTo().name().toLowerCase())
                    .toList());
            String puzzleTypes = String.join(",", puzzle.puzzleTypes().stream().map(Enum::name).toList());

            String csvLine = String.format("%s;%s;%s;%d",
                    puzzle.FEN(),
                    moveSequence,
                    puzzleTypes,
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

        List<Move> moveSequence = new ArrayList<>();
        List<PuzzleType> puzzleTypes = new ArrayList<>();

        String[] moveParts = parts[1].split(",");
        String[] typeParts = parts[2].split(",");

        for (String moveStr : moveParts) {
            if (moveStr.trim().isEmpty()) continue;
            try {
                Square from = Square.fromValue(moveStr.substring(0, 2).toUpperCase());
                Square to = Square.fromValue(moveStr.substring(2, 4).toUpperCase());
                Move move = new Move(from, to);
                moveSequence.add(move);
            } catch (Exception e) {
                System.err.println("Skipped invalid move: " + moveStr);
            }
        }

        for (String typePart : typeParts) {
            try {
                puzzleTypes.add(PuzzleType.valueOf(typePart.trim()));
            } catch (Exception e) {
                System.err.println("Skipped unknown puzzle type: " + typePart.trim());
            }
        }

        Integer elo = Integer.parseInt(parts[3]);

        return new Puzzle(fen, moveSequence, puzzleTypes, elo);
    }
}