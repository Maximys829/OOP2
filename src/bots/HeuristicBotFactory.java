package bots;

import Recordings.GameStatementBoard;
import main.PlayerGameStatus;
import main.PlayerWrapper;
import main.Role;

import java.util.ArrayList;
import java.util.List;

public class HeuristicBotFactory implements BotFactory {

    @Override
    public String typeName() { return "heuristic"; }

    @Override
    public List<PlayerWrapper> createBots(int cnt, List<RoleSpec> roles,
                                          GameStatementBoard board, long seed) {
        List<PlayerWrapper> wrappers = new ArrayList<>();
        for (RoleSpec spec : roles) {
            for (int i = 0; i < spec.count(); i++) {
                Role role = Role.parseRole(spec.role());
                BotSimple p = new BotSimple("Player", spec.role(),
                        role.getAlignment(), board, board::publish, seed);
                role.setPlayer(p);
                role.setPlayerGameStatus(new PlayerGameStatus(p));
                wrappers.add(new PlayerWrapper(p, role));
            }
        }
        return wrappers;
    }
}