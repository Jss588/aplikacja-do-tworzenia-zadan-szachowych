package goatChess.data;

import lombok.Getter;

@Getter
public enum PuzzleType {
    MATE_IN_1("Mat w 1 ruchu", "Znajdź natychmiastowy mat."),
    MATE_IN_2("Mat w 2 ruchach", "Wymuś mata w dwóch posunięciach."),
    MATE_IN_3("Mat w 3 ruchach", "Głębsza kombinacja matowa."),
    BACK_RANK_MATE("Mat na ostatniej linii", "Wykorzystaj słabość obrony króla na krawędzi szachownicy."),
    SMOTHERED_MATE("Mat zduszony", "Matowanie skoczkiem króla otoczonego własnymi bierkami."),

    FORK("Widełki", "Jednoczesny atak jednej bierki na dwa cele."),
    PIN("Związanie", "Ograniczenie ruchu bierki, która zasłania ważniejszą figurę."),
    SKEWER("Szpila", "Atak na cenną figurę, która musi uciekać, odsłaniając słabszą bierkę za nią."),
    DISCOVERED_ATTACK("Atak z odsłony", "Ruch jedną bierką otwiera linię ataku dla innej figury."),

    DEFLECTION("Odciągnięcie", "Zmuszenie figury obronnej do opuszczenia kluczowego pola."),
    DESTRUCTION("Zniszczenie obrony", "Ofiara mająca na celu eliminację kluczowego obrońcy."),
    INTERFERENCE("Przesłona", "Wtrącenie bierki w celu przerwania linii obrony przeciwnika."),

    ENDGAME("Gra końcowa", "Zadania skupione wokół precyzji w końcówkach."),
    RANDOM("Losowe zadanie", "Miks różnych motywów taktycznych.");

    private final String displayName;
    private final String description;

    PuzzleType(String displayName, String description) {
        this.displayName = displayName;
        this.description = description;
    }

    @Override
    public String toString() {
        return displayName;
    }
}