package goatChess.classification;

import com.github.bhlangonijr.chesslib.*;
import com.github.bhlangonijr.chesslib.move.Move;
import goatChess.data.PuzzleSequence;

import java.util.*;

@SuppressWarnings("unused")
public class ChessUtils {
    private static final Set<PieceType> RAY_PIECE_TYPES = EnumSet.of(
            PieceType.QUEEN, PieceType.ROOK, PieceType.BISHOP
    );
    private static final Set<PieceType> NOT_TRAPABLE_TYPES = EnumSet.of(
            PieceType.KING, PieceType.PAWN, PieceType.NONE
    );

    private static final Set<Rank> BACK_RANK = EnumSet.of(
            Rank.RANK_8, Rank.RANK_1
    );

    private static final Set<File> SIDE_FILES = EnumSet.of(
            File.FILE_A, File.FILE_H
    );

    private static final Set<PieceType> STRAIGHT_PIECE_TYPES = EnumSet.of(
            PieceType.QUEEN, PieceType.ROOK
    );

    private static final Set<PieceType> ATTRACTION_PIECE_TYPES = EnumSet.of(
            PieceType.QUEEN, PieceType.ROOK, PieceType.KING
    );

    /**
     * Returns the standard material value of a piece.
     */
    public static int getPieceValue(Piece piece){
        return getPieceValue(piece.getPieceType());
    }

    /**
     * Returns the standard material value of a piece type.
     */
    public static int getPieceValue(PieceType type) {
        return switch (type) {
            case PAWN -> 1;
            case KNIGHT, BISHOP -> 3;
            case ROOK -> 5;
            case QUEEN -> 9;
            default -> 0;
        };
    }

    /**
     * Returns a piece value that treats the king as more valuable than any
     * capturable piece.
     */
    public static int getKingValue(Piece piece) {
        return piece.getPieceType() == PieceType.KING ? 99 : getPieceValue(piece);
    }

    /**
     * Creates a puzzle sequence from a starting FEN and a move sequence.
     */
    public static PuzzleSequence createSequence(String fen, List<Move> moves) {
        Board board = new Board();
        board.loadFromFen(fen);
        return createSequenceWithPreMoveBoards(board, moves);
    }

    /**
     * Creates a puzzle sequence from a starting board and a move sequence.
     */
    public static PuzzleSequence createSequenceFromBoard(Board startBoard, List<Move> moves) {
        return createSequenceWithPreMoveBoards(startBoard, moves);
    }

    /**
     * Builds a sequence containing the board state before each move.
     */
    private static PuzzleSequence createSequenceWithPreMoveBoards(Board startBoard, List<Move> moves) {
        List<Board> boards = new java.util.ArrayList<>();
        Board board = startBoard.clone();
        boards.add(board.clone());
        for (int i = 0; i < moves.size() - 1; i++) {
            board.doMove(moves.get(i));
            boards.add(board.clone());
        }
        return new PuzzleSequence(boards, moves);
    }

    /**
     * Mirrors a square across the vertical centre of the board.
     */
    public static Square flipHorizontalSquare(Square square) {
        int file = square.getFile().ordinal();
        int rank = square.getRank().ordinal();
        int flippedFile = 7 - file;
        return Square.values()[rank * 8 + flippedFile];
    }

    /**
     * Mirrors both squares of a move across the vertical centre of the board.
     */
    public static Move flipHorizontalMove(Move move) {
        Square flippedFrom = flipHorizontalSquare(move.getFrom());
        Square flippedTo = flipHorizontalSquare(move.getTo());
        Piece promotion = move.getPromotion();
        return new Move(flippedFrom, flippedTo, promotion);
    }

    /**
     * Creates a puzzle sequence after mirroring the starting position and moves.
     */
    public static PuzzleSequence createFlippedSequence(String fen, List<Move> moves) {
        Board board = new Board();
        board.loadFromFen(fen);
        Board flippedBoard = flipHorizontalBoard(board);

        List<Move> flippedMoves = new ArrayList<>();
        for (Move move : moves) {
            flippedMoves.add(flipHorizontalMove(move));
        }

        return createSequenceFromBoard(flippedBoard, flippedMoves);
    }

    /**
     * Determines whether a move advances a pawn into an advanced rank or promotes it.
     */
    public static Boolean isAdvancedPawnMove(Move move, Board board) {
        if (move.getPromotion() != null && move.getPromotion() != Piece.NONE) return true;
        if (!isPawnMove(move, board)) return false;
        Piece piece = board.getPiece(move.getFrom());
        int rank = move.getTo().getRank().ordinal();
        return piece == Piece.WHITE_PAWN ? rank > 4 : rank < 3;
    }

    /**
     * Determines whether a move advances a pawn into a very advanced rank.
     */
    public static boolean isVeryAdvancedPawnMove(Move move, Board board) {
        if (!isAdvancedPawnMove(move, board)) return false;
        Piece piece = board.getPiece(move.getFrom());
        int rank = move.getTo().getRank().ordinal();
        return piece == Piece.WHITE_PAWN ? rank > 5 : rank < 2;
    }

    /**
     * Determines whether a move is made by a pawn.
     */
    public static boolean isPawnMove(Move move, Board board) {
        Piece piece = board.getPiece(move.getFrom());
        return piece.getPieceType() == PieceType.PAWN;
    }

    /**
     * Determines whether a move is made by a king.
     */
    @SuppressWarnings("BooleanMethodIsAlwaysInverted")
    public static boolean isKingMove(Move move, Board board) {
        Piece piece = board.getPiece(move.getFrom());
        return piece.getPieceType() == PieceType.KING;
    }

    /**
     * Determines whether a move is a castling move.
     */
    public static boolean isCastlingMove(Move move, Board board) {
        Piece piece = board.getPiece(move.getFrom());
        int fileDifference = Math.abs(move.getFrom().getFile().ordinal() - move.getTo().getFile().ordinal());
        return (piece.getPieceType() == PieceType.KING) && fileDifference > 1;
    }

    /**
     * Determines whether a move captures a piece, including en passant.
     */
    public static boolean isCaptureMove(Board board, Move move) {
        if (board.getPiece(move.getTo()) != Piece.NONE) {
            return true;
        }
        Piece moving = board.getPiece(move.getFrom());
        return moving != Piece.NONE
                && moving.getPieceType() == PieceType.PAWN
                && move.getFrom().getFile() != move.getTo().getFile()
                && board.getEnPassantTarget() == move.getTo()
                && board.getPiece(Square.values()[move.getFrom().getRank().ordinal()
                * 8 + move.getTo().getFile().ordinal()]) != Piece.NONE
                && board.getPiece(Square.values()[move.getFrom().getRank().ordinal()
                * 8 + move.getTo().getFile().ordinal()]).getPieceType() == PieceType.PAWN;
    }

    /**
     * Returns White's material advantage over Black.
     */
    public static int materialDifference(Board board) {
        int whiteMaterial = countMaterial(board, Side.WHITE);
        int blackMaterial = countMaterial(board, Side.BLACK);

        return whiteMaterial - blackMaterial;
    }

    /**
     * Returns the material advantage from the perspective of a side.
     */
    public static int materialDifferenceForSide(Board board, Side pov) {
        int povMaterial = countMaterial(board, pov);
        int opponentMaterial = countMaterial(board, pov.flip());
        return povMaterial - opponentMaterial;
    }

    /**
     * Returns the total material value of all pieces belonging to a side.
     */
    public static int countMaterial(Board board, Side side) {
        int total = 0;
        for (Square square : Square.values()) {
            Piece piece = board.getPiece(square);
            if (piece != Piece.NONE && piece.getPieceSide() == side) {
                total += getPieceValue(piece);
            }
        }
        return total;
    }

    /**
     * Returns opponent pieces located on squares attacked by a side.
     */
    public static List<Piece> attackedOpponentPieces(Board board, Side side) {
        List<Piece> attackedOpponentPieces = new java.util.ArrayList<>();
        List<Square> attackedOpponentSquares = attackedOpponentSquares(board, side);
        for (Square square : attackedOpponentSquares) {
            Piece piece = board.getPiece(square);
            if (piece != Piece.NONE && piece.getPieceSide() != side) {
                attackedOpponentPieces.add(piece);
            }
        }
        return attackedOpponentPieces;
    }

    /**
     * Returns squares occupied by pieces of the opponent and attacked by a side.
     */
    public static List<Square> attackedOpponentSquares(Board board, Side side) {
        Set<Square> attackedSquares = new java.util.HashSet<>();

        for (Square sq : Square.values()) {
            Piece piece = board.getPiece(sq);
            if (piece != Piece.NONE && piece.getPieceSide() == side) {
                for (Square targetSq : Square.values()) {
                    if (pieceAttacksSquare(board, sq, targetSq, piece)) {
                        attackedSquares.add(targetSq);
                    }
                }
            }
        }
        return new java.util.ArrayList<>(attackedSquares);
    }

    /**
     * Returns all squares attacked by the piece on a square.
     */
    public static List<Square> squareAttacks(Board board, Square square) {
        List<Square> attackedSquares = new java.util.ArrayList<>();
        Piece piece = board.getPiece(square);
        if (piece == Piece.NONE) return attackedSquares;

        for (Square targetSq : Square.values()) {
            if (pieceAttacksSquare(board, square, targetSq, piece)) {
                attackedSquares.add(targetSq);
            }
        }
        return attackedSquares;
    }

    /**
     * Returns opponent-occupied squares attacked by the piece on a square.
     */
    public static List<Square> opponentPiecesSquareAttacks(Board board, Square square) {
        List<Square> attackedSquares = new java.util.ArrayList<>();
        Piece piece = board.getPiece(square);
        if (piece == Piece.NONE) return attackedSquares;
        Side puzzleSide = piece.getPieceSide();

        for (Square targetSq : Square.values()) {
            if (pieceAttacksSquare(board, square, targetSq, piece)) {
                Piece target = board.getPiece(targetSq);
                if (target != Piece.NONE && puzzleSide != target.getPieceSide()) {
                    attackedSquares.add(targetSq);
                }
            }
        }
        return attackedSquares;
    }

    /**
     * Determines whether the piece on a square is defended by its side.
     */
    public static boolean isDefended(Board board, Square square) {
        Piece targetPiece = board.getPiece(square);
        if (targetPiece == Piece.NONE) return false;

        Side targetPieceSide = targetPiece.getPieceSide();
        Side opponentColor = targetPieceSide.flip();

        if (!getAttackers(board, square, targetPieceSide).isEmpty()) {
            return true;
        }

        for (Square attackerSq : getAttackers(board,  square, opponentColor)) {
            Piece attackerPiece = board.getPiece(attackerSq);

            if (RAY_PIECE_TYPES.contains(attackerPiece.getPieceType())) {
                Board tempBoard = board.clone();
                tempBoard.unsetPiece(attackerPiece, attackerSq);

                if (!getAttackers(tempBoard, square, targetPieceSide).isEmpty()) {
                    return true;
                }
            }
        }
        return false;
    }

    /**
     * Returns the squares of all pieces of a side attacking a target square.
     */
    public static List<Square> getAttackers(Board board, Square targetSquare, Side attackingSide) {
        List<Square> attackers = new java.util.ArrayList<>();

        for (Square sq : Square.values()) {
            Piece piece = board.getPiece(sq);
            if (piece != Piece.NONE && piece.getPieceSide() == attackingSide) { //TODO check if this is correct, maybe it should be the opposite side
                if (pieceAttacksSquare(board, sq, targetSquare, piece)) {
                    attackers.add(sq);
                }
            }
        }
        return attackers;
    }

    /**
     * Determines whether a piece attacks a target square on a board.
     */
    public static boolean pieceAttacksSquare(Board board, Square from, Square to, Piece piece) {
        if (from == to) return false;

        int rankDiff = to.getRank().ordinal() - from.getRank().ordinal();
        int fileDiff = to.getFile().ordinal() - from.getFile().ordinal();
        int absRankDiff = Math.abs(rankDiff);
        int absFileDiff = Math.abs(fileDiff);

        return switch (piece.getPieceType()) {
            case PAWN -> {
                if (absFileDiff == 1) {
                    if (piece.getPieceSide() == Side.WHITE && rankDiff == 1) yield true;
                    yield piece.getPieceSide() == Side.BLACK && rankDiff == -1;
                }
                yield false;
            }
            case KNIGHT -> (absRankDiff == 2 && absFileDiff == 1) || (absRankDiff == 1 && absFileDiff == 2);
            case KING -> absRankDiff <= 1 && absFileDiff <= 1;
            case ROOK ->
                    (from.getFile() == to.getFile() || from.getRank() == to.getRank()) && isPathClear(board, from, to);
            case BISHOP -> absRankDiff == absFileDiff && isPathClear(board, from, to);
            case QUEEN ->
                    (from.getFile() == to.getFile() || from.getRank() == to.getRank() || absRankDiff == absFileDiff) && isPathClear(board, from, to);
            default -> false;
        };
    }

    /**
     * Determines whether all intermediate squares between two squares are empty.
     */
    public static boolean isPathClear(Board board, Square from, Square to) {
        int rankStep = Integer.compare(to.getRank().ordinal(), from.getRank().ordinal());
        int fileStep = Integer.compare(to.getFile().ordinal(), from.getFile().ordinal());

        int currentRank = from.getRank().ordinal() + rankStep;
        int currentFile = from.getFile().ordinal() + fileStep;

        while (currentRank != to.getRank().ordinal() || currentFile != to.getFile().ordinal()) {
            int squareIndex = currentRank * 8 + currentFile;
            Square sq = Square.values()[squareIndex];

            if (board.getPiece(sq) != Piece.NONE) {
                return false;
            }

            currentRank += rankStep;
            currentFile += fileStep;
        }
        return true;
    }

    /**
     * Returns the attacking pieces for a target square and attacking side.
     */
    public static List<Piece> getAttackersPieces(Board board, Square square, Side targetPieceSide) {
        List<Square> attackerSquares = getAttackers(board, square, targetPieceSide);
        List<Piece> attackerPieces = new java.util.ArrayList<>();
        for (Square sq : attackerSquares) {
            Piece piece = board.getPiece(sq);
            if (piece != Piece.NONE) {
                attackerPieces.add(piece);
            }
        }
        return attackerPieces;
    }

    /**
     * Determines whether the piece on a move's destination square is undefended.
     */
    public static boolean isHanging(Board board, Move move) {
        return isHanging(board, move.getTo());
    }

    /**
     * Determines whether the piece on a square is undefended.
     */
    public static boolean isHanging(Board board, Square square) {
        Piece targetPiece = board.getPiece(square);
        if (targetPiece == Piece.NONE) return false;

        return !isDefended(board, square);
    }



    /**
     * Determines whether a moved piece can be captured by a lower-value piece.
     */
    public static boolean canBeTakenByLowerValuePiece(Board board, Move move) {
        return canBeTakenByLowerValuePiece(board, move.getTo());
    }

    /**
     * Determines whether a piece can be captured by a lower-value piece.
     */
    public static boolean canBeTakenByLowerValuePiece(Board board, Square square) {
        Piece targetPiece = board.getPiece(square);
        if (targetPiece == Piece.NONE) return false;

        Side targetPieceSide = targetPiece.getPieceSide();
        Side opponentColor = targetPieceSide.flip();

        List<Square> attackers = getAttackers(board, square, opponentColor);
        for (Square attackerSq : attackers) {
            Piece attackerPiece = board.getPiece(attackerSq);
            if (attackerPiece.getPieceType() != PieceType.KING
                    && getPieceValue(attackerPiece) < getPieceValue(targetPiece)) {
                return true;
            }
        }
        return false;
    }

    /**
     * Determines whether the piece on a move's destination is vulnerable to capture.
     */
    public static boolean isInBadSpot(Board board, Move move) {
        return isInBadSpot(board, move.getTo());
    }

    /**
     * Determines whether a piece is attacked and either hanging or vulnerable to a
     * lower-value capture.
     */
    public static boolean isInBadSpot(Board board, Square square) {
        Piece targetPiece = board.getPiece(square);
        if (targetPiece == Piece.NONE) return false;

        List<Square> attackers = getAttackers(board, square, targetPiece.getPieceSide().flip());
        return !attackers.isEmpty()
                && (isHanging(board, square) || canBeTakenByLowerValuePiece(board, square));
    }

    /**
     * Determines whether a piece is pinned to its king by a sliding opponent piece.
     */
    public static boolean isPinned(Board board, Square square) {
        Piece targetPiece = board.getPiece(square);
        if (targetPiece == Piece.NONE) return false;

        Side pieceSide = targetPiece.getPieceSide();
        Square kingSquare = getKingSquare(board, pieceSide);
        if (kingSquare == null) return false;

        Board withoutTarget = board.clone();
        withoutTarget.unsetPiece(targetPiece, square);
        for (Square attackerSquare : Square.values()) {
            Piece attacker = board.getPiece(attackerSquare);
            if (attacker != Piece.NONE
                    && RAY_PIECE_TYPES.contains(attacker.getPieceType())
                    && attacker.getPieceSide() == pieceSide.flip()
                    && getSquaresBetween(attackerSquare, kingSquare).contains(square)
                    && pieceAttacksSquare(withoutTarget, attackerSquare, kingSquare, attacker)) {
                return true;
            }
        }
        return false;
    }

    /**
     * Determines whether a non-king, non-pawn piece has no safe useful move.
     */
    public static boolean isTrapped(Board board, Square square){
        Piece targetPiece = board.getPiece(square);
        if (NOT_TRAPABLE_TYPES.contains(targetPiece.getPieceType())) return false;
        if (board.isKingAttacked() || isPinned(board, square)) return false;
        if (!isInBadSpot(board, square)) return false;
        for (Move move : board.legalMoves()) {
            if (move.getFrom() == square) {
                Board tempBoard = board.clone();
                tempBoard.doMove(move);
                if (isProfitableCaptureMove(board, move)) {
                    return false;
                }
                if (!isInBadSpot(tempBoard, move.getTo())) {
                    return false;
                }
            }
        }
        return true;
    }

    /**
     * Determines whether a capture wins material according to piece values.
     */
    public static boolean isProfitableCaptureMove(Board board, Move move) {
        return isCaptureMove(board, move)
                && board.getPiece(move.getTo()) != Piece.NONE
                && getPieceValue(board.getPiece(move.getTo())) >= getPieceValue(board.getPiece(move.getFrom()));
    }

    /**
     * Determines whether three squares lie on one rank, file, or diagonal.
     */
    public static boolean squaresAreCollinear(Square a, Square b, Square c) {
        int ax = a.getFile().ordinal();
        int ay = a.getRank().ordinal();
        int bx = b.getFile().ordinal();
        int by = b.getRank().ordinal();
        int cx = c.getFile().ordinal();
        int cy = c.getRank().ordinal();

        if (ax == bx && bx == cx) return true; // same file
        if (ay == by && by == cy) return true; // same rank
        if (ax - ay == bx - by && bx - by == cx - cy) return true; // same diagonal \
        return ax + ay == bx + by && bx + by == cx + cy; // same diagonal /
    }

    /**
     * Returns the squares strictly between two aligned squares.
     */
    public static Set<Square> getSquaresBetween(Square a, Square b) {
        Set<Square> between = new HashSet<>();
        if (a == b) return between;
        int rankStep = Integer.compare(b.getRank().ordinal(), a.getRank().ordinal());
        int fileStep = Integer.compare(b.getFile().ordinal(), a.getFile().ordinal());
        int rankDiff = Math.abs(b.getRank().ordinal() - a.getRank().ordinal());
        int fileDiff = Math.abs(b.getFile().ordinal() - a.getFile().ordinal());
        if (rankDiff != 0 && fileDiff != 0 && rankDiff != fileDiff) return between;

        int rank = a.getRank().ordinal() + rankStep;
        int file = a.getFile().ordinal() + fileStep;
        while (rank != b.getRank().ordinal() || file != b.getFile().ordinal()) {
            between.add(Square.values()[rank * 8 + file]);
            rank += rankStep;
            file += fileStep;
        }
        return between;
    }

    /**
     * Determines whether applying a move sequence results in checkmate.
     */
    public static boolean isMateMove(Board board, List<Move> sequence) {
        Board tempBoard = board.clone();
        doMovesTillEndOfMoveSequence(tempBoard, sequence);
        return tempBoard.isMated();
    }

    /**
     * Returns the square occupied by a side's king, or {@code null} if absent.
     */
    public static Square getKingSquare(Board board, Side side) {
        for (Square square : Square.values()) {
            Piece piece = board.getPiece(square);
            if (piece == Piece.WHITE_KING && side == Side.WHITE) {
                return square;
            } else if (piece == Piece.BLACK_KING && side == Side.BLACK) {
                return square;
            }
        }
        return null;
    }

    /**
     * Returns the squares occupied by pieces of a given type and side.
     */
    public static List<Square> getSquaresOfPiecesOfType(Board board, PieceType type, Side side) {
        List<Square> squares = new ArrayList<>();
        for (Square square : Square.values()) {
            Piece piece = board.getPiece(square);
            if (piece.getPieceType() == type && piece.getPieceSide() == side) {
                squares.add(square);
            }
        }
        return squares;
    }

    /**
     * Applies every move in a sequence to a board.
     */
    public static void doMovesTillEndOfMoveSequence(Board board, List<Move> sequence){
        for (Move move : sequence){
            board.doMove(move);
        }
    }

    /**
     * Applies every move except the last one in a sequence to a board.
     */
    public static void doMovesTillOneMoveBeforeEndOfMoveSequence(Board board, List<Move> sequence){
        for (int i = 0; i < sequence.size() - 1; i++){
            board.doMove(sequence.get(i));
        }
    }

    /**
     * Returns a copy of the board after the move at a sequence index.
     */
    public static Board boardAfterMove(PuzzleSequence puzzleSequence, int moveIndex) {
        Board board = puzzleSequence.boardStates().get(moveIndex).clone();
        board.doMove(puzzleSequence.moveSequence().get(moveIndex));
        return board;
    }

    /**
     * Returns the line of squares between a pinned piece, its king, and the pinning piece.
     */
    public static Set<Square> getPinRay(Board board, Square square) {
        Piece targetPiece = board.getPiece(square);
        if (targetPiece == Piece.NONE) return null;

        Side pieceSide = targetPiece.getPieceSide();
        Square kingSquare = getKingSquare(board, pieceSide);
        if (kingSquare == null) return null;

        Board withoutTarget = board.clone();
        withoutTarget.unsetPiece(targetPiece, square);

        for (Square attackerSquare : Square.values()) {
            Piece attacker = board.getPiece(attackerSquare);
            if (attacker != Piece.NONE
                    && RAY_PIECE_TYPES.contains(attacker.getPieceType())
                    && attacker.getPieceSide() == pieceSide.flip()
                    && getSquaresBetween(attackerSquare, kingSquare).contains(square)
                    && pieceAttacksSquare(withoutTarget, attackerSquare, kingSquare, attacker)) {

                Set<Square> ray = new HashSet<>();
                ray.add(kingSquare);
                ray.add(attackerSquare);
                ray.addAll(getSquaresBetween(kingSquare, attackerSquare));
                return ray;
            }
        }
        return null;
    }

    /**
     * Returns all pre-move boards and the final board produced by a puzzle sequence.
     */
    public static List<Board> getAllBoardsToCheck(PuzzleSequence puzzleSequence) {
        List<Board> boards = new ArrayList<>(puzzleSequence.boardStates());
        List<Move> moves = puzzleSequence.moveSequence();
        if (!moves.isEmpty() && !boards.isEmpty()) {
            int lastIndex = moves.size() - 1;
            if (lastIndex < boards.size()) {
                Board finalBoard = boards.get(lastIndex).clone();
                finalBoard.doMove(moves.get(lastIndex));
                boards.add(finalBoard);
            }
        }
        return boards;
    }

    /**
     * Determines whether a square is on the first or eighth rank.
     */
    public static boolean isBackRankSquare(Square square){
        return BACK_RANK.contains(square.getRank());
    }

    /**
     * Determines whether a square is on the a- or h-file.
     */
    public static boolean isSideFileSquare(Square square) { return SIDE_FILES.contains(square.getFile()); }

    /**
     * Determines whether a piece can move along ranks or files.
     */
    @SuppressWarnings("BooleanMethodIsAlwaysInverted")
    public static boolean isStraightMovingPiece(Piece piece){
        return piece != Piece.NONE && RAY_PIECE_TYPES.contains(piece.getPieceType());
    }

    /**
     * Determines whether a piece is a king, rook, or queen.
     */
    public static boolean isAttractionPiece(Piece piece){
        return ATTRACTION_PIECE_TYPES.contains(piece.getPieceType());
    }

    /**
     * Determines whether a piece type can attack along a ray.
     */
    public static boolean isRayPieceType(PieceType pieceType) {
        return RAY_PIECE_TYPES.contains(pieceType);
    }

    /**
     * Returns a copy of a board mirrored across its vertical centre.
     */
    public static Board flipHorizontalBoard(Board board){
        Board newBoard = board.clone();
        newBoard.clear();

        for (Square square : Square.values()) {
            Piece piece = board.getPiece(square);
            if (piece != Piece.NONE) {
                int file = square.getFile().ordinal();
                int rank = square.getRank().ordinal();

                int flippedFile = 7 - file;

                Square flippedSquare = Square.values()[rank * 8 + flippedFile];

                newBoard.setPiece(piece, flippedSquare);
            }
        }
        return newBoard;
    }

    /**
     * Converts a list of coordinate move strings into chess library move objects.
     */
    public static List<Move> getListOfMovesFromListOfStrings(List<String> moveStrings, String fen) {
        List<Move> moves = new ArrayList<>();
        for (String moveString : moveStrings) {
            moves.add(getMoveFromString(moveString, fen));
        }
        return moves;
    }

    /**
     * Reads the side to move from the active-color field of a FEN string.
     */
    public static Side getSideFromFen(String fen) {
        String[] parts = fen.split(" ");
        if (parts.length < 2) {
            throw new IllegalArgumentException("Invalid FEN string: " + fen);
        }
        return parts[1].equals("w") ? Side.WHITE : Side.BLACK;
    }

    /**
     * Parses a coordinate move string using the FEN side when promotion information is present.
     */
    public static Move getMoveFromString(String moveStr, String fen) {
        Move move;
        if (moveStr.length() < 5) {
            Square from = Square.fromValue(moveStr.substring(0, 2).toUpperCase());
            Square to = Square.fromValue(moveStr.substring(2, 4).toUpperCase());
            move = new Move(from, to);
        }
        else {
            Side sideToMove = ChessUtils.getSideFromFen(fen);
            move = new Move(moveStr, sideToMove);
        }
        return move;
    }

    /**
     * Returns the Chebyshev distance between two squares.
     */
    public static int squareDistance(Square a, Square b) {
        int fileDistance = Math.abs(a.getFile().ordinal() - b.getFile().ordinal());
        int rankDistance = Math.abs(a.getRank().ordinal() - b.getRank().ordinal());
        return Math.max(fileDistance, rankDistance);
    }

    /**
     * Returns the difference between two squares on the file axis.
     */
    public static int horizontalDistance(Square a, Square b) {
        return Math.abs(a.getFile().ordinal() - b.getFile().ordinal());
    }

    /**
     * Returns the difference between two squares on the rank axis.
     */
    public static int verticalDistance(Square a, Square b) {
        return Math.abs(a.getRank().ordinal() - b.getRank().ordinal());
    }
}