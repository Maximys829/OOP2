package main;

import java.util.List;
import java.util.Scanner;

/** Безопасный ввод: не бросает исключений, печатает причину и возвращает null/индикатор. */
public final class SafeInput {
    private SafeInput() {}

    /** Прочитать непустую строку. */
    public static String readLine(Scanner in, String prompt) {
        System.out.print(prompt);
        String s = in.nextLine();
        if (s == null || s.trim().isEmpty()) {
            System.out.println("[ошибка] пустой ввод, возврат в меню");
            return null;
        }
        return s.trim();
    }

    /** Прочитать int в диапазоне [min, max]. */
    public static Integer readInt(Scanner in, String prompt, int min, int max) {
        String s = readLine(in, prompt);
        if (s == null) return null;
        int v;
        try {
            v = Integer.parseInt(s);
        } catch (NumberFormatException e) {
            System.out.println("[ошибка] '" + s + "' не является числом, возврат в меню");
            return null;
        }
        if (v < min || v > max) {
            System.out.println("[ошибка] число " + v + " вне диапазона [" + min + ", " + max + "], возврат в меню");
            return null;
        }
        return v;
    }

    /** Выбор серии по индексу. */
    public static SeriesResult pickSeries(Scanner in, List<SeriesResult> all) {
        for (int i = 0; i < all.size(); i++) {
            System.out.printf("%2d) %s (%d игр)%n", i, all.get(i).seriesName(), all.get(i).games().size());
        }
        Integer idx = readInt(in, "series #: ", 0, all.size() - 1);
        if (idx == null) return null;
        return all.get(idx);
    }

    /** Выбор партии по id внутри серии (id может быть любым int — ищем через byIdOrNull). */
    public static GameResult pickGame(Scanner in, SeriesResult sr) {
        Integer id = readInt(in, "game id: ", Integer.MIN_VALUE, Integer.MAX_VALUE);
        if (id == null) return null;
        GameResult g = sr.byIdOrNull(id);
        if (g == null) {
            System.out.println("[ошибка] партии с id=" + id + " в серии нет, возврат в меню");
            return null;
        }
        return g;
    }
}