package main;

public class Cond {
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