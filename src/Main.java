import java.io.IOException;

import Recordings.BotInfo;
import Recordings.StatsStorage;
import bots.HeuristicBotFactory;
import bots.RandomBotFactory;
import main.*;

import java.util.*;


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
        final int SERIES_COUNT = 5;
        final int GAMES_PER_SERIES = 2000;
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
                    8) Сохранить серию в json
                    9) Загрузить серию из json
                    10) Запустить серии из json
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
                    case "8" -> {
                        SeriesResult sr = SafeInput.pickSeries(in, allSeries);
                        if (sr == null) break;
                        String path = SafeInput.readLine(in, "файл для сохранения: ");
                        if (path == null) break;
                        try {
                            StatsStorage.saveSeries(java.nio.file.Path.of(path), sr);
                            System.out.println("сохранено: " + path);
                        } catch (IOException e) {
                            System.out.println("[ошибка] не удалось сохранить: " + e.getMessage());
                        }
                    }
                    case "9" -> {
                        String path = SafeInput.readLine(in, "файл для загрузки: ");
                        if (path == null) break;
                        try {
                            SeriesResult sr = StatsStorage.loadSeries(java.nio.file.Path.of(path));
                            allSeries.add(sr);
                            System.out.println("загружено: " + sr.seriesName()
                                    + " (" + sr.games().size() + " партий)");
                        } catch (IOException e) {
                            System.out.println("[ошибка] не удалось загрузить: " + e.getMessage());
                        }
                    }
                    case "10" -> {
                        String path = SafeInput.readLine(in, "файл с конфигами серий: ");
                        if (path == null) break;
                        try {
                            var results = SimulationLauncher.runFromJson(java.nio.file.Path.of(path));
                            allSeries.addAll(results);
                            results.forEach(r -> r.stats().print());
                            System.out.println("запущено серий: " + results.size());
                        } catch (IOException | IllegalArgumentException e) {
                            System.out.println("[ошибка] запуск из json: " + e.getMessage());
                        }
                    }
                    case "0" -> { return; }
                    default -> System.out.println("[ошибка] неизвестная команда '" + cmd + "', возврат в меню");
                }
            } catch (RuntimeException e) {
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

    private static void filterMenu(Scanner in, SeriesResult sr) {
        System.out.println("""
                Особенные:
                  1) очень долгие (days>10)
                  2) очень быстрые (days<2)
                  3) победа зла при n<=6
                  4) победа добра при n>=12
                  5) все добрые мертвы
                  6) все злые мертвы""");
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

    private static void showBots(Scanner in, SeriesResult sr) {
        GameResult g = SafeInput.pickGame(in, sr);
        if (g == null) return;
        System.out.println(g.shortInfo());
        System.out.println("боты в порядке стола (имя, роль, alignment):");
        for (int i = 0; i < g.bots().size(); i++) {
            System.out.printf("  %2d) %s%n", i, g.bots().get(i));
        }
    }

    private static void showGameLog(Scanner in, SeriesResult sr) {
        GameResult g = SafeInput.pickGame(in, sr);
        if (g == null) return;
        System.out.println(g.shortInfo());
        System.out.println("состав партии:");
        g.bots().forEach(b -> System.out.println("  " + b));
        System.out.println("--- лог партии ---");
        if (g.logLines().isEmpty()) {
            System.out.println("(лог пуст)");
        } else {
            g.logLines().forEach(System.out::println);
        }
    }

    private static void showBotLog(Scanner in, SeriesResult sr) {
        GameResult g = SafeInput.pickGame(in, sr);
        if (g == null) return;
        System.out.println(g.shortInfo());
        System.out.println("боты (имя, роль, alignment):");
        for (BotInfo b : g.bots()) System.out.println("  " + b);

        Integer id = SafeInput.readInt(in, "номер бота: ", 0, g.playerCount());
        if(id == null){
            return;
        }
        BotInfo chosen = g.bots().get(id);

        System.out.printf("--- лог бота %s (%s, %s) ---%n",
                chosen.name(), chosen.role(), chosen.alignment());

        List<String> lines = g.logOf(chosen.name());
        if (lines.isEmpty()) {
            System.out.println("(пусто — у бота нет отдельных записей)");
        } else {
            lines.forEach(System.out::println);
        }
    }

}