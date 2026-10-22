package goatChess.classification;

import org.junit.jupiter.api.Test;

import java.io.IOException;

import static org.junit.jupiter.api.Assertions.*;

class ChessMotifTesterTest {

    @Test
    void testLoadData() {
        ChessMotifTester tester = new ChessMotifTester();
        try {
            tester.loadData();
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }
}