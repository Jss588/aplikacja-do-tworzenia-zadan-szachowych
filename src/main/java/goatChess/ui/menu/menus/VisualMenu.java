package goatChess.ui.menu.menus;

import com.github.bhlangonijr.chesslib.Board;
import goatChess.Gra;

import javax.swing.*;

public class VisualMenu extends JMenu {
    public VisualMenu(Gra parent, Board board){
        super("Wygląd");
        JCheckBoxMenuItem toggleArrows = new JCheckBoxMenuItem("Pokaż strzałki najlepszych ruchów", true);
        toggleArrows.setSelected(parent.getBoardPanel().getState().isShowArrows());
        toggleArrows.addActionListener(e -> {
            boolean isSelected = toggleArrows.isSelected();
            parent.getBoardPanel().getState().setShowArrows(isSelected);
            parent.getBoardPanel().repaint();
        });
        add(toggleArrows);
    }
}
