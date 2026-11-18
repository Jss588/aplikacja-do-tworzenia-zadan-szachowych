package goatChess.ui.menu.menus;

import com.github.bhlangonijr.chesslib.Board;
import goatChess.Gra;

import javax.swing.*;

/**
 * Menu „Wygląd" zawierające ustawienia widoczności strzałek oraz
 * prędkości animacji wykonywanych ruchów.
 */
public class VisualMenu extends JMenu {
    /**
     * Tworzy menu wyglądu i inicjalizuje jego elementy oraz reakcje na wybór.
     *
     * @param parent główne okno gry, z którego pobierany jest stan planszy
     *               i na którym wykonywane są operacje odświeżania interfejsu
     * @param board plansza szachowa przekazywana jako kontekst wizualnego
     *              ustawienia menu; nie jest bezpośrednio modyfikowana
     *              przez tę klasę
     */
    public VisualMenu(Gra parent, Board board) {
        super("Wygląd");
        JCheckBoxMenuItem toggleArrows = new JCheckBoxMenuItem("Pokaż strzałki najlepszych ruchów", true);
        toggleArrows.setSelected(parent.getBoardPanel().getState().isShowArrows());
        toggleArrows.addActionListener(e -> {
            boolean isSelected = toggleArrows.isSelected();
            parent.getBoardPanel().getState().setShowArrows(isSelected);
            parent.getBoardPanel().repaint();
        });
        add(toggleArrows);

        JMenu animSpeedMenu = new JMenu("Prędkość animacji");
        ButtonGroup speedGroup = new ButtonGroup();

        JRadioButtonMenuItem speedSlow = new JRadioButtonMenuItem("Wolno");
        JRadioButtonMenuItem speedNormal = new JRadioButtonMenuItem("Normalnie", true);
        JRadioButtonMenuItem speedFast = new JRadioButtonMenuItem("Szybko");
        JRadioButtonMenuItem speedInstant = new JRadioButtonMenuItem("Natychmiast (brak)");

        speedSlow.addActionListener(e -> {
            parent.getBoardPanel().getState().setAnimDelay(25);
            parent.getBoardPanel().getState().setAnimStep(0.05);
        });
        speedNormal.addActionListener(e -> {
            parent.getBoardPanel().getState().setAnimDelay(15);
            parent.getBoardPanel().getState().setAnimStep(0.1);
        });
        speedFast.addActionListener(e -> {
            parent.getBoardPanel().getState().setAnimDelay(10);
            parent.getBoardPanel().getState().setAnimStep(0.2);
        });
        speedInstant.addActionListener(e -> {
            parent.getBoardPanel().getState().setAnimDelay(1);
            parent.getBoardPanel().getState().setAnimStep(1.0);
        });

        speedGroup.add(speedSlow);
        speedGroup.add(speedNormal);
        speedGroup.add(speedFast);
        speedGroup.add(speedInstant);

        animSpeedMenu.add(speedSlow);
        animSpeedMenu.add(speedNormal);
        animSpeedMenu.add(speedFast);
        animSpeedMenu.add(speedInstant);

        add(animSpeedMenu);
    }
}