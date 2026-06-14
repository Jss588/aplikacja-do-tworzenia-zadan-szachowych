package goatChess.ui.menu.menus;

import com.github.bhlangonijr.chesslib.Board;
import goatChess.Gra;
import goatChess.engine.RandomFenGenerator;

import javax.swing.*;

public class FENMenu extends JMenu {
    public FENMenu(Gra parent, Board board){
        super("FEN");
        JMenuItem loadFEN = new JMenuItem("Wczytaj pozycję FEN");
        JMenuItem saveFEN = new JMenuItem("Pokaż pozycję FEN");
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
        saveFEN.addActionListener(e -> {
            String fen = board.getFen();
            JOptionPane.showMessageDialog(parent, "Pozycja FEN:\n" + fen, "Zapisz FEN", JOptionPane.INFORMATION_MESSAGE);
        });
        generateRandomFen.addActionListener(e -> {
            String newFen = RandomFenGenerator.loadFenFromFile();
            parent.loadNewGame(newFen);
        });

        add(generateRandomFen);
        add(loadFEN);
        add(saveFEN);
    }
}
