package goatChess.ui.menu.menus;

import goatChess.Gra;
import goatChess.ui.menu.dialog.EngineSettingsDialog;

import javax.swing.*;

public class EngineMenu extends JMenu {
    public EngineMenu(Gra parent){
        super("Silnik");
        JMenuItem bestMoves = new JMenuItem("Najlepsze posunięcia");
        JMenuItem engineParameters = new JMenuItem("Zmien parametry silnika"); //TODO Wymyśleć lepszą nazwę na to

        bestMoves.addActionListener(e -> {
            parent.toggleEnginePanel();
            if (parent.isEnginePanelVisible()) {
                parent.getBoardPanel().updateBestMovesAsync();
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
