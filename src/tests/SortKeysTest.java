package tests;

import main.GameResult;
import main.SortKeys;
import org.junit.jupiter.api.Test;
import java.util.List;
import java.util.Map;
import static org.junit.jupiter.api.Assertions.*;

class SortKeysTest {

    private GameResult g(int id, int n, int days, boolean good, int ag, int ae) {
        return new GameResult(id, "s", "random", n, good, days, ag, ae,
                List.of(), Map.of(), List.of(), id);
    }

    @Test
    void eachComparatorOrdersAsExpected() {
        var a = g(1, 5, 3, true, 4, 0);
        var b = g(2, 9, 2, false, 1, 3);

        assertTrue(SortKeys.BY_ID.compare(a, b) < 0);
        assertTrue(SortKeys.BY_DAYS.compare(a, b) > 0);
        assertTrue(SortKeys.BY_PLAYERS.compare(a, b) < 0);
        assertTrue(SortKeys.BY_ALIVE_GOOD.compare(a, b) > 0);
        assertTrue(SortKeys.BY_ALIVE_EVIL.compare(a, b) < 0);
        assertTrue(SortKeys.BY_SEED.compare(a, b) < 0);
    }
}