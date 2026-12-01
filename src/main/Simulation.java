package main;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ThreadLocalRandom;
import java.util.stream.IntStream;
import java.util.stream.LongStream;

public final class Simulation {

    private Simulation() {}

    /**
     * Прогон серии: count партий, распределённых по диапазону playerCount [minN, maxN].
     * Использует parallelStream для скорости.
     */
    public static SeriesResult runSeries(String seriesName,
                                         GameSetupProvider setupProvider,
                                         int count,
                                         int minN, int maxN,
                                         long baseSeed) throws IOException {
        List<GameResult> games = IntStream.range(0, count)
                .parallel()
                .mapToObj(i -> {
                    // детерминированно выбираем n из [minN, maxN]
                    int n = minN + (i % (maxN - minN + 1));
                    long seed = baseSeed + i;
                    GameSetup setup = setupProvider.setup(n, seed);
                    try {
                        return GameRunner.runOne(i, seriesName, setup, seed);
                    } catch (IOException e) {
                        throw new RuntimeException(e);
                    }
                })
                .toList();   // для Java 16+; иначе .collect(Collectors.toList())
        return new SeriesResult(seriesName, games);
    }

    @FunctionalInterface
    public interface GameSetupProvider {
        GameSetup setup(int playerCount, long seed);
    }
}