package tests;

import Recordings.BotInfo;
import bots.HeuristicBotFactory;
import bots.RandomBotFactory;
import main.*;
import org.junit.jupiter.api.Test;
import java.io.IOException;
import static org.junit.jupiter.api.Assertions.*;

class SimulationAndGameIntegrationTest {

    @Test
    void singleHeuristicGameProducesConsistentResult() throws IOException {
        GameSetup setup = GameSetup.of(7, new HeuristicBotFactory());
        GameResult g = GameRunner.runOne(0, "test", setup, 42L);
        assertEquals(7, g.playerCount());
        assertEquals(7, g.bots().size());
        assertTrue(g.dayCnt() >= 1);
        assertTrue(g.goodWin() || g.aliveEvil() > 0);
    }

    @Test
    void gameResultHasBotsWithRolesAndLogs() throws IOException {
        GameSetup setup = GameSetup.of(6, new HeuristicBotFactory());
        GameResult g = GameRunner.runOne(5, "test", setup, 7L);
        for (BotInfo bi : g.bots()) {
            assertNotNull(bi.name());
            assertNotNull(bi.role());
            assertNotNull(bi.alignment());
        }
        assertNotNull(g.logOf(g.bots().get(0).name())); // пусть даже пустой список
    }
    @Test
    void seriesRunIsDeterministicBySeed() throws IOException {
        SeriesResult a = Simulation.runSeries("t",
                (n, sd) -> GameSetup.of(n, new RandomBotFactory()),
                200, 5, 9, 123L);
        SeriesResult b = Simulation.runSeries("t",
                (n, sd) -> GameSetup.of(n, new RandomBotFactory()),
                200, 5, 9, 123L);
        assertEquals(a.games().size(), b.games().size());
        for (int i = 0; i < a.games().size(); i++) {
            assertEquals(a.games().get(i).goodWin(), b.games().get(i).goodWin());
            assertEquals(a.games().get(i).dayCnt(), b.games().get(i).dayCnt());
        }
    }
}