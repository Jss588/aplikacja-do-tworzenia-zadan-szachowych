package goatChess.ui.board;

import com.github.bhlangonijr.chesslib.Square;
import com.github.bhlangonijr.chesslib.move.Move;
import goatChess.data.Puzzle;
import lombok.Getter;
import lombok.Setter;

import java.util.ArrayList;
import java.util.List;
import java.util.Stack;

/**
 * Przechowuje stan prezentacji i interakcji z planszą szachową.
 *
 * <p>Adnotacje Lombok {@code @Getter} i {@code @Setter} generują publiczne
 * metody dostępowe dla wszystkich pól tej klasy.</p>
 */
@Getter @Setter
public class BoardState {
    private Square selectedSquare = null;
    private Square fromSquare = null;
    private Square checkSquare = null;
    private Puzzle currentPuzzle = null;
    private List<Move> bestMoves = new ArrayList<>();

    private int puzzleMoveIndex = 0;
    private Stack<Move> undoneMoves = new Stack<>();

    private boolean showArrows = false;
    private int dragX = -1;
    private int dragY = -1;

    private boolean flipped = false;
    private int score = 1000;
    private boolean puzzleResolved = false;
    private Move animatingMove = null;
    private double animProgress = 0.0;
    private int animDelay = 15;
    private double animStep = 0.05;
}