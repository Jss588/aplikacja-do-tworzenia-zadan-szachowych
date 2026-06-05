package goatChess.ui.menu;

import javax.swing.*;

import com.github.bhlangonijr.chesslib.Board;
import goatChess.Gra;
import goatChess.data.MoveInfo;
import goatChess.engine.RandomFenGenerator;

import static goatChess.Gra.stockfish;

public class PasekMenu extends JMenuBar {
    public PasekMenu(Gra parent, Board board) {
        JMenu gameMenu = new JMenu("Plik");
        JMenuItem loadFEN = new JMenuItem("Wczytaj pozycję FEN");
        JMenuItem saveFEN = new JMenuItem("Pokaż pozycję FEN");
        JMenuItem bestMoves = new JMenuItem("Najlepsze posunięcia");
        JMenuItem generateRandomFen = new JMenuItem("Wygeneruj losową pozycję");
        JMenuItem undoMove = new JMenuItem("Cofnij ruch");
        JMenuItem exit = new JMenuItem("Wyjście");

        JMenu viewMenu = new JMenu("Wygląd");
        JCheckBoxMenuItem toggleArrows = new JCheckBoxMenuItem("Pokaż strzałki najlepszych ruchów", true);

        toggleArrows.addActionListener(e -> {
            boolean isSelected = toggleArrows.isSelected();
            parent.getBoardPanel().setShowArrows(isSelected);
            parent.getBoardPanel().repaint();
        });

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

        undoMove.addActionListener(e -> {
            if (!board.getBackup().isEmpty()) {
                board.undoMove();

                parent.getBoardPanel().setCheckSquare(null);

                parent.getBoardPanel().repaint();
            } else {
                JOptionPane.showMessageDialog(parent, "Brak ruchów do cofnięcia.", "Cofnij ruch", JOptionPane.INFORMATION_MESSAGE);
            }
        });

        bestMoves.addActionListener(e ->{
            String currentFen = board.getFen();
            try {
                MoveInfo[] moves = stockfish.getBestMoves(currentFen, 10,2);
                if (moves != null) {
                    System.out.println("Najlepszy ruch: " + moves[0]);
                    System.out.println("Drugi najlepszy ruch: " + moves[1]);
                }
                new JDialog(parent, "Najlepsze posunięcia", true) {{
                    ((JComponent) getContentPane()).setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));
                    setLayout(new BoxLayout(getContentPane(), BoxLayout.Y_AXIS));
                    add(new JLabel("Najlepszy ruch: " + moves[0]));
                    add(new JLabel("Drugi najlepszy ruch: " + moves[1]));
                    pack();
                    setLocationRelativeTo(parent);
                    setVisible(true);
                }};
            } catch (Exception exception) {
                System.out.println("An error occurred while communicating with Stockfish. Make sure the Stockfish engine is running and accessible.");
                exception.printStackTrace();
            }
        });

        generateRandomFen.addActionListener(e -> {
            String newFen = RandomFenGenerator.loadFenFromFile();
            parent.loadNewGame(newFen);
        });

        exit.addActionListener(e -> System.exit(0));
        gameMenu.add(loadFEN);
        gameMenu.add(saveFEN);
        gameMenu.add(undoMove);
        gameMenu.add(bestMoves);
        gameMenu.add(generateRandomFen);
        gameMenu.add(exit);
        viewMenu.add(toggleArrows);
        add(gameMenu);
        add(viewMenu);
    }
}