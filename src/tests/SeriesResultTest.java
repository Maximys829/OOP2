package tests;

import main.GameResult;
import main.SeriesResult;
import main.SortKeys;
import org.junit.jupiter.api.Test;
import java.util.List;
import java.util.Map;
import static org.junit.jupiter.api.Assertions.*;

class SeriesResultTest {

    private GameResult g(int id, int n, boolean good, int days) {
        return new GameResult(id, "s", "random", n, good, days,
                good ? 3 : 0, good ? 0 : 2,
                List.of(), Map.of(), List.of(), id);
    }

    @Test
    void byIdFindsGameAndThrowsForMissing() {
        SeriesResult sr = new SeriesResult("s", List.of(g(1, 5, true, 3), g(2, 7, false, 4)));
        assertEquals(2, sr.byId(2).gameId());
        assertThrows(java.util.NoSuchElementException.class, () -> sr.byId(99));
    }

    @Test
    void byIdOrNullReturnsNullForMissing() {
        SeriesResult sr = new SeriesResult("s", List.of(g(1, 5, true, 3)));
        assertNull(sr.byIdOrNull(42));
        assertNotNull(sr.byIdOrNull(1));
    }

    @Test
    void sortedByAndDescRespectOrder() {
        SeriesResult sr = new SeriesResult("s",
                List.of(g(1, 5, true, 3), g(2, 9, false, 7), g(3, 6, true, 2)));
        var byDays = sr.sortedBy(SortKeys.BY_DAYS);
        assertEquals(List.of(3, 1, 2), byDays.stream().map(GameResult::gameId).toList());
        var byDaysDesc = sr.sortedByDesc(SortKeys.BY_DAYS);
        assertEquals(List.of(2, 1, 3), byDaysDesc.stream().map(GameResult::gameId).toList());
    }

    @Test
    void filterReturnsSubset() {
        SeriesResult sr = new SeriesResult("s",
                List.of(g(1, 5, true, 3), g(2, 12, true, 4), g(3, 6, false, 9)));
        assertEquals(1, sr.filter(x -> x.dayCnt() > 5).size());
        assertEquals(2, sr.filter(GameResult::goodWin).size());
    }
}