package goatChess.ui.menu.menus;

import goatChess.Gra;
import goatChess.ui.menu.dialog.PuzzleGenerationDialog;

import javax.swing.*;

import static goatChess.Gra.generateMultiplePuzzles;

public class PuzzleMenu extends JMenu {
    public PuzzleMenu(Gra parent) {
        super("Zadania");

        JMenuItem generateItem = new JMenuItem("Generuj zadania...");
        generateItem.addActionListener(e -> {
            PuzzleGenerationDialog dialog = new PuzzleGenerationDialog(parent);
            dialog.setVisible(true);

            if (dialog.isConfirmed()) {
                int puzzlesCount = dialog.getNumberOfPuzzles();
                int threadsCount = dialog.getNumberOfThreads();

                JOptionPane.showMessageDialog(parent,
                        "Rozpoczęto generowanie " + puzzlesCount + " zadań przy użyciu " + threadsCount + " wątków.",
                        "Generator",
                        JOptionPane.INFORMATION_MESSAGE);

                generateMultiplePuzzles(threadsCount, puzzlesCount);
            }
        });

        add(generateItem);
    }
}