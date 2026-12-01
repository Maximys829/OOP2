package Recordings;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;

public final class GameStatementBoard implements StatementBoard {
    private final List<Statement> statements = new ArrayList<>();

    /** Вызывается движком, когда бот "кладёт заявление в стол". */
    public void publish(Statement s) {
        statements.add(s);
    }

    @Override
    public List<Statement> readAll() {
        return Collections.unmodifiableList(statements);
    }

    @Override
    public List<Statement> readRound(int round) {
        return statements.stream().filter(s -> s.getRound() == round).collect(Collectors.toList());
    }
}