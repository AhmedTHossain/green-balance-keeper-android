package com.greenmachine.app.data;

public final class RecoveryPlan {

    public enum Type { SPREAD }

    public Type type;
    /** Recalculated daily budget (in dollars) at the time the plan was locked. */
    public double dailyBudget;
    /** Cycle start ISO at the time the plan was created — so we can auto-expire on new cycle. */
    public String cycleStartedAt;
    /** ISO creation timestamp. */
    public String createdAt;

    public RecoveryPlan() {}

    public RecoveryPlan(Type type, double dailyBudget, String cycleStartedAt, String createdAt) {
        this.type = type;
        this.dailyBudget = dailyBudget;
        this.cycleStartedAt = cycleStartedAt;
        this.createdAt = createdAt;
    }
}
