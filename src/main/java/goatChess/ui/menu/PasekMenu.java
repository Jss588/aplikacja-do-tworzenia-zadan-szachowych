package goatChess.ui.menu;

import javax.swing.*;

import com.github.bhlangonijr.chesslib.Board;
import goatChess.Gra;
import goatChess.ui.menu.menus.EngineMenu;
import goatChess.ui.menu.menus.FENMenu;
import goatChess.ui.menu.menus.PuzzleMenu;
import goatChess.ui.menu.menus.VisualMenu;

public class PasekMenu extends JMenuBar {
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