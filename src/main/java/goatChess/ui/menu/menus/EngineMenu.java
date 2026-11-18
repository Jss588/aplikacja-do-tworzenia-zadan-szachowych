package goatChess.ui.menu.menus;

import com.github.bhlangonijr.chesslib.Board;
import goatChess.Gra;
import goatChess.data.MoveInfo;
import goatChess.ui.menu.dialog.EngineSettingsDialog;

import javax.swing.*;

import static goatChess.Gra.stockfish;

/**
 * Menu sterujące funkcjami silnika szachowego, w tym wyświetlaniem
 * najlepszych posunięć i zmianą parametrów silnika.
 */
public class EngineMenu extends JMenu {
    /**
     * Tworzy menu silnika i przypisuje działania wyświetlające analizę
     * najlepszych ruchów oraz otwierające okno ustawień silnika.
     *
     * @param parent główne okno gry, które udostępnia panel planszy
     *               i zarządza widocznością panelu silnika
     * @param board plansza szachowa używana do pobrania bieżącej pozycji
     *              w notacji FEN i rozpoczęcia analizy najlepszych ruchów
     */
    public EngineMenu(Gra parent, Board board){
        super("Silnik");
        JMenuItem bestMoves = new JMenuItem("Najlepsze posunięcia");
        JMenuItem engineParameters = new JMenuItem("Zmien parametry silnika"); //TODO Wymyśleć lepszą nazwę na to

        bestMoves.addActionListener(e -> {
            parent.toggleEnginePanel();
            if (parent.isEnginePanelVisible()) {
                parent.getBoardPanel().updateBestMovesAsync(board.getFen());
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
