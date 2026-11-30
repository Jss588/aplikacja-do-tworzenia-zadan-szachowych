package goatChess.ui.menu.menus;

import goatChess.Gra;
import goatChess.ui.menu.dialog.PuzzleGenerationDialog;

import javax.swing.*;

/**
 * Menu obsługujące generowanie nowych zadań szachowych.
 */
public class PuzzleMenu extends JMenu {
    /**
     * Tworzy menu zadań i uruchamia dialog konfiguracyjny generowania.
     * Po potwierdzeniu wygenerowana zostanie wskazana liczba zadań
     * przy użyciu zadanej liczby wątków, z wybranym zestawem figur
     * lub presetem końcówki.
     *
     * @param parent główne okno gry pełniące rolę rodzica dialogu
     *               oraz kontekstu generowania zadań
     */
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