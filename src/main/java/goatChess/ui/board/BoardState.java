package goatChess.ui.board;

import com.github.bhlangonijr.chesslib.Square;
import com.github.bhlangonijr.chesslib.move.Move;
import goatChess.data.Puzzle;
import lombok.Getter;
import lombok.Setter;

import java.util.ArrayList;
import java.util.List;

@Getter
@Setter
public class BoardState {
    private Square selectedSquare = null;
    private Square fromSquare = null;
    private Square checkSquare = null;
    private Puzzle currentPuzzle = null;
    private List<Move> bestMoves = new ArrayList<>();
    private List<Move> correctMoveSequence = null;
    private boolean showArrows = false;
    private int dragX = -1;
    private int dragY = -1;
}