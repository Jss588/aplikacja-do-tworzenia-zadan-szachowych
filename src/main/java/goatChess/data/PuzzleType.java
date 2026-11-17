package goatChess.data;

import lombok.Getter;

import java.util.List;
import java.util.Random;

/**
 * Typ lub motyw taktyczny przypisywany zadaniu szachowemu.
 *
 * <p>Wartości tego enuma są dodawane przez klasyfikatory z pakietu
 * {@code goatChess.classification}, w szczególności przez
 * {@code PuzzleClassifier} i klasy wykrywające maty, motywy pozycyjne,
 * ruchy taktyczne oraz końcówki. {@code CsvParser} zapisuje je w plikach CSV
 * i odtwarza za pomocą {@code valueOf}, {@code PuzzleChoseDialog} filtruje
 * nimi zadania w interfejsie, a {@code ChessMotifTester} używa ich do
 * weryfikacji klasyfikacji. {@code RandomFenGenerator} korzysta z nich przy
 * tworzeniu metadanych losowych zadań.</p>
 */
@Getter
public enum PuzzleType {
    MATE("Mat", "Zadania skupione wokół matowania króla przeciwnika."),
    MATE_IN_1("Mat w 1 ruchu", "Znajdź natychmiastowy mat."),
    MATE_IN_2("Mat w 2 ruchach", "Wymuś mata w dwóch posunięciach."),
    MATE_IN_3("Mat w 3 ruchach", "Głębsza kombinacja matowa."),
    MATE_IN_4("Mat w 4 ruchach", "Zaawansowana kombinacja matowa."),
    MATE_IN_5_OR_MORE("Mat w 5 ruchach", "Bardzo złożona kombinacja matowa."),
    BACK_RANK_MATE("Mat na ostatniej linii", "Wykorzystaj słabość obrony króla na krawędzi szachownicy."),
    SMOTHERED_MATE("Mat zduszony", "Matowanie skoczkiem króla otoczonego własnymi bierkami."),
    SCHOLARS_MATE("Mat szewski", "Szybki mat wczesnej gry, często z udziałem hetmana i gońca."),
    ANASTASIA_MATE("Mat Anastazji", "Specyficzna kombinacja matowa z udziałem wieży i skoczka."),
    HOOK_MATE("Mat hakowy", "Matowanie króla przy pomocy wieży i pionka, często w narożniku szachownicy."),
    ARABIAN_MATE("Mat arabski", "Matowanie króla przy pomocy wieży i skoczka, często w narożniku szachownicy."),
    BODEN_MATE("Mat Boden'a", "Matowanie króla przy pomocy dwóch gońców, tworzących krzyżujące się linie ataku."),
    TWO_BISHOPS_MATE("Mat dwoma gońcami", "Matowanie króla przy pomocy dwóch gońców i króla."),
    DOVE_TAIL_MATE("Mat gołębi", "Matowanie króla przy pomocy wieży i gońca, często w narożniku szachownicy."),

    CRUSHING("Zmiażdżenie", "Zdominowanie przeciwnika poprzez przewagę materialną lub pozycyjną."),
    ADVANTAGE("Przewaga", "Wykorzystanie lepszej pozycji lub materiału do osiągnięcia zwycięstwa."),
    EQUALITY("Równowaga", "Zadania skupione wokół utrzymania lub odzyskania równowagi w grze."),

    DEFLECTION("Odciągnięcie", "Zmuszenie figury obronnej do opuszczenia kluczowego pola."),
    ATTRACTION("Przyciągnięcie", "Zmuszenie figury przeciwnika do ruchu w celu odsłonięcia ataku."),
    OVERLOADING("Przeciążenie", "Wykorzystanie przeciążenia figur przeciwnika, aby zdobyć przewagę."),
    DEFENSIVE_MOVE("Ruch obronny", "Zadania skupione wokół obrony przed groźbami przeciwnika."),
    FORK("Widełki", "Jednoczesny atak jednej bierki na dwa cele."),
    PIN("Związanie", "Ograniczenie ruchu bierki, która zasłania ważniejszą figurę."),
    SKEWER("Szpila", "Atak na cenną figurę, która musi uciekać, odsłaniając słabszą bierkę za nią."),
    DISCOVERED_ATTACK("Atak z odsłony", "Ruch jedną bierką otwiera linię ataku dla innej figury."),
    DISCOVERED_CHECK("Szach z odsłony", "Ruch jedną bierką odsłania szacha innej figury."),

    ADVANCED_PAWN("Zaawansowany pion", "Zadania skupione wokół wykorzystania zaawansowanych pionów."),
    DOUBLE_CHECK("Podwójny szach", "Zadania skupione wokół podwójnego szacha, często z udziałem wieży i hetmana."),
    QUIET_MOVE("Cichy ruch", "Zadania skupione wokół subtelnych ruchów, które nie są oczywiste."),
    SACRIFICE("Poświęcenie", "Zadania skupione wokół poświęcania figur w celu uzyskania przewagi."),
    X_RAY_ATTACK("Atak rentgenowski", "Zadania skupione wokół ataków, które przechodzą przez bierki przeciwnika."),
    HANGING_PIECE("Wisząca bierka", "Zadania skupione wokół atakowania niechronionych bierek przeciwnika."),
    TRAPPED_PIECE("Uwięziona bierka", "Zadania skupione wokół atakowania bierek przeciwnika, które nie mogą się ruszyć."),
    EXPOSED_KING("Odsłonięty król", "Zadania skupione wokół atakowania króla przeciwnika, który jest odsłonięty."),
    COLLINEAR_MOVE("Ruchy kolinearne", "Zadania skupione wokół ruchów, które tworzą linię ataku lub obrony."),
    INTERFERENCE("Przeszkadzanie", "Zadania skupione wokół blokowania linii ataku przeciwnika."),
    INTERMEZZO("Intermezzo", "Zadania skupione wokół wstrzyknięcia nieoczekiwanego ruchu w trakcie rozgrywki."),
    ATTACKING_F2_F7("Atak na f2/f7", "Zadania skupione wokół atakowania słabych punktów w pozycji przeciwnika."),
    CLEARANCE("Czyszczenie", "Zadania skupione wokół usuwania bierek przeciwnika z kluczowych pól."),
    EN_PASSANT("Bicie w przelocie", "Zadania skupione wokół reguły bicia w przelocie."),
    CASTLING("Roszada", "Zadania skupione wokół roszady i jej konsekwencji w grze."),
    PROMOTION("Promocja", "Zadania skupione wokół promocji pionka do figury wyższej wartości."),
    UNDER_PROMOTION("Podpromocja", "Zadania skupione wokół promocji pionka do figury niższej wartości niż hetman."),
    CAPTURING_DEFENDER("Atak na obrońcę", "Zadania skupione wokół atakowania bierek przeciwnika, które są obrońcami."),

    PAWN_ENDGAME("Końcówka pionowa", "Zadania skupione wokół końcówek z udziałem pionów."),
    ROOK_ENDGAME("Końcówka wieżowa", "Zadania skupione wokół końcówek z udziałem wież."),
    BISHOP_ENDGAME("Końcówka gońcowa", "Zadania skupione wokół końcówek z udziałem gońców."),
    KNIGHT_ENDGAME("Końcówka skoczkowa", "Zadania skupione wokół końcówek z udziałem skoczków."),
    QUEEN_ENDGAME("Końcówka hetmańska", "Zadania skupione wokół końcówek z udziałem hetmanów."),
    QUEEN_ROOK_ENDGAME("Końcówka hetmańsko-wieżowa", "Zadania skupione wokół końcówek z udziałem hetmanów i wież."),
    ENDGAME("Gra końcowa", "Zadania rozgrywane w fazie końcowej partii."),
    ZUGZWANG("Zugzwang", "Pozycja, w której obowiązek wykonania ruchu pogarsza pozycję."),

    BALESTRA_MATE("Mat Balestry", "Specyficzny wzorzec matowy."),
    BLIND_SWINE_MATE("Mat ślepej świni", "Mat wykonywany przez współpracujące wieże na siódmej linii."),
    CORNER_MATE("Mat narożny", "Matowanie króla uwięzionego w narożniku."),
    EPAULETTE_MATE("Mat epoletowy", "Mat, w którym własne bierki króla ograniczają jego ucieczkę."),
    KILL_BOX_MATE("Mat w pudełku", "Mat z królem zamkniętym w ograniczonym obszarze."),
    MORPHYS_MATE("Mat Morphy'ego", "Klasyczny wzorzec matowy przypisywany Morphy'emu."),
    OPERA_MATE("Mat operowy", "Klasyczny mat operowy."),
    PILLSBURYS_MATE("Mat Pillsbury'ego", "Klasyczny wzorzec matowy Pillsbury'ego."),
    SWALLOWTAIL_MATE("Mat jaskółczy ogon", "Mat z charakterystycznym ograniczeniem pól ucieczki."),
    TRIANGLE_MATE("Mat trójkątny", "Mat z trzema ograniczeniami wokół króla."),
    VUKOVIC_MATE("Mat Vukovicia", "Specyficzny wzorzec matowy Vukovicia."),

    KINGSIDE_ATTACK("Atak na skrzydle królewskim", "Zadania skupione wokół ataku na pozycję króla przeciwnika."),
    QUEENSIDE_ATTACK("Atak na skrzydle hetmańskim", "Zadania skupione wokół ataku na pozycję hetmana przeciwnika."),

    ONE_MOVE("Jednoruchowe", "Zadania rozwiązujące się w jednym ruchu."),
    SHORT("Krótkie", "Zadania rozwiązujące się w krótkiej kombinacji."),
    LONG("Długie", "Zadania wymagające dłuższej kombinacji."),
    VERY_LONG("Bardzo długie", "Zadania wymagające bardzo długiej kombinacji."),

    RANDOM("Losowe zadanie", "Miks różnych motywów taktycznych.");

    private final String displayName;
    private final String description;

    private static final List<PuzzleType> VALUES = List.of(values());
    private static final int SIZE = VALUES.size();
    private static final Random random = new Random();

    PuzzleType(String displayName, String description) {
        this.displayName = displayName;
        this.description = description;
    }

    public static PuzzleType randomPuzzleType()  {
        return VALUES.get(random.nextInt(SIZE));
    }

    public static List<PuzzleType> getAllPuzzleTypes() {
        return VALUES;
    }

    @Override
    public String toString() {
        return displayName;
    }
}