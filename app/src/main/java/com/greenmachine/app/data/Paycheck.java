package com.greenmachine.app.data;

public final class Paycheck {
    public double amount;
    public String nextPayday; // YYYY-MM-DD
    public String startedAt;  // ISO-8601

    public Paycheck() {}

    public Paycheck(double amount, String nextPayday, String startedAt) {
        this.amount = amount;
        this.nextPayday = nextPayday;
        this.startedAt = startedAt;
    }
}
