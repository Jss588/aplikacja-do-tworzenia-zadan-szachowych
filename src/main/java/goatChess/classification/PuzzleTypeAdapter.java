package goatChess.classification;

import goatChess.data.PuzzleType;
import java.util.HashMap;
import java.util.Map;

/**
 * Translates dataset tag names into the corresponding puzzle type values.
 */
public class PuzzleTypeAdapter {
    private static final Map<String, PuzzleType> TAG_TO_PUZZLE_TYPE = new HashMap<>();

    static {
        TAG_TO_PUZZLE_TYPE.put("mate", PuzzleType.MATE);
        TAG_TO_PUZZLE_TYPE.put("mateIn1", PuzzleType.MATE_IN_1);
        TAG_TO_PUZZLE_TYPE.put("mateIn2", PuzzleType.MATE_IN_2);
        TAG_TO_PUZZLE_TYPE.put("mateIn3", PuzzleType.MATE_IN_3);
        TAG_TO_PUZZLE_TYPE.put("mateIn4", PuzzleType.MATE_IN_4);
        TAG_TO_PUZZLE_TYPE.put("mateIn5", PuzzleType.MATE_IN_5_OR_MORE);
        TAG_TO_PUZZLE_TYPE.put("smotheredMate", PuzzleType.SMOTHERED_MATE);
        TAG_TO_PUZZLE_TYPE.put("backRankMate", PuzzleType.BACK_RANK_MATE);
        TAG_TO_PUZZLE_TYPE.put("anastasiaMate", PuzzleType.ANASTASIA_MATE);
        TAG_TO_PUZZLE_TYPE.put("hookMate", PuzzleType.HOOK_MATE);
        TAG_TO_PUZZLE_TYPE.put("arabianMate", PuzzleType.ARABIAN_MATE);
        TAG_TO_PUZZLE_TYPE.put("bodenMate", PuzzleType.BODEN_MATE);
        TAG_TO_PUZZLE_TYPE.put("doubleBishopMate", PuzzleType.TWO_BISHOPS_MATE);
        TAG_TO_PUZZLE_TYPE.put("dovetailMate", PuzzleType.DOVE_TAIL_MATE);

        TAG_TO_PUZZLE_TYPE.put("crushing", PuzzleType.CRUSHING);
        TAG_TO_PUZZLE_TYPE.put("advantage", PuzzleType.ADVANTAGE);
        TAG_TO_PUZZLE_TYPE.put("equality", PuzzleType.EQUALITY);

        TAG_TO_PUZZLE_TYPE.put("attraction", PuzzleType.ATTRACTION);
        TAG_TO_PUZZLE_TYPE.put("deflection", PuzzleType.DEFLECTION);
        TAG_TO_PUZZLE_TYPE.put("overloading", PuzzleType.OVERLOADING);
        TAG_TO_PUZZLE_TYPE.put("advancedPawn", PuzzleType.ADVANCED_PAWN);
        TAG_TO_PUZZLE_TYPE.put("doubleCheck", PuzzleType.DOUBLE_CHECK);
        TAG_TO_PUZZLE_TYPE.put("quietMove", PuzzleType.QUIET_MOVE);
        TAG_TO_PUZZLE_TYPE.put("defensiveMove", PuzzleType.DEFENSIVE_MOVE);
        TAG_TO_PUZZLE_TYPE.put("sacrifice", PuzzleType.SACRIFICE);
        TAG_TO_PUZZLE_TYPE.put("xRayAttack", PuzzleType.X_RAY_ATTACK);
        TAG_TO_PUZZLE_TYPE.put("fork", PuzzleType.FORK);
        TAG_TO_PUZZLE_TYPE.put("hangingPiece", PuzzleType.HANGING_PIECE);
        TAG_TO_PUZZLE_TYPE.put("trappedPiece", PuzzleType.TRAPPED_PIECE);
        TAG_TO_PUZZLE_TYPE.put("discoveredAttack", PuzzleType.DISCOVERED_ATTACK);
        TAG_TO_PUZZLE_TYPE.put("discoveredCheck", PuzzleType.DISCOVERED_CHECK);
        TAG_TO_PUZZLE_TYPE.put("exposedKing", PuzzleType.EXPOSED_KING);
        TAG_TO_PUZZLE_TYPE.put("skewer", PuzzleType.SKEWER);
        TAG_TO_PUZZLE_TYPE.put("collinearMove", PuzzleType.COLLINEAR_MOVE);
        TAG_TO_PUZZLE_TYPE.put("interference", PuzzleType.INTERFERENCE);
        TAG_TO_PUZZLE_TYPE.put("intermezzo", PuzzleType.INTERMEZZO);
        TAG_TO_PUZZLE_TYPE.put("pin", PuzzleType.PIN);
        TAG_TO_PUZZLE_TYPE.put("attackingF2F7", PuzzleType.ATTACKING_F2_F7);
        TAG_TO_PUZZLE_TYPE.put("clearance", PuzzleType.CLEARANCE);
        TAG_TO_PUZZLE_TYPE.put("enPassant", PuzzleType.EN_PASSANT);
        TAG_TO_PUZZLE_TYPE.put("castling", PuzzleType.CASTLING);
        TAG_TO_PUZZLE_TYPE.put("promotion", PuzzleType.PROMOTION);
        TAG_TO_PUZZLE_TYPE.put("underPromotion", PuzzleType.UNDER_PROMOTION);
        TAG_TO_PUZZLE_TYPE.put("capturingDefender", PuzzleType.CAPTURING_DEFENDER);

        TAG_TO_PUZZLE_TYPE.put("pawnEndgame", PuzzleType.PAWN_ENDGAME);
        TAG_TO_PUZZLE_TYPE.put("queenEndgame", PuzzleType.QUEEN_ENDGAME);
        TAG_TO_PUZZLE_TYPE.put("rookEndgame", PuzzleType.ROOK_ENDGAME);
        TAG_TO_PUZZLE_TYPE.put("bishopEndgame", PuzzleType.BISHOP_ENDGAME);
        TAG_TO_PUZZLE_TYPE.put("knightEndgame", PuzzleType.KNIGHT_ENDGAME);
        TAG_TO_PUZZLE_TYPE.put("queenRookEndgame", PuzzleType.QUEEN_ROOK_ENDGAME);
        TAG_TO_PUZZLE_TYPE.put("endgame", PuzzleType.ENDGAME);
        TAG_TO_PUZZLE_TYPE.put("zugzwang", PuzzleType.ZUGZWANG);

        TAG_TO_PUZZLE_TYPE.put("balestraMate", PuzzleType.BALESTRA_MATE);
        TAG_TO_PUZZLE_TYPE.put("blindSwineMate", PuzzleType.BLIND_SWINE_MATE);
        TAG_TO_PUZZLE_TYPE.put("cornerMate", PuzzleType.CORNER_MATE);
        TAG_TO_PUZZLE_TYPE.put("epauletteMate", PuzzleType.EPAULETTE_MATE);
        TAG_TO_PUZZLE_TYPE.put("killBoxMate", PuzzleType.KILL_BOX_MATE);
        TAG_TO_PUZZLE_TYPE.put("morphysMate", PuzzleType.MORPHYS_MATE);
        TAG_TO_PUZZLE_TYPE.put("operaMate", PuzzleType.OPERA_MATE);
        TAG_TO_PUZZLE_TYPE.put("pillsburysMate", PuzzleType.PILLSBURYS_MATE);
        TAG_TO_PUZZLE_TYPE.put("swallowstailMate", PuzzleType.SWALLOWTAIL_MATE);
        TAG_TO_PUZZLE_TYPE.put("triangleMate", PuzzleType.TRIANGLE_MATE);
        TAG_TO_PUZZLE_TYPE.put("vukovicMate", PuzzleType.VUKOVIC_MATE);

        TAG_TO_PUZZLE_TYPE.put("kingsideAttack", PuzzleType.KINGSIDE_ATTACK);
        TAG_TO_PUZZLE_TYPE.put("queensideAttack", PuzzleType.QUEENSIDE_ATTACK);

        TAG_TO_PUZZLE_TYPE.put("oneMove", PuzzleType.ONE_MOVE);
        TAG_TO_PUZZLE_TYPE.put("short", PuzzleType.SHORT);
        TAG_TO_PUZZLE_TYPE.put("long", PuzzleType.LONG);
        TAG_TO_PUZZLE_TYPE.put("veryLong", PuzzleType.VERY_LONG);
    }

    /**
     * Looks up the puzzle type associated with a dataset tag, or returns null when unknown.
     */
    public static PuzzleType fromDatasetTag(String tag) {
        return TAG_TO_PUZZLE_TYPE.get(tag);
    }
}