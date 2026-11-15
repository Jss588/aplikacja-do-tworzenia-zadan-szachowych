package goatChess.classification;

import com.github.bhlangonijr.chesslib.PieceType;
import goatChess.data.PuzzleSequence;
import goatChess.data.PuzzleType;

import java.util.List;

/**
 * Coordinates the individual motif detectors and appends the detected puzzle types.
 */
@SuppressWarnings("unused")
public final class PositionalMotifPuzzleClassifier {
    /**
     * Prevents instantiation because classification entry points are static.
     */
    private PositionalMotifPuzzleClassifier() {
    }

    /**
     * Runs all enabled motif detectors and appends every matching puzzle type.
     */
    public static void classifyPositionalMotifPuzzle(PuzzleSequence sequence, List<PuzzleType> types) {
        if (detects(sequence, TacticalMotifClassifier::isAttractionPuzzle)) types.add(PuzzleType.ATTRACTION);
        if (isDeflectionPuzzle(sequence)) types.add(PuzzleType.DEFLECTION);
        //if (isOverloadingPuzzle(sequence)) types.add(PuzzleType.OVERLOADING);
        if (isAdvancedPawnPuzzle(sequence)) types.add(PuzzleType.ADVANCED_PAWN);
        if (isDoubleCheckPuzzle(sequence)) types.add(PuzzleType.DOUBLE_CHECK);
        if (isQuietMovePuzzle(sequence)) types.add(PuzzleType.QUIET_MOVE);
        if (isDefensiveMovePuzzle(sequence) || isCheckEscapePuzzle(sequence)) types.add(PuzzleType.DEFENSIVE_MOVE);
        if (isSacrifice(sequence)) types.add(PuzzleType.SACRIFICE);
        if (isXRayPuzzle(sequence)) types.add(PuzzleType.X_RAY_ATTACK);
        if (isForkPuzzle(sequence)) types.add(PuzzleType.FORK);
        if (isHangingPiecePuzzle(sequence)) types.add(PuzzleType.HANGING_PIECE);
        if (isTrappedPiecePuzzle(sequence)) types.add(PuzzleType.TRAPPED_PIECE);
        if (isDiscoveredAttackPuzzle(sequence)) types.add(PuzzleType.DISCOVERED_ATTACK);
        if (isDiscoveredCheck(sequence)) types.add(PuzzleType.DISCOVERED_CHECK);
        if (isExposedKingPuzzle(sequence)) types.add(PuzzleType.EXPOSED_KING);
        if (isSkewerPuzzle(sequence)) types.add(PuzzleType.SKEWER);
        if (isCollinearPuzzle(sequence)) types.add(PuzzleType.COLLINEAR_MOVE);
        if (isSelfInterference(sequence) || isInterference(sequence)) types.add(PuzzleType.INTERFERENCE);
        //if (isIntermezzo(sequence)) types.add(PuzzleType.INTERMEZZO);
        if (isPinPreventsAttack(sequence) || isPinPreventsEscape(sequence)) types.add(PuzzleType.PIN);
        if (isAttackingF2F7(sequence)) types.add(PuzzleType.ATTACKING_F2_F7);
        if (isClearance(sequence)) types.add(PuzzleType.CLEARANCE);
        if (isEnPassant(sequence)) types.add(PuzzleType.EN_PASSANT);
        if (isCastling(sequence)) types.add(PuzzleType.CASTLING);
        if (isPromotion(sequence)) types.add(PuzzleType.PROMOTION);
        if (isUnderPromotion(sequence)) types.add(PuzzleType.UNDER_PROMOTION);
        if (isCapturingDefender(sequence)) types.add(PuzzleType.CAPTURING_DEFENDER);
        if (isPieceEndgame(sequence, PieceType.PAWN)) types.add(PuzzleType.PAWN_ENDGAME);
        else if (isPieceEndgame(sequence, PieceType.QUEEN)) types.add(PuzzleType.QUEEN_ENDGAME);
        else if (isPieceEndgame(sequence, PieceType.ROOK)) types.add(PuzzleType.ROOK_ENDGAME);
        else if (isPieceEndgame(sequence, PieceType.BISHOP)) types.add(PuzzleType.BISHOP_ENDGAME);
        else if (isPieceEndgame(sequence, PieceType.KNIGHT)) types.add(PuzzleType.KNIGHT_ENDGAME);
        else if (isQueenRookEndgame(sequence)) types.add(PuzzleType.QUEEN_ROOK_ENDGAME);
//        if (!types.contains(PuzzleType.BACK_RANK_MATE) && !types.contains(PuzzleType.FORK)) {
//             if (isKingsideAttack(sequence)) types.add(PuzzleType.KINGSIDE_ATTACK);
//             else if (isQueensideAttack(sequence)) types.add(PuzzleType.QUEENSIDE_ATTACK);
//        }
    }

    /**
     * Invokes a detector using the common motif detector interface.
     */
    private static boolean detects(PuzzleSequence sequence, MotifDetector detector) {
        return detector.detects(sequence);
    }

    /**
     * Invokes a detector using the common motif detector interface.
     * @param s the puzzle sequence to classify
     * @return true if the puzzle is of the specified type, false otherwise
     */
    public static boolean isAttractionPuzzle(PuzzleSequence s) { return TacticalMotifClassifier.isAttractionPuzzle(s); }
    public static boolean isDeflectionPuzzle(PuzzleSequence s) { return TacticalMotifClassifier.isDeflectionPuzzle(s); }
    public static boolean isOverloadingPuzzle(PuzzleSequence s) { return TacticalMotifClassifier.isOverloadingPuzzle(s); }
    public static boolean isSacrifice(PuzzleSequence s) { return TacticalMotifClassifier.isSacrifice(s); }
    public static boolean isForkPuzzle(PuzzleSequence s) { return TacticalMotifClassifier.isForkPuzzle(s); }
    public static boolean isHangingPiecePuzzle(PuzzleSequence s) { return TacticalMotifClassifier.isHangingPiecePuzzle(s); }
    public static boolean isTrappedPiecePuzzle(PuzzleSequence s) { return TacticalMotifClassifier.isTrappedPiecePuzzle(s); }
    public static boolean isCapturingDefender(PuzzleSequence s) { return TacticalMotifClassifier.isCapturingDefender(s); }

    public static boolean isDoubleCheckPuzzle(PuzzleSequence s) { return CheckAndAttackMotifClassifier.isDoubleCheckPuzzle(s); }
    public static boolean isDiscoveredAttackPuzzle(PuzzleSequence s) { return CheckAndAttackMotifClassifier.isDiscoveredAttackPuzzle(s); }
    public static boolean isDiscoveredCheck(PuzzleSequence s) { return CheckAndAttackMotifClassifier.isDiscoveredCheck(s); }
    public static boolean isExposedKingPuzzle(PuzzleSequence s) { return CheckAndAttackMotifClassifier.isExposedKingPuzzle(s); }
    public static boolean isSkewerPuzzle(PuzzleSequence s) { return CheckAndAttackMotifClassifier.isSkewerPuzzle(s); }
    public static boolean isPinPreventsAttack(PuzzleSequence s) { return CheckAndAttackMotifClassifier.isPinPreventsAttack(s); }
    public static boolean isPinPreventsEscape(PuzzleSequence s) { return CheckAndAttackMotifClassifier.isPinPreventsEscape(s); }
    public static boolean isAttackingF2F7(PuzzleSequence s) { return CheckAndAttackMotifClassifier.isAttackingF2F7(s); }
    public static boolean isKingsideAttack(PuzzleSequence s) { return CheckAndAttackMotifClassifier.isKingsideAttack(s); }
    public static boolean isQueensideAttack(PuzzleSequence s) { return CheckAndAttackMotifClassifier.isQueensideAttack(s); }

    public static boolean isAdvancedPawnPuzzle(PuzzleSequence s) { return MoveMotifClassifier.isAdvancedPawnPuzzle(s); }
    public static boolean isQuietMovePuzzle(PuzzleSequence s) { return MoveMotifClassifier.isQuietMovePuzzle(s); }
    public static boolean isDefensiveMovePuzzle(PuzzleSequence s) { return MoveMotifClassifier.isDefensiveMovePuzzle(s); }
    public static boolean isCheckEscapePuzzle(PuzzleSequence s) { return MoveMotifClassifier.isCheckEscapePuzzle(s); }
    public static boolean isXRayPuzzle(PuzzleSequence s) { return MoveMotifClassifier.isXRayPuzzle(s); }
    public static boolean isCollinearPuzzle(PuzzleSequence s) { return MoveMotifClassifier.isCollinearPuzzle(s); }
    public static boolean isSelfInterference(PuzzleSequence s) { return MoveMotifClassifier.isSelfInterference(s); }
    public static boolean isInterference(PuzzleSequence s) { return MoveMotifClassifier.isInterference(s); }
    public static boolean isIntermezzo(PuzzleSequence s) { return MoveMotifClassifier.isIntermezzo(s); }
    public static boolean isClearance(PuzzleSequence s) { return MoveMotifClassifier.isClearance(s); }

    public static boolean isEnPassant(PuzzleSequence s) { return SpecialMoveAndEndgameClassifier.isEnPassant(s); }
    public static boolean isCastling(PuzzleSequence s) { return SpecialMoveAndEndgameClassifier.isCastling(s); }
    public static boolean isPromotion(PuzzleSequence s) { return SpecialMoveAndEndgameClassifier.isPromotion(s); }
    public static boolean isUnderPromotion(PuzzleSequence s) { return SpecialMoveAndEndgameClassifier.isUnderPromotion(s); }
    public static boolean isPieceEndgame(PuzzleSequence s, PieceType t) { return SpecialMoveAndEndgameClassifier.isPieceEndgame(s, t); }
    public static boolean isQueenRookEndgame(PuzzleSequence s) { return SpecialMoveAndEndgameClassifier.isQueenRookEndgame(s); }
}
