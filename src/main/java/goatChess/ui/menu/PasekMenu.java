package goatChess.ui.menu;

import javax.swing.*;
import goatChess.Gra;

public class PasekMenu extends JMenuBar {
    public PasekMenu(Gra parentGra) {
        JMenu gameMenu = new JMenu("Gra");

        JMenuItem newGame = new JMenuItem("Nowa Gra");
        //newGame.addActionListener(e -> parentGra.startNewGame());

        JMenuItem exit = new JMenuItem("Wyjdź");
        exit.addActionListener(e -> System.exit(0));

        gameMenu.add(newGame);
        gameMenu.addSeparator();
        gameMenu.add(exit);
        add(gameMenu);
    }
}