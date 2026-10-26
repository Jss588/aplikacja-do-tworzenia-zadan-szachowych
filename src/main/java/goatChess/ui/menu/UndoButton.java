package goatChess.ui.menu;

import com.github.bhlangonijr.chesslib.Board;
import goatChess.Gra;

import javax.swing.*;
import java.awt.event.ActionEvent;

public class UndoButton extends JButton {
    public UndoButton(Gra parent, Board board) {
        super("Cofnij Ruch");
        this.addActionListener(e -> {
            Action undoAction = parent.getBoardPanel().getActionMap().get("undoMove");
            if (undoAction != null) {
                undoAction.actionPerformed(new ActionEvent(this, ActionEvent.ACTION_PERFORMED, null));
            } else {
                JOptionPane.showMessageDialog(parent, "Brak ruchów do cofnięcia.", "Cofnij ruch", JOptionPane.INFORMATION_MESSAGE);
            }
        });
    }
}