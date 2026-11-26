package Recordings;

import Recordings.Statement;

import java.util.List;
import java.util.stream.Collectors;

public interface StatementBoard {
    /** Прочитать все заявления (только чтение). */
    List<Statement> readAll();

    /** Прочитать заявления текущего раунда. */
    List<Statement> readRound(int round);

    /** Заявления конкретного типа. */
    default List<Statement> readByType(Statement.Type type) {
        return readAll().stream().filter(s -> s.getType() == type).collect(Collectors.toList());
    }

    /** Заявления от конкретного автора. */
    default List<Statement> readByAuthor(String author) {
        return readAll().stream().filter(s -> s.getAuthor().equals(author)).collect(Collectors.toList());
    }
}