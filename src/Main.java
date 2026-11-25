import java.io.IOException;

import bots.HeuristicBotFactory;
import bots.RandomBotFactory;
import main.*;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;

public class Main {

    public static void main(String[] args) throws IOException {
        final int SERIES_COUNT = 5;        // 10 серий
        final int GAMES_PER_SERIES = 2000;  // по 1000 партий
        final int MIN_N = 5, MAX_N = 14;

        List<SeriesResult> allSeries = new ArrayList<>();
        long seed = 1_000_000L;

        // 10 серий по 1000 партий только с рандомными ботами
        for (int s = 0; s < SERIES_COUNT; s++) {
            String name = "random_5_14_s" + s;
            allSeries.add(Simulation.runSeries(
                    name,
                    (n, sd) -> GameSetup.of(n, new RandomBotFactory()),
                    GAMES_PER_SERIES, MIN_N, MAX_N, seed));
            seed += 1_000_000L;
        }

        // 10 серий по 1000 партий только с эвристическими ботами
        for (int s = 0; s < SERIES_COUNT; s++) {
            String name = "heuristic_5_14_s" + s;
            allSeries.add(Simulation.runSeries(
                    name,
                    (n, sd) -> GameSetup.of(n, new HeuristicBotFactory()),
                    GAMES_PER_SERIES, MIN_N, MAX_N, seed));
            seed += 1_000_000L;
        }

        // Печатаем сводку по всем сериям
        for (SeriesResult sr : allSeries) {
            sr.stats().print();
            System.out.println();
        }
        StatsReport.compareByBotType(allSeries);
        // Интерактивное меню: просмотр логов и сортировка
        interactiveMenu(allSeries);

    }

    /** Меню: выбор серии, просмотр партии, сортировки, поиск "особенных". */
    private static void interactiveMenu(List<SeriesResult> allSeries) {
        Scanner in = new Scanner(System.in);
        while (true) {
            System.out.println("\n=== Меню ===");
            System.out.println("1) Показать серии");
            System.out.println("2) Показать лог партии по номеру");
            System.out.println("3) Сортировать партии серии");
            System.out.println("4) Найти особенные партии");
            System.out.println("0) Выход");
            System.out.print("> ");
            String cmd = in.nextLine().trim();
            switch (cmd) {
                case "1" -> {
                    for (int i = 0; i < allSeries.size(); i++) {
                        System.out.printf("%2d) %s%n", i, allSeries.get(i).seriesName());
                    }
                }
                case "2" -> {
                    SeriesResult sr = pickSeries(in, allSeries);
                    System.out.print("game id: ");
                    int id = Integer.parseInt(in.nextLine().trim());
                    GameResult g = sr.byId(id);
                    System.out.println(g.shortInfo());
                    g.logLines().forEach(System.out::println);
                }
                case "3" -> {
                    SeriesResult sr = pickSeries(in, allSeries);
                    System.out.println("Сортировать по: 1) дням 2) числу игроков 3) победителю 4) id");
                    String key = in.nextLine().trim();
                    var sorted = switch (key) {
                        case "1" -> sr.sortedBy(java.util.Comparator.comparingInt(GameResult::dayCnt));
                        case "2" -> sr.sortedBy(java.util.Comparator.comparingInt(GameResult::playerCount));
                        case "3" -> sr.sortedBy(java.util.Comparator.comparing(GameResult::goodWin));
                        default  -> sr.sortedBy(java.util.Comparator.comparingInt(GameResult::gameId));
                    };
                    sorted.stream().limit(20).forEach(g -> System.out.println(g.shortInfo()));
                    if (sorted.size() > 20) System.out.println("... (" + (sorted.size() - 20) + " more)");
                }
                case "4" -> {
                    SeriesResult sr = pickSeries(in, allSeries);
                    System.out.println("Особенные: 1) очень долгие (days>10) 2) очень быстрые (days<2) "
                            + "3) победа зла при n<=6 4) победа добра при n>=12");
                    String k = in.nextLine().trim();
                    var found = switch (k) {
                        case "1" -> sr.filter(g -> g.dayCnt() > 10);
                        case "2" -> sr.filter(g -> g.dayCnt() < 2);
                        case "3" -> sr.filter(g -> !g.goodWin() && g.playerCount() <= 6);
                        case "4" -> sr.filter(g -> g.goodWin() && g.playerCount() >= 12);
                        default  -> List.<GameResult>of();
                    };
                    System.out.println("Найдено: " + found.size());
                    found.stream().limit(20).forEach(g -> System.out.println(g.shortInfo()));
                }
                case "0" -> { return; }
                default -> System.out.println("?");
            }
        }
    }

    private static SeriesResult pickSeries(Scanner in, List<SeriesResult> all) {
        for (int i = 0; i < all.size(); i++) {
            System.out.printf("%2d) %s%n", i, all.get(i).seriesName());
        }
        System.out.print("series #: ");
        return all.get(Integer.parseInt(in.nextLine().trim()));
    }
}