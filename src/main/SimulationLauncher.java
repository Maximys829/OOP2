package main;

import Recordings.SeriesConfig;
import Recordings.StatsStorage;
import bots.BotFactory;
import bots.HeuristicBotFactory;
import bots.MixedBotFactory;
import bots.RandomBotFactory;

import java.io.IOException;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

public final class SimulationLauncher {

    private SimulationLauncher() {}

    public static BotFactory factoryByName(String name) {
        return switch (name == null ? "" : name.toLowerCase()) {
            case "random"    -> new RandomBotFactory();
            case "heuristic" -> new HeuristicBotFactory();
            case "mixed"     -> new MixedBotFactory();
            default -> throw new IllegalArgumentException(
                    "неизвестная фабрика ботов: " + name);
        };
    }

    /** Запустить одну серию по конфигу. */
    public static SeriesResult runConfig(SeriesConfig cfg) throws IOException {
        BotFactory factory = factoryByName(cfg.botFactory());
        List<Integer> ns = cfg.resolvePlayerCounts();
        if (ns.isEmpty()) throw new IllegalArgumentException(
                "пустой список N для серии " + cfg.name());

        // распределяем games по N-ам детерминированно
        int total = cfg.games();
        List<GameResult> games = new ArrayList<>(total);
        for (int i = 0; i < total; i++) {
            int n = ns.get(i % ns.size());
            long seed = cfg.baseSeed() + i;
            GameSetup setup = GameSetup.of(n, factory);
            games.add(GameRunner.runOne(i, cfg.name(), setup, seed));
        }
        return new SeriesResult(cfg.name(), games);
    }

    /** Запустить несколько конфигов последовательно. */
    public static List<SeriesResult> runConfigs(List<SeriesConfig> configs)
            throws IOException {
        List<SeriesResult> out = new ArrayList<>();
        for (SeriesConfig c : configs) {
            out.add(runConfig(c));
        }
        return out;
    }

    /** Запустить все серии из json-файла. */
    public static List<SeriesResult> runFromJson(Path configPath)
            throws IOException {
        List<SeriesConfig> configs = StatsStorage.loadConfigs(configPath);
        return runConfigs(configs);
    }
}