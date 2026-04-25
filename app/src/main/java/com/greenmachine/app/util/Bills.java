package com.greenmachine.app.util;

import com.greenmachine.app.data.Bill;
import com.greenmachine.app.data.BillsResetMode;
import com.greenmachine.app.data.Paycheck;

import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;
import java.util.Locale;
import java.util.TimeZone;
import java.util.concurrent.TimeUnit;

public final class Bills {
    private Bills() {}

    /**
     * Identifier for the current bills cycle — used to track which bills have
     * been marked paid. Changes whenever the reset mode fires.
     *
     * NEXT_PAYDAY: key is the cycle's startedAt date (YYYY-MM-DD).
     * MONTH_ROLLOVER: key is this calendar month (YYYY-MM).
     */
    public static String currentCycleKey(Paycheck paycheck, BillsResetMode mode) {
        if (mode == BillsResetMode.MONTH_ROLLOVER) {
            return new SimpleDateFormat("yyyy-MM", Locale.US).format(new Date());
        }
        if (paycheck != null && paycheck.startedAt != null) {
            // startedAt is ISO-8601; strip the time portion.
            Date d = Format.parseIso(paycheck.startedAt);
            return new SimpleDateFormat("yyyy-MM-dd", Locale.US).format(d);
        }
        return "default";
    }

    /**
     * First occurrence of {@code dueDay} on or after {@code cycleStart}.
     * Dates like Feb 30 clamp to the last day of the month.
     */
    public static Date dueDateForCycle(int dueDay, Date cycleStart) {
        Calendar c = Calendar.getInstance();
        c.setTime(cycleStart);
        c.set(Calendar.HOUR_OF_DAY, 0);
        c.set(Calendar.MINUTE, 0);
        c.set(Calendar.SECOND, 0);
        c.set(Calendar.MILLISECOND, 0);

        int startDay = c.get(Calendar.DAY_OF_MONTH);
        if (dueDay < startDay) {
            c.add(Calendar.MONTH, 1);
        }
        int max = c.getActualMaximum(Calendar.DAY_OF_MONTH);
        c.set(Calendar.DAY_OF_MONTH, Math.min(dueDay, max));
        return c.getTime();
    }

    public static Date cycleStartDate(Paycheck paycheck, BillsResetMode mode) {
        if (mode == BillsResetMode.MONTH_ROLLOVER) {
            Calendar c = Calendar.getInstance();
            c.set(Calendar.DAY_OF_MONTH, 1);
            c.set(Calendar.HOUR_OF_DAY, 0);
            c.set(Calendar.MINUTE, 0);
            c.set(Calendar.SECOND, 0);
            c.set(Calendar.MILLISECOND, 0);
            return c.getTime();
        }
        if (paycheck != null && paycheck.startedAt != null) {
            return Format.parseIso(paycheck.startedAt);
        }
        return new Date();
    }

    /** Days from today to the bill's due date in the current cycle. Negative = past due. */
    public static int daysUntilDue(Bill bill, Paycheck paycheck, BillsResetMode mode) {
        Date due = dueDateForCycle(bill.dueDay, cycleStartDate(paycheck, mode));
        Calendar t = Calendar.getInstance();
        t.setTime(due);
        t.set(Calendar.HOUR_OF_DAY, 0);
        t.set(Calendar.MINUTE, 0);
        t.set(Calendar.SECOND, 0);
        t.set(Calendar.MILLISECOND, 0);

        Calendar now = Calendar.getInstance();
        now.set(Calendar.HOUR_OF_DAY, 0);
        now.set(Calendar.MINUTE, 0);
        now.set(Calendar.SECOND, 0);
        now.set(Calendar.MILLISECOND, 0);

        long diff = t.getTimeInMillis() - now.getTimeInMillis();
        return (int) Math.round(diff / (double) TimeUnit.DAYS.toMillis(1));
    }

    public static double totalReserved(java.util.List<Bill> bills) {
        double total = 0;
        if (bills == null) return 0;
        for (Bill b : bills) total += b.amount;
        return total;
    }
}
