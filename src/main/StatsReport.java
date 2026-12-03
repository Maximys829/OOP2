package main;

import java.util.ArrayList;
import java.util.List;

public final class StatsReport {

    public static void compareByBotType(List<SeriesResult> all) {
        var byType = new java.util.LinkedHashMap<String, List<GameResult>>();
        for (SeriesResult sr : all) {
            String type = sr.games().isEmpty() ? "?" : sr.games().get(0).botType();
            byType.computeIfAbsent(type, k -> new ArrayList<>()).addAll(sr.games());
        }
        System.out.println("=== Сравнение типов ботов ===");
        byType.forEach((type, games) -> {
            long total = games.size();
            long goodWins = games.stream().filter(GameResult::goodWin).count();
            double avgDays = games.stream().mapToInt(GameResult::dayCnt).average().orElse(0);
            System.out.printf("%-10s: games=%d, goodWinRate=%.2f%%, avgDays=%.2f%n",
                    type, total, total == 0 ? 0 : 100.0 * goodWins / total, avgDays);
        });
    }
}