package goatChess.ui.menu;

import javax.swing.*;

import com.github.bhlangonijr.chesslib.Board;
import goatChess.Gra;
import goatChess.ui.menu.menus.EngineMenu;
import goatChess.ui.menu.menus.FENMenu;
import goatChess.ui.menu.menus.PuzzleMenu;
import goatChess.ui.menu.menus.VisualMenu;

/**
 * Pasek głównego menu aplikacji z opcjami dotyczącymi planszy, silnika,
 * zadań szachowych oraz cofania ruchów.
 */
public class PasekMenu extends JMenuBar {
    /**
     * Tworzy pasek menu i dodaje do niego wszystkie dostępne podmenu.
     *
     * @param parent główne okno gry, które stanowi rodzica dla dialogów
     *               i przekazuje stan planszy oraz interfejs użytkownika
     * @param board plansza szachowa reprezentująca bieżącą pozycję;
     *              jest przekazywana do menu potrzebujących informacji o FEN
     *              lub wykonywanych ruchach
     */
    public PasekMenu(Gra parent, Board board) {
        VisualMenu visualMenu = new VisualMenu(parent,board);
        FENMenu fenMenu = new FENMenu(parent,board);
        EngineMenu engineMenu = new EngineMenu(parent, board);
        PuzzleMenu puzzlesMenu = new PuzzleMenu(parent);
        UndoButton undobutton = new UndoButton(parent,board);



        add(fenMenu);
        add(visualMenu);
        add(engineMenu);
        add(puzzlesMenu);
        add(undobutton);
    }
}