package goatChess.ui.menu.menus;

import goatChess.Gra;
import goatChess.ui.menu.dialog.PuzzleGenerationDialog;

import javax.swing.*;

import static goatChess.Gra.generateMultiplePuzzles;

/**
 * Menu obsługujące generowanie nowych zadań szachowych.
 */
public class PuzzleMenu extends JMenu {
    /**
     * Tworzy menu zadań i uruchamia dialog konfiguracyjny generowania.
     * Po potwierdzeniu wygenerowane zostanie wskazana liczba zadań
     * przy użyciu zadanej liczby wątków.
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