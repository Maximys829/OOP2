package main;

import Recordings.BotInfo;

import java.util.List;
import java.util.Map;

public record GameResult(
        int gameId,
        String seriesName,
        String botType,
        int playerCount,
        boolean goodWin,
        int dayCnt,
        int aliveGood,
        int aliveEvil,
        List<String> logLines,
        Map<String, List<String>> botLogs,
        List<BotInfo> bots,
        long seed

) {
    public String shortInfo() {
        return String.format("#%d %s n=%d winner=%s days=%d seed=%d",
                gameId, seriesName, playerCount,
                goodWin ? "GOOD" : "EVIL", dayCnt, seed);
    }

    public List<String> botNames() {
        return bots.stream().map(BotInfo::name).toList();
    }

    public BotInfo findBot(String name) {
        return bots.stream().filter(b -> b.name().equals(name)).findFirst().orElse(null);
    }

    public List<String> logOf(String botName) {
        return botLogs.getOrDefault(botName, List.of());
    }
}