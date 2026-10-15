package goatChess.data;

import lombok.Getter;

import java.util.List;
import java.util.Random;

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

    ENDGAME("Gra końcowa", "Zadania skupione wokół precyzji w końcówkach."),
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

    @Override
    public String toString() {
        return displayName;
    }
}