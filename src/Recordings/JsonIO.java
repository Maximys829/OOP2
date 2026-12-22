package Recordings;

import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.fasterxml.jackson.datatype.jdk8.Jdk8Module;
import com.fasterxml.jackson.module.paramnames.ParameterNamesModule;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

public final class JsonIO {

    private static final ObjectMapper MAPPER = new ObjectMapper()
            .registerModule(new Jdk8Module())
            .registerModule(new ParameterNamesModule())
            .configure(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES, false)
            .enable(SerializationFeature.INDENT_OUTPUT);

    private JsonIO() {}

    public static ObjectMapper mapper() { return MAPPER; }

    public static <T> T read(Path path, Class<T> type) throws IOException {
        return MAPPER.readValue(Files.newBufferedReader(path), type);
    }

    public static <T> T read(String json, Class<T> type) throws IOException {
        return MAPPER.readValue(json, type);
    }

    public static void write(Path path, Object value) throws IOException {
        if (path.getParent() != null) Files.createDirectories(path.getParent());
        MAPPER.writeValue(path.toFile(), value);
    }

    public static String writeToString(Object value) throws IOException {
        return MAPPER.writeValueAsString(value);
    }
}