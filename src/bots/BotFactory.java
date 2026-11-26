package bots;

import Recordings.GameStatementBoard;
import main.PlayerWrapper;

import java.util.List;

/** Фабрика ботов для партии. Возвращает обёртки (роль + бот). */
public interface BotFactory {

    /** Создать всех ботов партии по конфигу (cnt, роли, доска). */
    List<PlayerWrapper> createBots(int cnt, List<RoleSpec> roles,
                                   GameStatementBoard board,
                                   long seed);

    /** Имя типа ботов — для статистики. */
    String typeName();

    /** Простой DTO: сколько каких ролей. */
    record RoleSpec(String role, int count) {}
}