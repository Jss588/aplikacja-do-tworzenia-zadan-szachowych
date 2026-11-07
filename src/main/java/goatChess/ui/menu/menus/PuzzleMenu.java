package goatChess.ui.menu.menus;

import com.github.bhlangonijr.chesslib.Piece;
import goatChess.Gra;
import goatChess.ui.menu.dialog.PuzzleGenerationDialog;

import javax.swing.*;

import java.util.Map;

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
                Map<Piece, Integer> customConfig = dialog.getCustomPieceConfig();

                // Wywołanie zaktualizowanej funkcji generującej:
                generateMultiplePuzzles(threadsCount, puzzlesCount);
            }
        });

        add(generateItem);
    }
}