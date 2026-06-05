package goatChess.ui.menu;

import javax.swing.*;
import goatChess.Gra;
import goatChess.data.MoveInfo;
import goatChess.engine.StockfishClient;

public class PasekMenu extends JMenuBar {
    public PasekMenu(Gra parentGra) {
        JMenu gameMenu = new JMenu("Gra");
        JMenuItem loadFEN = new JMenuItem("Wczytaj pozycję FEN");
        JMenuItem saveFEN = new JMenuItem("Pokaż pozycję FEN");
        JMenuItem bestMoves = new JMenuItem("Najlepsze posunięcia");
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

        bestMoves.addActionListener(e ->{
                StockfishClient stockfish = new StockfishClient();
            String currentFen = Gra.board.getFen();
            try {
                stockfish.startEngine();
                stockfish.setMultiPV(2);
                MoveInfo[] moves = stockfish.getBestMoves(currentFen, 10);
                if (moves != null) {
                    System.out.println("Najlepszy ruch: " + moves[0]);
                    System.out.println("Drugi najlepszy ruch: " + moves[1]);
                }
                new JDialog(parentGra, "Najlepsze posunięcia", true) {{
                    ((JComponent) getContentPane()).setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));
                    setLayout(new BoxLayout(getContentPane(), BoxLayout.Y_AXIS));
                    add(new JLabel("Najlepszy ruch: " + moves[0]));
                    add(new JLabel("Drugi najlepszy ruch: " + moves[1]));
                    pack();
                    setLocationRelativeTo(parentGra);
                    setVisible(true);
                }};
            } catch (Exception exception) {
                System.out.println("An error occurred while communicating with Stockfish. Make sure the Stockfish engine is running and accessible.");
                exception.printStackTrace();
            }
            finally {
                stockfish.stopEngine();
            }
        });

            exit.addActionListener(e -> System.exit(0));
            gameMenu.add(loadFEN);
            gameMenu.add(saveFEN);
            gameMenu.add(bestMoves);
            gameMenu.add(exit);
            add(gameMenu);
    }
}