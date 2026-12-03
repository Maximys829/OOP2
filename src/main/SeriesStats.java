package main;

import java.util.Map;

public record SeriesStats(
        String seriesName,
        long total,
        long goodWins,
        double goodWinRate,
        double avgDays,
        double avgPlayers,
        Map<Integer, Long> goodWinsByN,
        Map<Integer, Long> totalByN
) {
    public void print() {
        System.out.printf("=== %s ===%n", seriesName);
        System.out.printf("Games: %d, GOOD winrate: %.2f%%, Avg. days: %.2f%n",
                total, goodWinRate * 100, avgDays);
        System.out.println("By players:");
        totalByN.forEach((n, cnt) -> {
            long gw = goodWinsByN.getOrDefault(n, 0L);
            System.out.printf("  n=%2d: %4d games, GOOD=%.1f%%%n",
                    n, cnt,
                    cnt == 0 ? 0 : 100.0 * gw / cnt);
        });
    }
}
