package Recordings;

import main.SeriesResult;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

public final class StatsStorage {

    private StatsStorage() {}

    // ---------- SeriesResult ----------

    public static void saveSeries(Path path, SeriesResult series) throws IOException {
        JsonIO.write(path, series);
    }

    public static SeriesResult loadSeries(Path path) throws IOException {
        return JsonIO.read(path, SeriesResult.class);
    }

    // ---------- Серия конфигов + сохранённых серий ----------

    public record Bundle(List<SeriesConfig> configs,
                         List<SeriesResult> series) {}

    public static void saveBundle(Path path, Bundle bundle) throws IOException {
        JsonIO.write(path, bundle);
    }

    public static Bundle loadBundle(Path path) throws IOException {
        return JsonIO.read(path, Bundle.class);
    }

    // ---------- Конфиги ----------

    public static List<SeriesConfig> loadConfigs(Path path) throws IOException {
        // принимаем как массив SeriesConfig, так и Bundle
        String raw = Files.readString(path).trim();
        if (raw.startsWith("[")) {
            SeriesConfig[] arr = JsonIO.mapper()
                    .readValue(raw, SeriesConfig[].class);
            return List.of(arr);
        }
        Bundle b = JsonIO.read(path, Bundle.class);
        return b.configs() == null ? List.of() : b.configs();
    }
}