package main;

import bots.BotFactory;

import java.util.HashMap;
import java.util.List;

public record GameSetup(
        int playerCount,
        List<BotFactory.RoleSpec> roles,
        BotFactory botFactory
) {
    private static HashMap<Integer, Integer> counterEvil = new HashMap<>();
    public static GameSetup of(int playerCount, BotFactory factory) {
        return new GameSetup(playerCount, defaultRoles(playerCount), factory);
    }

    public static List<BotFactory.RoleSpec> defaultRoles(int cnt) {
        counterEvil.put(5, 1);
        counterEvil.put(6, 1);
        counterEvil.put(7, 2);
        counterEvil.put(8, 2);
        counterEvil.put(9, 2);
        counterEvil.put(10, 3);
        counterEvil.put(11, 3);
        counterEvil.put(12, 3);
        counterEvil.put(13, 4);
        counterEvil.put(14, 4);
        int evilCount = counterEvil.get(cnt);
        int goodCount = cnt - evilCount - 1;

        int comissar = 1;
        int doctor = 1;
        int evil = Math.max(0, evilCount - 1);
        int good = cnt - 1 - comissar - doctor - evil;
        return List.of(
                new BotFactory.RoleSpec("Don", 1),
                new BotFactory.RoleSpec("Evil", evil),
                new BotFactory.RoleSpec("Comissar", comissar),
                new BotFactory.RoleSpec("Doctor", doctor),
                new BotFactory.RoleSpec("Good", good)
        );
    }
}