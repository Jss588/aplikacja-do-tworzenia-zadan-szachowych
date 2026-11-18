package goatChess.ui.menu;

import com.github.bhlangonijr.chesslib.Board;
import goatChess.Gra;

import javax.swing.*;
import java.awt.event.ActionEvent;

/**
 * Przycisk interfejsu umożliwiający cofnięcie ostatnio wykonanego ruchu
 * na planszy szachowej.
 */
public class UndoButton extends JButton {
    /**
     * Tworzy przycisk „Cofnij Ruch" i ustawia jego obsługę zdarzeń.
     * Wywołanie akcji cofnięcia następuje na panelu planszy; gdy nie ma
     * ruchów do cofnięcia, użytkownik otrzymuje komunikat informacyjny.
     *
     * @param parent główne okno gry zawierające panel planszy; używane
     *               jako rodzic okna informacyjnego
     * @param board plansza szachowa przekazywana w celu zgodności z API
     *              menu planszy; bieżące cofanie odbywa się przez akcję
     *              zarejestrowaną w panelu planszy
     */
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