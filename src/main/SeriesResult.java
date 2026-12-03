package main;

import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

public record SeriesResult(
        String seriesName,
        List<GameResult> games
) {
    /** Отсортированная копия по произвольному ключу. */
    public List<GameResult> sortedBy(Comparator<GameResult> cmp) {
        return games.stream().sorted(cmp).collect(Collectors.toList());
    }
    public List<GameResult> sortedByDesc(Comparator<GameResult> cmp) {
        return games.stream().sorted(cmp.reversed()).collect(Collectors.toList());
    }
    /** Поиск "особенных" партий (предикат). */
    public List<GameResult> filter(java.util.function.Predicate<GameResult> p) {
        return games.stream().filter(p).collect(Collectors.toList());
    }

    public GameResult byId(int gameId) {
        return games.stream().filter(g -> g.gameId() == gameId)
                .findFirst().orElseThrow();
    }

    /** Сводная статистика по серии. */
    public SeriesStats stats() {
        long total = games.size();
        long goodWins = games.stream().filter(GameResult::goodWin).count();
        long evilWins = total - goodWins;
        double avgDays = games.stream().mapToInt(GameResult::dayCnt).average().orElse(0);
        double avgPlayers = games.stream().mapToInt(GameResult::playerCount).average().orElse(0);

        Map<Integer, Long> goodWinsByN = games.stream()
                .filter(GameResult::goodWin)
                .collect(Collectors.groupingBy(GameResult::playerCount, Collectors.counting()));
        Map<Integer, Long> totalByN = games.stream()
                .collect(Collectors.groupingBy(GameResult::playerCount, Collectors.counting()));

        return new SeriesStats(seriesName, total, goodWins,
                total == 0 ? 0 : (double) goodWins / total,
                avgDays, avgPlayers, goodWinsByN, totalByN);
    }

    /** Группировка по числу игроков — удобно для отчёта. */
    public Map<Integer, List<GameResult>> groupByPlayerCount() {
        return games.stream().collect(Collectors.groupingBy(GameResult::playerCount));
    }
    public GameResult byIdOrNull(int gameId) {
        return games.stream().filter(g -> g.gameId() == gameId).findFirst().orElse(null);
    }

}

