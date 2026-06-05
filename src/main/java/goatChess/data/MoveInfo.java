package goatChess.data;

public record MoveInfo(String move, Integer score) {
        @Override
        public String toString() {
            return move + " (" + (float)(score)  / 100 + ")"; // Podawane w centypionach, więc dzielimy na 100
        }
}
