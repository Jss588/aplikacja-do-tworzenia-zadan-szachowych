package goatChess.ui.menu.menus;

import com.github.bhlangonijr.chesslib.Board;
import goatChess.Gra;
import goatChess.data.MoveInfo;
import goatChess.ui.menu.dialog.EngineSettingsDialog;

import javax.swing.*;

import static goatChess.Gra.stockfish;

public class EngineMenu extends JMenu {
    public EngineMenu(Gra parent, Board board){
        super("Silnik");
        JMenuItem bestMoves = new JMenuItem("Najlepsze posunięcia");
        JMenuItem engineParameters = new JMenuItem("Zmien parametry silnika"); //TODO Wymyśleć lepszą nazwę na to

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

        engineParameters.addActionListener(e->{
            EngineSettingsDialog dialog = new EngineSettingsDialog(parent, parent.getBoardPanel());
            dialog.setVisible(true);
        });
        add(bestMoves);
        add(engineParameters);
    }
}
