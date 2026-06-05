package goatChess.ui.menu;

import javax.swing.*;
import goatChess.Gra;

public class PasekMenu extends JMenuBar {
    public PasekMenu(Gra parentGra) {
        JMenu gameMenu = new JMenu("Gra");
        JMenuItem loadFEN = new JMenuItem("Wczytaj pozycję FEN");
        JMenuItem saveFEN = new JMenuItem("Pokaż pozycję FEN");
        JMenuItem exit = new JMenuItem("Wyjście");

        loadFEN.addActionListener(e -> {
            String fen = JOptionPane.showInputDialog(parentGra, "Wprowadź pozycję FEN:", "Wczytaj FEN", JOptionPane.PLAIN_MESSAGE);
            if (fen != null && !fen.trim().isEmpty()) {
                try {
                    Gra.board.loadFromFen(fen);
                    parentGra.getBoardPanel().repaint();
                } catch (IllegalArgumentException ex) {
                    JOptionPane.showMessageDialog(parentGra, "Nieprawidłowa pozycja FEN.", "Błąd", JOptionPane.ERROR_MESSAGE);
                }
            }
        });

        saveFEN.addActionListener(e -> {
            String fen = Gra.board.getFen();
            JOptionPane.showMessageDialog(parentGra, "Pozycja FEN:\n" + fen, "Zapisz FEN", JOptionPane.INFORMATION_MESSAGE);
        });

        exit.addActionListener(e -> System.exit(0));
        gameMenu.add(loadFEN);
        gameMenu.add(saveFEN);
        gameMenu.add(exit);
        add(gameMenu);
    }
}