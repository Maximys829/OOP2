package Recordings;

import java.util.List;

/** Описание серии, загружаемое из JSON. */
public record SeriesConfig(
        String name,
        String botFactory,
        int games,
        int minPlayers,
        int maxPlayers,
        long baseSeed,
        List<Integer> playerCounts
) {
    /** Нормализация: если задан playerCounts — берём из него, иначе min..max. */
    public List<Integer> resolvePlayerCounts() {
        if (playerCounts != null && !playerCounts.isEmpty()) {
            return playerCounts;
        }
        int lo = Math.max(1, minPlayers);
        int hi = Math.max(lo, maxPlayers);
        java.util.ArrayList<Integer> out = new java.util.ArrayList<>();
        for (int n = lo; n <= hi; n++) out.add(n);
        return out;
    }
}