package goatChess.ui.menu.menus;

import com.github.bhlangonijr.chesslib.Board;
import goatChess.Gra;
import goatChess.data.Puzzle;
import goatChess.io.CsvParser;

import javax.swing.*;

public class FENMenu extends JMenu {
    public FENMenu(Gra parent, Board board){
        super("FEN");
        JMenuItem loadFEN = new JMenuItem("Wczytaj pozycję FEN");
        JMenuItem showFEN = new JMenuItem("Pokaż pozycję FEN");
        JMenuItem generateRandomFen = new JMenuItem("Wygeneruj losową pozycję");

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
            JOptionPane.showMessageDialog(parent, puzzle.toString(), "Puzzle info", JOptionPane.INFORMATION_MESSAGE);
            parent.loadPuzzle(puzzle);
        });

        add(generateRandomFen);
        add(loadFEN);
        add(showFEN);
    }
}
