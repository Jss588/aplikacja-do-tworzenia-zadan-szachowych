package goatChess.ui.menu.menus;

import goatChess.Gra;
import goatChess.ui.menu.dialog.PuzzleGenerationDialog;

import javax.swing.*;

public class PuzzleMenu extends JMenu {
    public PuzzleMenu(Gra parent) {
        super("Zadania");

        JMenuItem generateItem = new JMenuItem("Generuj zadania...");
        generateItem.addActionListener(e -> {
            PuzzleGenerationDialog dialog = new PuzzleGenerationDialog(parent);
            dialog.setVisible(true);

            if (dialog.isConfirmed()) {
                Gra.generateMultiplePuzzles(
                        dialog.getNumberOfThreads(),
                        dialog.getNumberOfPuzzles(),
                        dialog.getCustomPieceConfig(),
                        dialog.getSelectedPreset()
                );
            }
        });

        add(generateItem);
    }
}