package goatChess.data;

public record MoveInfo(String move, String score) {
        @Override
        public String toString() {
            return move + " (" + Float.parseFloat(score)  / 100 + ")"; // Podawane w centypionach, więc dzielimy na 100
        }
}
