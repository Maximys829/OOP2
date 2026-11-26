package bots;

import Recordings.GameStatementBoard;
import main.Player;
import main.PlayerGameStatus;
import main.PlayerWrapper;
import main.Role;

import java.util.ArrayList;
import java.util.List;

public class RandomBotFactory implements BotFactory {

    @Override
    public String typeName() { return "random"; }

    @Override
    public List<PlayerWrapper> createBots(int cnt, List<RoleSpec> roles,
                                          GameStatementBoard board, long seed) {
        List<PlayerWrapper> wrappers = new ArrayList<>();
        int idx = 0;
        for (RoleSpec spec : roles) {
            for (int i = 0; i < spec.count(); i++) {
                Role role = Role.parseRole(spec.role());
                // BotRandom принимает seed; используем idx, чтобы партии были воспроизводимы
                Player p = new BotRandom("Player", spec.role(),
                        role.getAlignment(), seed + idx);
                role.setPlayer(p);
                role.setPlayerGameStatus(new PlayerGameStatus(p));
                wrappers.add(new PlayerWrapper(p, role));
                idx++;
            }
        }
        return wrappers;
    }
}