package bots;

import Recordings.Status;

import java.util.List;

interface BotStrategy {
    /** Дневное обсуждение: заявления в стол. */
    void dayDiscussion(BotSimple self, List<String> alivePlayers);

    /** Как голосовать по номинации. */
    String vote(BotSimple self, List<String> nominated);
    default List<String> nominations(BotSimple self, List<String> alivePlayers) {
        String worst = self.getOpinionOnNominated(alivePlayers);
        return worst == null ? List.of() : List.of(worst);
    }

    String chooseTarget(BotSimple botSimple, List<String> strings);
}
public class BotStrategyFactory {
    private BotStrategyFactory() {}
    public static BotStrategy forRole(String role) {
        switch (role) {
            case "Comissar": return new ComissarStrategy();
            case "Don":      return new DonStrategy();
            case "Doctor":   return new DoctorStrategy();
            case "Lover":    return new LoverStrategy();
            case "Evil":     return new EvilStrategy();
            case "Good":     return new CitizenStrategy();
            default:         return new CitizenStrategy();
        }
    }
}
class CitizenStrategy implements BotStrategy {
    @Override public String chooseTarget(BotSimple self, List<String> alive) { return null; }

    @Override
    public void dayDiscussion(BotSimple self, List<String> alivePlayers) {
        String worst = self.pickVoteTarget(alivePlayers);
        if (worst != null) {
            Status st = self.opinionOf(worst);
            if (st != null && st.getSuspicion() > 0.3) {
                self.accuse(worst, "высокое подозрение");
                self.nominate(worst);
            }
        }
    }

    @Override
    public String vote(BotSimple self, List<String> nominated) {
        return self.pickVoteTarget(nominated);
    }

    @Override
    public List<String> nominations(BotSimple self, List<String> alivePlayers) {
        return self.pickMostSuspicious(alivePlayers);
    }
}
class LoverStrategy implements BotStrategy {
    @Override
    public String chooseTarget(BotSimple self, List<String> alivePlayers) {
        if (self.getChoice()!=null && self.getLastNightDeaths()==0) {
            return self.getChoice();
        }
        return self.pickVoteTarget(alivePlayers);
    }
    @Override public void dayDiscussion(BotSimple self, List<String> alive) { self.claimRole(); }
    @Override public String vote(BotSimple self, List<String> nominated) {
        return self.pickVoteTarget(nominated);
    }
}
class DoctorStrategy implements BotStrategy {
    @Override
    public String chooseTarget(BotSimple self, List<String> alivePlayers) {
        return self.pickLeastSuspicious(alivePlayers);
    }

    @Override public void dayDiscussion(BotSimple self, List<String> alive) {
        self.claimRole();
        if (self.getLastNightDeaths() == 0) {
            String t = self.getChoice();
            if (t != null) self.defend(t, "successful defend");
        }
    }
    @Override public String vote(BotSimple self, List<String> nominated) {
        return self.pickVoteTarget(nominated);
    }
}
class DonStrategy implements BotStrategy {
    @Override
    public String chooseTarget(BotSimple self, List<String> alivePlayers) {
        String target = null; double best = 2;
        for (String n : alivePlayers) {
            if (n.equals(self.getName()) || self.isTeammate(n)) continue;
            Status st = self.opinionOf(n);
            if (st == null) continue;
            if (st.getSuspicion() < best) { best = st.getSuspicion(); target = n; }
        }
        return target;
    }

    @Override
    public void dayDiscussion(BotSimple self, List<String> alivePlayers) {
        String victim = null;
        double worst = -2;
        for (String n : alivePlayers) {
            if (n.equals(self.getName()) || self.isTeammate(n)) continue;
            Status st = self.opinionOf(n);
            if (st == null) continue;
            if (st.getSuspicion() > worst) { worst = st.getSuspicion(); victim = n; }
        }
        if (victim != null) self.accuse(victim, "high suspicion");
    }
    @Override
    public List<String> nominations(BotSimple self, List<String> alivePlayers) {
        String target = null;
        double worst = -2;
        for (String n : alivePlayers) {
            if (n.equals(self.getName()) || self.isTeammate(n)) continue;
            Status st = self.opinionOf(n);
            if (st == null) continue;
            if (st.getSuspicion() > worst) { worst = st.getSuspicion(); target = n; }
        }
        return target == null ? List.of() : List.of(target);
    }
    @Override
    public String vote(BotSimple self, List<String> nominated) {
        String target = null;
        double best = 2;
        for (String n : nominated) {
            if (self.isTeammate(n)) continue;
            if (n.equals(self.getName())) continue;
            Status st = self.opinionOf(n);
            if (st == null) continue;
            if (st.getSuspicion() < best) { best = st.getSuspicion(); target = n; }
        }
        return target;
    }
}
class ComissarStrategy implements BotStrategy {
    @Override
    public String chooseTarget(BotSimple self, List<String> alivePlayers) {
        return self.pickVoteTarget(alivePlayers);
    }
    @Override
    public void dayDiscussion(BotSimple self, List<String> alivePlayers) {
        self.claimRole();
        String checked = self.getChoice();
        String alignment = self.getRoleUsedInfo();
        if (checked != null) {
            Status st = self.opinionOf(checked);
            if (st != null) {
                self.claimAlignment(checked, alignment);
            }
        }
        for (var e : self.getKnownAlignments().entrySet()) {
            self.claimAlignment(e.getKey(), e.getValue());
        }

        for (var e : self.getKnownAlignments().entrySet()) {
            if (!"evil".equalsIgnoreCase(e.getValue())) continue;
            if (!alivePlayers.contains(e.getKey())) continue;
            self.accuse(e.getKey(), "checked as evil");
            self.nominate(e.getKey());
        }

        for (var e : self.getKnownAlignments().entrySet()) {
            if (!"good".equalsIgnoreCase(e.getValue())) continue;
            if (!alivePlayers.contains(e.getKey())) continue;
            self.defend(e.getKey(), "checked as good");
        }
    }

    @Override public String vote(BotSimple self, List<String> nominated) {
        return self.pickVoteTarget(nominated);
    }
}
class EvilStrategy implements BotStrategy {
    @Override public String chooseTarget(BotSimple self, List<String> alive) { return null; }
    @Override
    public void dayDiscussion(BotSimple self, List<String> alivePlayers) {
        String victim = null;
        double worst = -2;
        for (String n : alivePlayers) {
            if (n.equals(self.getName()) || self.isTeammate(n)) continue;
            Status st = self.opinionOf(n);
            if (st == null) continue;
            if (st.getSuspicion() > worst) { worst = st.getSuspicion(); victim = n; }
        }
        if (victim != null && worst > 0.2) self.accuse(victim, "high suspicion");
    }

    @Override
    public String vote(BotSimple self, List<String> nominated) {
        String target = null; double best = 2;
        for (String n : nominated) {
            if (self.isTeammate(n) || n.equals(self.getName())) continue;
            Status st = self.opinionOf(n);
            if (st == null) continue;
            if (st.getSuspicion() < best) { best = st.getSuspicion(); target = n; }
        }
        return target;
    }

    @Override
    public List<String> nominations(BotSimple self, List<String> alivePlayers) {
        String target = null; double worst = -2;
        for (String n : alivePlayers) {
            if (n.equals(self.getName()) || self.isTeammate(n)) continue;
            Status st = self.opinionOf(n);
            if (st == null) continue;
            if (st.getSuspicion() > worst) { worst = st.getSuspicion(); target = n; }
        }
        return target == null ? List.of() : List.of(target);
    }
}
