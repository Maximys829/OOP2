package main;

public final class SortKeys {
    private SortKeys() {}

    public static final java.util.Comparator<GameResult> BY_ID =
            java.util.Comparator.comparingInt(GameResult::gameId);
    public static final java.util.Comparator<GameResult> BY_DAYS =
            java.util.Comparator.comparingInt(GameResult::dayCnt);
    public static final java.util.Comparator<GameResult> BY_PLAYERS =
            java.util.Comparator.comparingInt(GameResult::playerCount);
    public static final java.util.Comparator<GameResult> BY_WINNER =
            java.util.Comparator.comparing(GameResult::goodWin);
    public static final java.util.Comparator<GameResult> BY_ALIVE_GOOD =
            java.util.Comparator.comparingInt(GameResult::aliveGood);
    public static final java.util.Comparator<GameResult> BY_ALIVE_EVIL =
            java.util.Comparator.comparingInt(GameResult::aliveEvil);
    public static final java.util.Comparator<GameResult> BY_SEED =
            java.util.Comparator.comparingLong(GameResult::seed);
}