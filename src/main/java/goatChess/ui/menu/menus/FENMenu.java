package goatChess.ui.menu.menus;

import com.github.bhlangonijr.chesslib.Board;
import com.github.bhlangonijr.chesslib.Side;
import goatChess.Gra;
import goatChess.classification.ChessUtils;
import goatChess.data.Puzzle;
import goatChess.io.CsvParser;
import goatChess.ui.menu.dialog.PuzzleChoseDialog;

import javax.swing.*;

/**
 * Menu operacji związanych z zapisem FEN, pozycjami szachowymi
 * oraz wyborem i prezentacją zadań.
 */
public class FENMenu extends JMenu {
    /**
     * Tworzy menu FEN i zarejestrowane działania do wczytywania pozycji,
     * wyświetlania notacji, losowania zadania oraz wyboru parametrów.
     *
     * @param parent główne okno gry pełniące rolę rodzica dialogów
     *               i dostępu do bieżącego stanu panelu planszy
     * @param board plansza szachowa, na której wczytywana jest pozycja FEN
     *              oraz z której odczytywana jest aktualna pozycja i materiał
     */
    public FENMenu(Gra parent, Board board){
        super("FEN");
        JMenuItem loadFEN = new JMenuItem("Wczytaj pozycję FEN");
        JMenuItem showFEN = new JMenuItem("Pokaż pozycję FEN");
        JMenuItem generateRandomFen = new JMenuItem("Wygeneruj losową pozycję");
        JMenuItem loadPuzzleSelect = new JMenuItem("Wybierz parametry zadania");
        JMenuItem showPuzzleInfo = new JMenuItem("Pokaż informacje o zadaniu");

        loadFEN.addActionListener(e -> {
            String fen = JOptionPane.showInputDialog(parent, "Wprowadź pozycję FEN:", "Wczytaj FEN", JOptionPane.PLAIN_MESSAGE);
            if (fen != null && !fen.trim().isEmpty()) {
                try {
                    board.loadFromFen(fen);
                    parent.repaint();
                } catch (IllegalArgumentException ex) {
                    JOptionPane.showMessageDialog(parent, "Nieprawidłowa pozycja FEN.", "Błąd", JOptionPane.ERROR_MESSAGE);
                }
            }
        });
        showFEN.addActionListener(e -> {
            String fen = board.getFen();
            JOptionPane.showMessageDialog(parent, "Pozycja FEN:\n" + fen, "Zapisz FEN", JOptionPane.INFORMATION_MESSAGE);
        });

        generateRandomFen.addActionListener(e -> {
            Puzzle puzzle = CsvParser.loadPuzzleFromFile();
            parent.loadPuzzle(puzzle);
        });

        showPuzzleInfo.addActionListener(e -> {
            Puzzle puzzle = parent.getBoardPanel().getState().getCurrentPuzzle();
            int whiteMaterial = ChessUtils.countMaterial(board, Side.WHITE);
            int blackMaterial = ChessUtils.countMaterial(board, Side.BLACK);

            String puzzleInfo = "Puzzle Info:\n" +
                    (puzzle != null ? puzzle + "\n" +
                            "Materiał białych: " + whiteMaterial + "\n" +
                            "Materiał czarnych: " + blackMaterial :
                            "Brak załadowanego zadania");

            JOptionPane.showMessageDialog(parent, puzzleInfo, "Puzzle info", JOptionPane.INFORMATION_MESSAGE);
        });

        loadPuzzleSelect.addActionListener(e -> {
            PuzzleChoseDialog puzzleChoseDialog = new PuzzleChoseDialog(parent);
            puzzleChoseDialog.setVisible(true);
        });

        add(generateRandomFen);
        add(loadFEN);
        add(showFEN);
        add(showPuzzleInfo);
        add(loadPuzzleSelect);
    }
}
