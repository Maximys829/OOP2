package Recordings;

import java.util.Objects;

/**
 * Общий язык общения ботов.
 * Заявление — иммутабельное сообщение, которое бот кладёт "в стол".
 * Все боты читают один и тот же список и интерпретируют его по типам.
 */
public final class Statement {

    public enum Type {
        CLAIM_ROLE,        // "я — <роль>"
        CLAIM_ALIGNMENT,   // "игрок X — <alignment>" (результат проверки)
        ACCUSE,            // "игрок X подозрителен, потому что ..."
        DEFEND,            // "игрок X не виновен"
        NOMINATE,          // "номинирую X"
        VOTE_INTENT,       // "буду голосовать за X"
        KILL_INTENT,       // "ночью убью X" (обычно не раскрывается, но язык есть)
        CHECK_INTENT,      // "ночью проверю X"
        SAVE_INTENT,       // "ночью спасу X"
        BLOCK_INTENT,      // "ночью заблокирую X"
        PASS               // "пропускаю"
    }

    private final String author;      // имя автора
    private final Type type;
    private final String target;      // имя цели (может быть null)
    private final String payload;     // доп. данные: роль, alignment, причина
    private final int round;          // в каком раунде сделано

    public Statement(String author, Type type, String target, String payload, int round) {
        this.author = Objects.requireNonNull(author);
        this.type = Objects.requireNonNull(type);
        this.target = target;
        this.payload = payload;
        this.round = round;
    }

    public String getAuthor()  { return author; }
    public Type   getType()    { return type; }
    public String getTarget()  { return target; }
    public String getPayload() { return payload; }
    public int    getRound()   { return round; }

    /** Человекочитаемая форма — единый "язык" для логов и общения. */
    @Override
    public String toString() {
        switch (type) {
            case CLAIM_ROLE:      return author + ": я " + payload;
            case CLAIM_ALIGNMENT: return author + ": " + target + " — " + payload;
            case ACCUSE:          return author + ": подозреваю " + target + " (" + payload + ")";
            case DEFEND:          return author + ": " + target + " не виновен";
            case NOMINATE:        return author + ": номинирую " + target;
            case VOTE_INTENT:     return author + ": буду голосовать за " + target;
            case KILL_INTENT:     return author + ": ночью убью " + target;
            case CHECK_INTENT:    return author + ": ночью проверю " + target;
            case SAVE_INTENT:     return author + ": ночью спасу " + target;
            case BLOCK_INTENT:    return author + ": ночью заблокирую " + target;
            case PASS:            return author + ": пропускаю";
            default:              return author + ": ?";
        }
    }
}
