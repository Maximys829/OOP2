package Recordings;

import java.util.List;
import java.util.Map;

public record BotInfo(String name, String role, String alignment) {
    @Override
    public String toString() {
        return name + " (" + role + ", " + alignment + ")";
    }
}