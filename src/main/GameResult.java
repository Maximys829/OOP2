package main;

import java.util.List;
import java.util.Map;

public record GameResult(
        int gameId,               // порядковый номер прогона в серии
        String seriesName,        // имя серии (например, "random_5_14")
        String botType,           // "random"/"heuristic"/...
        int playerCount,
        boolean goodWin,
        int dayCnt,
        int aliveGood,
        int aliveEvil,
        List<String> logLines,    // лог партии (из GameLog)
        Map<String, List<String>> botLogs,   // имя бота -> его личный лог
        List<String> botNames,          // список ботов в порядке стола
        long seed

) {
    public String shortInfo() {
        return String.format("#%d %s n=%d winner=%s days=%d seed=%d",
                gameId, seriesName, playerCount,
                goodWin ? "GOOD" : "EVIL", dayCnt, seed);
    }
    public List<String> logOf(String botName) {
        return botLogs.getOrDefault(botName, List.of());
    }
}