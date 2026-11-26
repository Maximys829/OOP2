import java.io.IOException;

import bots.HeuristicBotFactory;
import bots.RandomBotFactory;
import main.*;

import java.io.IOException;
import java.util.*;


import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;

public class Main {

    public static void main(String[] args) {
        List<SeriesResult> allSeries;
        try {
            allSeries = runAll();
        } catch (IOException e) {
            System.out.println("[ошибка] не удалось запустить симуляцию: " + e.getMessage());
            return;
        }

        for (SeriesResult sr : allSeries) sr.stats().print();
        StatsReport.compareByBotType(allSeries);

        interactiveMenu(allSeries);
    }

    private static List<SeriesResult> runAll() throws IOException {
        final int SERIES_COUNT = 10;
        final int GAMES_PER_SERIES = 1000;
        final int MIN_N = 5, MAX_N = 14;
        List<SeriesResult> all = new ArrayList<>();
        long seed = 1_000_000L;
        for (int s = 0; s < SERIES_COUNT; s++) {
            all.add(Simulation.runSeries("random_5_14_s" + s,
                    (n, sd) -> GameSetup.of(n, new RandomBotFactory()),
                    GAMES_PER_SERIES, MIN_N, MAX_N, seed));
            seed += 1_000_000L;
        }
        for (int s = 0; s < SERIES_COUNT; s++) {
            all.add(Simulation.runSeries("heuristic_5_14_s" + s,
                    (n, sd) -> GameSetup.of(n, new HeuristicBotFactory()),
                    GAMES_PER_SERIES, MIN_N, MAX_N, seed));
            seed += 1_000_000L;
        }
        return all;
    }

    private static void interactiveMenu(List<SeriesResult> allSeries) {
        Scanner in = new Scanner(System.in);
        while (true) {
            System.out.println("""
                    
                    === Меню ===
                    1) Список серий
                    2) Статистика серии
                    3) Сортировать партии серии
                    4) Найти особенные партии
                    5) Список ботов в партии
                    6) Лог партии (общий)
                    7) Лог партии от лица бота
                    0) Выход""");
            String cmd = SafeInput.readLine(in, "> ");
            if (cmd == null) continue;

            try {
                switch (cmd) {
                    case "1" -> listSeries(allSeries);
                    case "2" -> {
                        SeriesResult sr = SafeInput.pickSeries(in, allSeries);
                        if (sr == null) break;
                        sr.stats().print();
                    }
                    case "3" -> {
                        SeriesResult sr = SafeInput.pickSeries(in, allSeries);
                        if (sr == null) break;
                        sortMenu(in, sr);
                    }
                    case "4" -> {
                        SeriesResult sr = SafeInput.pickSeries(in, allSeries);
                        if (sr == null) break;
                        filterMenu(in, sr);
                    }
                    case "5" -> {
                        SeriesResult sr = SafeInput.pickSeries(in, allSeries);
                        if (sr == null) break;
                        showBots(in, sr);
                    }
                    case "6" -> {
                        SeriesResult sr = SafeInput.pickSeries(in, allSeries);
                        if (sr == null) break;
                        showGameLog(in, sr);
                    }
                    case "7" -> {
                        SeriesResult sr = SafeInput.pickSeries(in, allSeries);
                        if (sr == null) break;
                        showBotLog(in, sr);
                    }
                    case "0" -> { return; }
                    default -> System.out.println("[ошибка] неизвестная команда '" + cmd + "', возврат в меню");
                }
            } catch (RuntimeException e) {
                // страховка от любых непредвиденных ситуаций во внутренних методах
                System.out.println("[ошибка] " + e.getClass().getSimpleName() + ": " + e.getMessage()
                        + ", возврат в меню");
            }
        }
    }

    private static void listSeries(List<SeriesResult> all) {
        if (all.isEmpty()) { System.out.println("[нет серий]"); return; }
        for (int i = 0; i < all.size(); i++) {
            System.out.printf("%2d) %s (%d игр)%n", i,
                    all.get(i).seriesName(), all.get(i).games().size());
        }
    }

    // ----- сортировки -----

    private static void sortMenu(Scanner in, SeriesResult sr) {
        System.out.println("""
                Параметр:
                  1) id
                  2) дни
                  3) число игроков
                  4) победитель
                  5) живых добрых
                  6) живых злых
                  7) seed
                Порядок: a) прямой b) обратный""");
        String p = SafeInput.readLine(in, "параметр: ");
        if (p == null) return;
        String o = SafeInput.readLine(in, "порядок (a/b): ");
        if (o == null) return;
        if (!o.equalsIgnoreCase("a") && !o.equalsIgnoreCase("b")) {
            System.out.println("[ошибка] порядок должен быть a или b, возврат в меню");
            return;
        }
        boolean desc = o.equalsIgnoreCase("b");

        var cmp = switch (p) {
            case "1" -> SortKeys.BY_ID;
            case "2" -> SortKeys.BY_DAYS;
            case "3" -> SortKeys.BY_PLAYERS;
            case "4" -> SortKeys.BY_WINNER;
            case "5" -> SortKeys.BY_ALIVE_GOOD;
            case "6" -> SortKeys.BY_ALIVE_EVIL;
            case "7" -> SortKeys.BY_SEED;
            default  -> null;
        };
        if (cmp == null) {
            System.out.println("[ошибка] неизвестный параметр '" + p + "', возврат в меню");
            return;
        }
        var sorted = desc ? sr.sortedByDesc(cmp) : sr.sortedBy(cmp);
        sorted.stream().limit(20).forEach(g -> System.out.println(g.shortInfo()));
        if (sorted.size() > 20) System.out.println("... (" + (sorted.size() - 20) + " ещё)");
    }

    // ----- поиск "особенных" -----

    private static void filterMenu(Scanner in, SeriesResult sr) {
        System.out.println("""
                Особенные:
                  1) очень долгие (days>10)
                  2) очень быстрые (days<2)
                  3) победа зла при n<=6
                  4) победа добра при n>=12
                  5) без смертей добра
                  6) без смертей зла""");
        String k = SafeInput.readLine(in, "вариант: ");
        if (k == null) return;
        var found = switch (k) {
            case "1" -> sr.filter(g -> g.dayCnt() > 10);
            case "2" -> sr.filter(g -> g.dayCnt() < 2);
            case "3" -> sr.filter(g -> !g.goodWin() && g.playerCount() <= 6);
            case "4" -> sr.filter(g -> g.goodWin() && g.playerCount() >= 12);
            case "5" -> sr.filter(g -> g.aliveGood() == 0);
            case "6" -> sr.filter(g -> g.aliveEvil() == 0);
            default  -> null;
        };
        if (found == null) {
            System.out.println("[ошибка] неизвестный вариант '" + k + "', возврат в меню");
            return;
        }
        System.out.println("найдено: " + found.size());
        found.stream().limit(20).forEach(g -> System.out.println(g.shortInfo()));
    }

    // ----- список ботов -----

    private static void showBots(Scanner in, SeriesResult sr) {
        GameResult g = SafeInput.pickGame(in, sr);
        if (g == null) return;
        System.out.println(g.shortInfo());
        System.out.println("боты в порядке стола:");
        for (int i = 0; i < g.botNames().size(); i++) {
            System.out.printf("  %2d) %s%n", i, g.botNames().get(i));
        }
    }

    // ----- общий лог -----

    private static void showGameLog(Scanner in, SeriesResult sr) {
        GameResult g = SafeInput.pickGame(in, sr);
        if (g == null) return;
        System.out.println(g.shortInfo());
        if (g.logLines().isEmpty()) {
            System.out.println("(лог пуст)");
        } else {
            g.logLines().forEach(System.out::println);
        }
    }

    // ----- лог от лица бота -----

    private static void showBotLog(Scanner in, SeriesResult sr) {
        GameResult g = SafeInput.pickGame(in, sr);
        if (g == null) return;
        System.out.println(g.shortInfo());
        System.out.println("боты:");
        for (String n : g.botNames()) System.out.println("  " + n +);
        Integer name = Integer.valueOf(Objects.requireNonNull(SafeInput.readLine(in, "номер бота: ")));
        if (name == null) return;
        if (g.botNames().get(name) == null) {
            System.out.println("[ошибка] в партии нет бота '" + name + "', возврат в меню");
            return;
        }
        List<String> lines = g.logOf(g.botNames().get(name));
        if (lines.isEmpty()) {
            System.out.println("(пусто — у бота нет отдельных записей)");
        } else {
            lines.forEach(System.out::println);
        }
    }
}