package main;

import Recordings.GameStatementBoard;
import Recordings.Status;
import bots.BotRandom;
import bots.BotSimple;
import bots.BotTest;

import java.io.IOException;
import java.nio.file.Path;
import java.util.*;

public class Game {
    private boolean goodWin = false;
    private Long seed = (long) 1.;
    private Random random = new Random(seed);
    private int cnt;
    private List<String> wakeOrder = new ArrayList<>();
    private List<PlayerWrapper> playersWrappers;
    private List<Player> players;
    private List<String> alivePlayers = new ArrayList<>();
    private Cond cond = new Cond();
    private int dayCnt = 1;
    private static final int MAX_DISCUSSION_PASSES = 3;
    private final GameStatementBoard board = new GameStatementBoard();
    private Path pathConfig = Path.of("src/config/gameConfig.txt");
    private Path pathWakeOrder = Path.of("src/config/gameWakeOrder.txt");
    private Scanner scanner = new Scanner(pathConfig);
    private GameLog gameLog = new GameLog();

    public Game() throws IOException {
        cnt = scanner.nextInt();
        playersWrappers = new ArrayList<PlayerWrapper>();
        while (scanner.hasNextInt()) {
            int n = scanner.nextInt();
            String roleS = scanner.next();
            for (int i = 0; i < n; i++) {
                Role role = Role.parseRole(roleS);
                Player p1 = new BotRandom("Player", roleS, role.getAlignment(), (long) random.nextInt(100));
                role.setPlayer(p1);
                role.setPlayerGameStatus(new PlayerGameStatus(p1));
                PlayerWrapper pw = new PlayerWrapper(p1, role);
                playersWrappers.add(pw);
            }
        }
        players = new ArrayList<>();
        Collections.shuffle(playersWrappers, random);
        for (int i = 0; i < cnt; i++) {
            playersWrappers.get(i).getPlayer().setName("Player_" + i);
            players.add(playersWrappers.get(i).getPlayer());
            alivePlayers.add("Player_" + i);
        }
        for (int i = 0; i < cnt; i++) {
            Player p1 = playersWrappers.get(i).getPlayer();
            List<Status> statuses1 = new ArrayList<>();
            for (int j = 0; j < cnt; j++) {
                statuses1.add(new Status(0, players.get(j).getName()));
            }
            p1.setStatuses(statuses1);
        }
        scanner.close();
        scanner = new Scanner(pathWakeOrder);
        while (scanner.hasNext()) {
            String roleS = scanner.next();
            wakeOrder.add(roleS);
        }
    }

    public Game(List<PlayerWrapper> playersWrappers) throws IOException {
        this.playersWrappers = playersWrappers;
        scanner.close();
        scanner = new Scanner(pathWakeOrder);
        while (scanner.hasNext()) wakeOrder.add(scanner.next());
        this.cnt = playersWrappers.size();
        players = new ArrayList<>();
        alivePlayers = new ArrayList<>();
        for (PlayerWrapper pw : playersWrappers) {
            players.add(pw.getPlayer());
            alivePlayers.add(pw.getPlayer().getName());
            List<Status> statuses1 = new ArrayList<>();
            for (PlayerWrapper other : playersWrappers) {
                statuses1.add(new Status(0, other.getPlayer().getName()));
            }
            pw.getPlayer().setStatuses(statuses1);
            if (pw.getPlayer() instanceof BotSimple bp) {
                bp.initOpinions(playersWrappers.stream()
                        .map(w -> w.getPlayer().getName()).toList());
            }
        }
    }

    public static PlayerWrapper getWiredTestWrapper(String name, String roleS) {
        Role role = Role.parseRole(roleS);
        Player p1 = new BotTest(name, roleS, role.getAlignment());
        role.setPlayer(p1);
        role.setPlayerGameStatus(new PlayerGameStatus(p1));
        PlayerWrapper pw = new PlayerWrapper(p1, role);
        return pw;
    }

    public PlayerWrapper getPlayerWrapper(Player player) {
        for (PlayerWrapper p : playersWrappers) {
            if (p.getPlayer().equals(player)) {
                return p;
            }
        }
        return null;
    }

    public boolean play() {
        while (true) {
            switch (cond.getCondition()) {
                case "morning":
                    morning();
                    break;
                case "nominations":
                    nominations();
                    //System.out.println(dayCnt + " noms ended");
                    registerDeaths();
                    break;
                case "night":
                    if (dayCnt == 1) {
                        firstNight();
                    }
                    night();
                    gameLog.addLog("Ended day " + dayCnt);
                    //printTable();
                    dayCnt++;
                    registerDeaths();
                    break;
            }
            if (checkWin()) {
                break;
            }
            updateStatuses();
            cond.advanceDay();
        }
        //System.out.println("END");
        //gameLog.printLog();
//        for (PlayerWrapper p : playersWrappers) {
//            System.out.println(p.getPlayer().getName());
//            gameLog.printLogForPlayer(p.getPlayer().getName());
//        }
        return goodWin;
    }

    public void morning() {
        // 1) рутинные действия статусов (сброс флагов и т.п.)
        for (PlayerWrapper playerWrapper : playersWrappers) {
            playerWrapper.getPlayerGameStatus().morningRoutine();
        }

        // 2) обсуждение в порядке стола: несколько проходов
        for (int pass = 0; pass < MAX_DISCUSSION_PASSES; pass++) {
            // обновим раунд у ботов — для корректной фильтрации по раундам
            for (PlayerWrapper playerWrapper : playersWrappers) {
                if (playerWrapper.getPlayer() instanceof BotSimple bp) {
                    bp.setCurrentRound(dayCnt);
                }
            }

            for (PlayerWrapper playerWrapper : playersWrappers) {
                if (!playerWrapper.getPlayerGameStatus().isAlive()) {
                    continue;
                }
                if (playerWrapper.getPlayer() instanceof BotSimple bp) {
                    // заявление делает сам бот, читая свежую доску
                    bp.discuss(alivePlayers);
                } else {
                    // fallback для старых ботов
                    playerWrapper.getPlayer().makeAccusations();
                }
            }
            gameLog.addLog("Discussion pass " + (pass + 1) + " ended");
        }
    }

    public void nominations() {
        List<Player> nominatedPlayers = new ArrayList<>();
        for (PlayerWrapper player : playersWrappers) {
            if (!player.getPlayer().isAlive()) {
                continue;
            }
            List<Player> nominated = getPlayersByNames(player.getPlayer().getNominations());
            for (Player nominatedPlayer : nominated) {
                if (!nominatedPlayers.contains(nominatedPlayer)) {
                    nominatedPlayers.add(nominatedPlayer);
                }
            }
        }

        HashMap<Player, Integer> votes = getVotesOn(nominatedPlayers);

        List<Player> drawed = getMaxedNominated(votes);

        if (drawed.size() > 1) {
            votes = getVotesOn(drawed);
            drawed = getMaxedNominated(votes);
            if (drawed.size() > 1) {
                gameLog.addLog("Draw between " + drawed.toString());
            } else {
                getPlayerWrapper(drawed.getFirst()).getPlayerGameStatus().kill();
                if (drawed.getFirst().getRole().equals("Don")) {
                    changeDon();
                }
                gameLog.addLog("Executed " + drawed.getFirst().getName());
            }
        } else if (drawed.size() == 1) {
            getPlayerWrapper(drawed.getFirst()).getPlayerGameStatus().kill();
            if (drawed.getFirst().getRole().equals("Don")) {
                changeDon();
            }
            gameLog.addLog("Executed " + drawed.getFirst().getName());
        } else {
            gameLog.addLog("No nominations");
        }
        //System.out.println(votes.toString());
    }

    public HashMap<Player, Integer> getVotesOn(List<Player> nominatedPlayers) {
        HashMap<Player, Integer> votes = new HashMap<>();
        if (nominatedPlayers.isEmpty()) {
            return votes;
        }
        for (PlayerWrapper player : playersWrappers) {
            if (!player.getPlayerGameStatus().isAlive()) {
                continue;
            }
            PlayerWrapper attackedW = getPlayerWrapperByName(player.getPlayer().getOpinionOnNominated(getPlayerNames(nominatedPlayers)));
            Player attacked = null;
            if (attackedW != null) {
                attacked = attackedW.getPlayer();
            }
            if (attacked == null) {
                attacked = nominatedPlayers.getLast();
            }
            if (!votes.containsKey(attacked)) {
                votes.put(attacked, 0);
            }
            votes.put(attacked, votes.get(attacked) + 1);
        }
        //System.out.println(votes);
        return votes;
    }

    public List<Player> getMaxedNominated(HashMap<Player, Integer> votes) {
        int voteCnt = 0;
        List<Player> drawed = new ArrayList<>();
        for (Player player : votes.keySet()) {
            Integer voteP = votes.get(player);
            if (voteP > voteCnt) {
                voteCnt = voteP;
                drawed = new ArrayList<>();
                drawed.add(player);
            } else if (voteP == voteCnt) {
                drawed.add(player);
            }
        }
        return drawed;
    }

    public void night() {
        List<String> alive = alivePlayers;
        // 1) сбрасываем прошлую цель и отдаём ботам снимок живых
        for (PlayerWrapper pw : playersWrappers) {
            if (pw.getPlayer() instanceof BotSimple bp) {
                bp.setCurrentRound(dayCnt);
                bp.setAliveSnapshot(alive);
                bp.resetRoleUsed();          // чтобы getRoleUsed() пересчитал цель заново
            }
        }

        // 2) роли активируются в порядке пробуждения;
        //    getTargetPlayerWrapper() → player.getRoleUsed() → стратегия выберет цель
        for (String roleS : wakeOrder) {
            for (PlayerWrapper pw : playersWrappers) {
                if (pw.getPlayer().getRole().equals(roleS)) {
                    pw.getRole().tryToActivateRole(playersWrappers, gameLog);
                }
            }
        }
        if (roleIsDead("Don")) changeDon();
    }

    public void firstNight() {
        StringBuilder s = new StringBuilder("evil:");
        List<Player> evilPlayers = new ArrayList<>();
        for (PlayerWrapper playerWrapper : playersWrappers) {
            if (playerWrapper.getPlayer().getAlignment().equals("evil")) {
                s.append(" ").append(playerWrapper.getPlayer().getName());
                evilPlayers.add(playerWrapper.getPlayer());
            }
        }
        //System.out.println(s);
        List<String> evilNames = evilPlayers.stream().map(Player::getName).toList();
        for (Player player : evilPlayers) {
            player.getRoleUsed(s.toString());
            if (player instanceof BotSimple bp) {
                bp.setTeammates(evilNames);
            }
        }

    }

    public void updateStatuses() {
        for (PlayerWrapper pw : playersWrappers) {
            for (PlayerWrapper other : playersWrappers) {
                Status st = pw.getPlayer().getStatuses().stream()
                        .filter(s -> s.getName().equals(other.getPlayer().getName()))
                        .findFirst().orElse(null);
                if (st != null) {
                    st.setAlive(other.getPlayerGameStatus().isAlive());
                }
            }
        }
    }

    public int aliveCounter() {
        int aliveCnt = 0;
        for (Player player : players) {
            if (player.isAlive()) {
                aliveCnt++;
            }
        }
        return aliveCnt;
    }

    public int aliveEvilCounter() {
        int aliveCnt = 0;
        for (Player player : players) {
            if (player.isAlive() && Objects.equals(player.getAlignment(), "evil")) {
                aliveCnt++;
            }
        }
        return aliveCnt;
    }

//    public int playNomination(Player nominated) {
//        int voteCnt = 0;
//        for (Player player : players) {
//            voteCnt += player.getOpinionOnNominated(nominated) ? 1 : 0;
//        }
//        return voteCnt;
//    }

    public void printTable() {
        for (Player player : players) {
            System.out.println(player.getName() + " " + player.getRole() + " " + (player.isAlive() ? "alive" : "dead"));
        }
    }

    public void registerDeaths() {
        for (PlayerWrapper playerWrapper : playersWrappers) {
            if (!playerWrapper.getPlayer().isAlive()) {
                alivePlayers.remove(playerWrapper.getPlayer().getName());
            }
        }
    }

    public void changeDon() {
        for (PlayerWrapper pw : playersWrappers) {
            if (pw.getRole().getRole().equals("Evil") && pw.getPlayerGameStatus().isAlive()) {
                Role role = Role.parseRole("Don");
                role.setPlayer(pw.getPlayer());
                role.setPlayerGameStatus(pw.getPlayerGameStatus());
                pw.setRole(role);
                break;
            }
        }
    }

    public boolean roleIsDead(String role) {
        for (PlayerWrapper pw : playersWrappers) {
            if (pw.getRole().getRole().equals(role) && pw.getPlayerGameStatus().isAlive()) {
                return false;
            }
        }
        return true;
    }

    public List<String> getPlayerNames(List<Player> players) {
        List<String> playerNames = new ArrayList<>();
        for (Player player : players) {
            playerNames.add(player.getName());
        }
        return playerNames;
    }

    public PlayerWrapper getPlayerWrapperByName(String playerName) {
        for (PlayerWrapper pw : playersWrappers) {
            if (pw.getPlayer().getName().equals(playerName)) {
                return pw;
            }
        }
        return null;
    }

    public List<Player> getPlayersByNames(List<String> playerNames) {
        List<Player> players = new ArrayList<>();
        for (PlayerWrapper pw : playersWrappers) {
            if (playerNames.contains(pw.getPlayer().getName())) {
                players.add(pw.getPlayer());
            }
        }
        return players;
    }

    public boolean checkWin() {
        if (aliveCounter() <= aliveEvilCounter() * 2) {
            gameLog.addLog("EVIL WON");
            goodWin = false;
            return true;
        } else if (aliveEvilCounter() == 0) {
            gameLog.addLog("GOOD WON");
            goodWin = true;
            return true;
        }
        return false;
    }
    private String seriesName = "default";

    public void setSeriesName(String s) { this.seriesName = s; }
    public String getSeriesName() { return seriesName; }
    public void setSeed(long s) { this.seed = s; this.random = new Random(s); }
    public GameLog getGameLog() { return gameLog; }
    public boolean isGoodWin() { return goodWin; }
    public int getDayCnt() { return dayCnt; }
    public List<PlayerWrapper> getPlayersWrappers() { return playersWrappers; }
}

class Cond {
    private String condition;
    private final String[] conds = {"morning", "nominations", "night"};
    private int step = 0;

    public Cond() {
        this.condition = conds[0];
    }

    public void advanceDay() {
        if (step == conds.length - 1) {
            step = 0;
        } else {
            step++;
        }
        condition = conds[step];
    }

    public String getCondition() {
        return condition;
    }
}