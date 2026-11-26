package bots;

import Recordings.Statement;
import Recordings.StatementBoard;
import Recordings.Status;
import main.Player;

import java.util.*;

public class BotSimple extends Player {

    /** Подозрения по каждому игроку: имя -> Status. */
    private final Map<String, Status> opinions = new HashMap<>();

    /** Ссылка на доску заявлений (только интерфейс!). */
    private final StatementBoard board;

    /** Как бот публикует заявления — делегируется движку. */
    private final StatementPublisher publisher;

    private int currentRound = 0;
    private final BotStrategy strategy;
    private String choice;
    private int lastNightDeaths = 0;                // сколько умерло прошлой ночью
    private final Map<String, String> knownAlignments = new HashMap<>(); // кого проверил -> alignment
    private Random rand;
    public String getChoice() {
        return choice;
    }
    public void setAliveSnapshot(List<String> alive) {
        for (Status s : opinions.values()) {
            if(alive.contains(s.getName())) {
                s.setAlive(true);
            } else {
                s.setAlive(false);
            }
        }
    }
    public String getRoleUsedInfo(){
        return roleUsedInfo;
    }
    public void resetRoleUsed() {
        this.roleUsedInfo = null;
    }
    public void setLastNightDeaths(int n) { this.lastNightDeaths = n; }
    public int getLastNightDeaths() { return lastNightDeaths; }
    /** Запись результата проверки (вызывает Комиссар после Role.check). */
    public void rememberAlignment(String target, String alignment) {
        knownAlignments.put(target, alignment);
        bump(target, "evil".equalsIgnoreCase(alignment) ? +1.0 : -1.0);
    }

    public Map<String, String> getKnownAlignments() {
        return java.util.Collections.unmodifiableMap(knownAlignments);
    }

    /** Публичный фасад для стратегий. */
    public void bumpSuspicion(String name, double delta) { bump(name, delta); }
    /** Функциональный интерфейс, чтобы движок передал свой publish. */
    public interface StatementPublisher {
        void publish(Statement s);
    }

    public BotSimple(String name, String role, String alignment,
                     StatementBoard board, StatementPublisher publisher, Long seed) {
        super(name, role, alignment);
        this.board = board;
        this.publisher = publisher;
        this.strategy = BotStrategyFactory.forRole(role);
        this.rand = new Random(seed);
    }

    // ---------- Управление мнениями ----------

    /** Инициализация мнений обо всех игроках. */
    public void initOpinions(List<String> playerNames) {
        for (String n : playerNames) {
            if (!n.equals(getName())) {
                opinions.putIfAbsent(n, new Status(0.0, n));
            }
        }
    }

    public Status opinionOf(String name) {
        return opinions.get(name);
    }

    private void bump(String name, double delta) {
        if (isTeammate(name) && delta > 0) return; // своих не подозреваем
        Status st = opinions.get(name);
        if (st == null) return;
        double v = Math.max(-1.0, Math.min(1.0, st.getSuspicion() + delta));
        st.setSuspicion(v);
    }

    // ---------- Чтение стола и обновление подозрений ----------
    /** Дневное обсуждение — вызывается движком напрямую через объект бота. */
    public void discuss(List<String> alivePlayers) {
        observeBoard();
        strategy.dayDiscussion(this, alivePlayers);
    }

    /** Голосование по номинациям — через бота. */
    public String voteOn(List<String> nominated) {
        return strategy.vote(this, nominated);
    }

    public void setCurrentRound(int round) { this.currentRound = round; }
    public int getCurrentRound() { return currentRound; }
    public StatementBoard getBoard() { return board; }
    /** Простая эвристика: читаем все заявления и корректируем подозрения. */
    public void observeBoard() {
        for (Statement s : board.readAll()) {
            if (s.getAuthor().equals(getName())) continue; // свои не считаем
            switch (s.getType()) {
                case CLAIM_ALIGNMENT:
                    // если кто-то заявил alignment цели — слегка доверяем
                    if ("evil".equalsIgnoreCase(s.getPayload())) bump(s.getTarget(), +0.3);
                    if ("good".equalsIgnoreCase(s.getPayload())) bump(s.getTarget(), -0.2);
                    break;
                case ACCUSE:
                    // если автора считаем надёжным — верим обвинению
                    bump(s.getTarget(), +0.15 * trustWeight(s.getAuthor()));
                    break;
                case DEFEND:
                    bump(s.getTarget(), -0.1 * trustWeight(s.getAuthor()));
                    break;
                case CLAIM_ROLE:
                    // заявление роли само по себе не меняет подозрение,
                    // но запоминаем — вдруг роль конфликтует
                    break;
                case NOMINATE:
                    bump(s.getTarget(), +0.05);
                    break;
                default:
                    break;
            }
        }
    }

    /** Насколько доверяем автору: чем ниже его подозрение, тем выше вес. */
    private double trustWeight(String author) {
        Status st = opinions.get(author);
        if (st == null) return 0.5;
        return (1.0 - st.getSuspicion()) / 2.0; // 0..1
    }

    // ---------- Публикация заявлений ----------

    public void claimRole() {
        publisher.publish(new Statement(getName(), Statement.Type.CLAIM_ROLE,
                null, getRole(), currentRound));
    }

    public void claimAlignment(String target, String alignment) {
        publisher.publish(new Statement(getName(), Statement.Type.CLAIM_ALIGNMENT,
                target, alignment, currentRound));
    }

    public void accuse(String target, String reason) {
        publisher.publish(new Statement(getName(), Statement.Type.ACCUSE,
                target, reason, currentRound));
    }

    public void nominate(String target) {
        publisher.publish(new Statement(getName(), Statement.Type.NOMINATE,
                target, null, currentRound));
    }
    public void defend(String target, String reason) {
        publisher.publish(new Statement(getName(), Statement.Type.DEFEND, target, reason, currentRound));
    }
    public void voteIntent(String target) {
        publisher.publish(new Statement(getName(), Statement.Type.VOTE_INTENT,
                target, null, currentRound));
    }

    public void pass() {
        publisher.publish(new Statement(getName(), Statement.Type.PASS,
                null, null, currentRound));
    }

    // ---------- Реализация абстрактных методов Player ----------

    @Override
    public List<String> getNominations() {
        return strategy.nominations(this, aliveNames());
    }

    private List<String> aliveNames() {
        List<String> aliveNames = new ArrayList<>();
        for (Status s : opinions.values()) {
            if(s.isAlive()) aliveNames.add(s.getName());
        }
        return aliveNames;
    }

    @Override
    public String getOpinionOnNominated(List<String> playerNames) {
        return pickVoteTarget(playerNames);
    }

    /** Хранилище "последнего использования роли" — для совместимости с Role. */
    private String roleUsedInfo = null;

    @Override
    public String getRoleUsed() {
        // Если стратегия уже выбрала цель в этом раунде — не пересчитываем
        // (tryToActivateRole может дёрнуть несколько раз)
        String chosen = strategy.chooseTarget(this, aliveNames());
        choice = chosen;
        if (chosen != null) {
            return chosen;
        }
        return aliveNames().getFirst();
    }

    @Override
    public void getRoleUsed(String info) { this.roleUsedInfo = info; }
    public String pickVoteTarget(List<String> candidates) {
        List<String> worsts = new ArrayList<>();
        double worstScore = -2;
        for (String n : candidates) {
            Status st = opinions.get(n);
            if (st == null) continue;
            if (st.getSuspicion() > worstScore) {
                worsts = new ArrayList<>();
                worsts.add(n);
                worstScore = st.getSuspicion();

            } else {
                worsts.add(n);
            }
        }
        return worsts.get(rand.nextInt(worsts.size()));
    }
    public List<String> pickMostSuspicious(List<String> alivePlayers) {
        String worst = pickVoteTarget(alivePlayers);
        return worst == null ? List.of() : List.of(worst);
    }

    /** Наименее подозрительный живой — для ночных целей Дона/Доктора. */
    public String pickLeastSuspicious(List<String> alivePlayers) {
        List<String> bests = new ArrayList<>();
        double bestScore = 2;
        for (String n : alivePlayers) {
            if (n.equals(getName())) continue;
            Status st = opinions.get(n);
            if (st == null) continue;
            if (st.getSuspicion() < bestScore) {
                bestScore = st.getSuspicion();
                bests = new ArrayList<>();
                bests.add(n);
            } else if (st.getSuspicion() == bestScore) {
                bests.add(n);
            }
        }
        return bests.get(rand.nextInt(bests.size()));
    }
    // в BotPlayer
    private final java.util.Set<String> teammates = new java.util.HashSet<>();

    /** Заполняется из firstNight(). */
    public void setTeammates(java.util.Collection<String> names) {
        teammates.clear();
        teammates.addAll(names);
        teammates.remove(getName());
        // своим — сильное "доверие"
        for (String t : teammates) {
            Status st = opinions.get(t);
            if (st != null) st.setSuspicion(-1.0);
        }
    }

    public boolean isTeammate(String name) { return teammates.contains(name); }

    public java.util.Set<String> getTeammates() { return java.util.Collections.unmodifiableSet(teammates); }
}
