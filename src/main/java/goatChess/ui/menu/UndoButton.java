package goatChess.ui.menu;

import com.github.bhlangonijr.chesslib.Board;
import goatChess.Gra;

import javax.swing.*;

public class UndoButton extends JButton {
    public UndoButton(Gra parent, Board board){
        super("Cofnij Ruch");

        this.addActionListener(e -> {
            if (!board.getBackup().isEmpty()) {
                board.undoMove();

                parent.getBoardPanel().getState().setCheckSquare(null);

                parent.getBoardPanel().repaint();
            } else {
                JOptionPane.showMessageDialog(parent, "Brak ruchów do cofnięcia.", "Cofnij ruch", JOptionPane.INFORMATION_MESSAGE);
            }
        });
    }
}
