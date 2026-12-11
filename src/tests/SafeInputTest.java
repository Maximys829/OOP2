package tests;

import main.SafeInput;
import main.SeriesResult;
import org.junit.jupiter.api.Test;
import java.io.ByteArrayInputStream;
import java.util.List;
import java.util.Scanner;
import static org.junit.jupiter.api.Assertions.*;

class SafeInputTest {

    private Scanner sc(String data) {
        return new Scanner(new ByteArrayInputStream(data.getBytes()));
    }

    @Test
    void emptyLineReturnsNull() {
        assertNull(SafeInput.readLine(sc("\n"), ""));
    }

    @Test
    void nonNumberReturnsNull() {
        assertNull(SafeInput.readInt(sc("abc\n"), "", 0, 10));
    }

    @Test
    void outOfRangeReturnsNull() {
        assertNull(SafeInput.readInt(sc("99\n"), "", 0, 10));
    }

    @Test
    void validIntReturned() {
        assertEquals(5, SafeInput.readInt(sc("5\n"), "", 0, 10));
    }

    @Test
    void pickSeriesRejectsEmptyInput() {
        List<SeriesResult> all = List.of(new SeriesResult("a", List.of()));
        assertNull(SafeInput.pickSeries(sc("\n"), all));
    }
}