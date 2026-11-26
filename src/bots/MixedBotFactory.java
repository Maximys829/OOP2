package bots;

import Recordings.GameStatementBoard;
import main.PlayerGameStatus;
import main.PlayerWrapper;
import main.Role;

import java.util.ArrayList;
import java.util.List;


import java.util.ArrayList;
import java.util.List;

public class MixedBotFactory implements BotFactory {
    private final BotFactory random;
    private final BotFactory heuristic;

    public MixedBotFactory() {
        random = new RandomBotFactory();
        heuristic = new HeuristicBotFactory();
    }

    @Override
    public String typeName() { return "mixed"; }

    @Override
    public List<PlayerWrapper> createBots(int cnt, List<RoleSpec> roles,
                                          GameStatementBoard board, long seed) {
        // простейшее разделение: половина ролей рандом, половина — эвристика
        List<RoleSpec> a = new ArrayList<>();
        List<RoleSpec> b = new ArrayList<>();
        for (RoleSpec s : roles) {
            int half = s.count() / 2;
            if (half > 0) a.add(new RoleSpec(s.role(), half));
            if (s.count() - half > 0) b.add(new RoleSpec(s.role(), s.count() - half));
        }
        List<PlayerWrapper> out = new ArrayList<>();
        out.addAll(heuristic.createBots(cnt, a, board, seed));
        out.addAll(random.createBots(cnt, b, board, seed));
        return out;
    }
}