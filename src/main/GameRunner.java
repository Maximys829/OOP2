package main;

import Recordings.GameStatementBoard;
import bots.BotSimple;

import java.io.IOException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

public final class GameRunner {

    private GameRunner() {}

    /** Прогон одной партии по заданной конфигурации. */
    public static GameResult runOne(int gameId, String seriesName,
                                    GameSetup setup, long seed) throws IOException {
        GameStatementBoard board = new GameStatementBoard();

        List<PlayerWrapper> wrappers = setup.botFactory()
                .createBots(setup.playerCount(), setup.roles(), board, seed);

        // переименовываем в Player_0..N и инициализируем мнения ботов
        for (int i = 0; i < wrappers.size(); i++) {
            wrappers.get(i).getPlayer().setName("Player_" + i);
        }
        for (PlayerWrapper pw : wrappers) {
            if (pw.getPlayer() instanceof BotSimple bp) {
                bp.initOpinions(wrappers.stream()
                        .map(w -> w.getPlayer().getName())
                        .collect(Collectors.toList()));
            }
        }

        Game game = new Game(wrappers);
        game.setSeed(seed);
        game.setSeriesName(seriesName);
        game.play();

        // собираем результат
        List<String> log = new ArrayList<>(game.getGameLog().getLines());
        // список ботов в порядке стола
        List<String> botNames = wrappers.stream().map(w -> w.getPlayer().getName()).toList();
        Map<String, List<String>> botLogs = new HashMap<>();
        for (String name : botNames) {
            String prefix = name + ":";
            botLogs.put(name, log.stream()
                    .filter(l -> l.startsWith(prefix))
                    .map(l -> l.substring(prefix.length()).trim())
                    .toList());
        }

        return new GameResult(
                gameId, seriesName, setup.botFactory().typeName(),
                setup.playerCount(), game.isGoodWin(), game.getDayCnt(),
                game.aliveCounter() - game.aliveEvilCounter(),
                game.aliveEvilCounter(),
                log, botLogs, botNames, seed
        );
    }
}