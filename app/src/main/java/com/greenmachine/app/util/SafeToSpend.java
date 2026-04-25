package com.greenmachine.app.util;

import com.greenmachine.app.data.Expense;

import java.util.Date;
import java.util.List;

public final class SafeToSpend {

    public enum Tier { GREAT, OK, LOW, CRITICAL }

    private SafeToSpend() {}

    public static double rawToday(double paycheck, double reserved, double spent, int daysLeft) {
        int d = Math.max(1, daysLeft);
        return (paycheck - reserved - spent) / d;
    }

    public static double safeToday(double paycheck, double reserved, double spent, int daysLeft) {
        return Math.max(0, rawToday(paycheck, reserved, spent, daysLeft));
    }

    public static Tier tier(double safe) {
        if (safe < 0) return Tier.CRITICAL;
        if (safe < 10) return Tier.LOW;
        if (safe < 30) return Tier.OK;
        return Tier.GREAT;
    }

    /** Remaining cash after reserved + spent. Negative = over. */
    public static double remaining(double paycheck, double reserved, double spent) {
        return paycheck - reserved - spent;
    }

    /** Original daily pace when the cycle started. */
    public static double originalDaily(double paycheck, double reserved, int totalCycleDays) {
        int d = Math.max(1, totalCycleDays);
        return (paycheck - reserved) / d;
    }

    /** How much you're over the original pace, per day. 0 if on/under pace. */
    public static double overspentPerDay(double paycheck, double reserved, double spent,
                                         int daysLeft, int totalCycleDays) {
        double original = originalDaily(paycheck, reserved, totalCycleDays);
        int elapsed = Math.max(1, totalCycleDays - daysLeft);
        double actualPerDay = spent / elapsed;
        return Math.max(0, actualPerDay - original);
    }

    /**
     * Projected balance at payday if spend continues at current pace.
     * Negative = shortfall.
     */
    public static double projectedEndOfCycle(double paycheck, double reserved, double spent,
                                             int daysLeft, int totalCycleDays) {
        int elapsed = Math.max(1, totalCycleDays - daysLeft);
        double pace = spent / elapsed;
        double projectedSpend = spent + pace * Math.max(0, daysLeft);
        return paycheck - reserved - projectedSpend;
    }

    /** Days until you'll hit zero at current pace. -1 if you won't. */
    public static int daysUntilBroke(double paycheck, double reserved, double spent,
                                     int daysLeft, int totalCycleDays) {
        int elapsed = Math.max(1, totalCycleDays - daysLeft);
        double pace = spent / elapsed;
        if (pace <= 0) return -1;
        double remaining = paycheck - reserved - spent;
        if (remaining <= 0) return 0;
        int days = (int) Math.floor(remaining / pace);
        return days < daysLeft ? days : -1;
    }

    public static int totalCycleDays(Date cycleStart, int daysLeft) {
        long ms = System.currentTimeMillis() - cycleStart.getTime();
        int elapsed = (int) Math.max(1, Math.ceil(ms / 86_400_000.0));
        return elapsed + Math.max(0, daysLeft);
    }

    /** Sum of non-bill-derived expenses in the current cycle. */
    public static double spentInCycle(List<Expense> cycleExpenses) {
        double s = 0;
        for (Expense e : cycleExpenses) {
            if (e.fromBillId != null) continue;
            s += e.amount;
        }
        return s;
    }
}
