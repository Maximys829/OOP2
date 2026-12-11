package tests;

import main.GameResult;
import main.SeriesResult;
import main.SeriesStats;
import org.junit.jupiter.api.Test;
import java.util.List;
import static org.junit.jupiter.api.Assertions.*;

class SeriesStatsTest {

    @Test
    void statsComputeAveragesAndRates() {
        SeriesResult sr = new SeriesResult("s", List.of(
                new GameResult(1, "s", "random", 5, true, 2, 2, 0, List.of(), java.util.Map.of(), List.of(), 1),
                new GameResult(2, "s", "random", 5, false, 4, 0, 2, List.of(), java.util.Map.of(), List.of(), 2),
                new GameResult(3, "s", "random", 9, true, 6, 3, 0, List.of(), java.util.Map.of(), List.of(), 3)
        ));
        SeriesStats st = sr.stats();
        assertEquals(3, st.total());
        assertEquals(2, st.goodWins());
        assertEquals(1, st.goodWins()-1);
        assertEquals(2.0 / 3, st.goodWinRate(), 1e-9);
        assertEquals(4.0, st.avgDays(), 1e-9);
        assertEquals((5 + 5 + 9) / 3.0, st.avgPlayers(), 1e-9);
        assertEquals(2L, st.totalByN().get(5));
        assertEquals(1L, st.totalByN().get(9));
    }

    @Test
    void emptySeriesDoesNotDivideByZero() {
        SeriesStats st = new SeriesResult("s", List.of()).stats();
        assertEquals(0, st.total());
        assertEquals(0.0, st.goodWinRate(), 1e-9);
        assertEquals(0.0, st.avgDays(), 1e-9);
    }
}