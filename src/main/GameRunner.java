package main;

import Recordings.BotInfo;
import Recordings.GameStatementBoard;
import bots.BotRandom;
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

        for (int i = 0; i < wrappers.size(); i++) {
            wrappers.get(i).getPlayer().setName("Player_" + i);
        }
        for (PlayerWrapper pw : wrappers) {
            if (pw.getPlayer() instanceof BotSimple bp) {
                bp.initOpinions(wrappers.stream()
                        .map(w -> w.getPlayer().getName()).toList());
            }
        }

        Game game = new Game(wrappers);
        game.setSeed(seed);
        game.setSeriesName(seriesName);
        game.play();

        List<String> log = new ArrayList<>(game.getGameLog().getLines());

        List<BotInfo> bots = new ArrayList<>();
        for (PlayerWrapper pw : wrappers) {
            Player p = pw.getPlayer();
            bots.add(new BotInfo(p.getName(), p.getRole(), p.getAlignment()));
        }

        Map<String, List<String>> botLogs = new HashMap<>();
        for (BotInfo b : bots) {
            botLogs.put(b.name(), game.getGameLog().getLogForPlayer(b.name()));
        }

        return new GameResult(
                gameId, seriesName, setup.botFactory().typeName(),
                setup.playerCount(), game.isGoodWin(), game.getDayCnt(),
                game.aliveCounter() - game.aliveEvilCounter(),
                game.aliveEvilCounter(),
                log, botLogs, bots, seed
        );
    }
}