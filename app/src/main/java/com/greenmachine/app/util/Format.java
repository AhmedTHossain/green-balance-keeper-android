package com.greenmachine.app.util;

import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;
import java.util.Locale;
import java.util.TimeZone;
import java.util.concurrent.TimeUnit;

public final class Format {
    private Format() {}

    private static final java.text.NumberFormat USD =
            java.text.NumberFormat.getCurrencyInstance(Locale.US);
    static { USD.setMaximumFractionDigits(2); }

    public static String currency(double amount) {
        return USD.format(amount);
    }

    public static String currencyPlain(double amount) {
        return String.format(Locale.US, "%.2f", amount);
    }

    public static int daysUntil(String iso) {
        try {
            SimpleDateFormat fmt = new SimpleDateFormat("yyyy-MM-dd", Locale.US);
            fmt.setTimeZone(TimeZone.getDefault());
            Date target = fmt.parse(iso);
            if (target == null) return 0;

            Calendar t = Calendar.getInstance();
            t.setTime(target);
            t.set(Calendar.HOUR_OF_DAY, 0);
            t.set(Calendar.MINUTE, 0);
            t.set(Calendar.SECOND, 0);
            t.set(Calendar.MILLISECOND, 0);

            Calendar now = Calendar.getInstance();
            now.set(Calendar.HOUR_OF_DAY, 0);
            now.set(Calendar.MINUTE, 0);
            now.set(Calendar.SECOND, 0);
            now.set(Calendar.MILLISECOND, 0);

            long diffMs = t.getTimeInMillis() - now.getTimeInMillis();
            return (int) Math.ceil(diffMs / (double) TimeUnit.DAYS.toMillis(1));
        } catch (Exception e) {
            return 0;
        }
    }

    public static String nowIso() {
        SimpleDateFormat fmt = new SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss.SSS'Z'", Locale.US);
        fmt.setTimeZone(TimeZone.getTimeZone("UTC"));
        return fmt.format(new Date());
    }

    public static String todayIsoDate() {
        SimpleDateFormat fmt = new SimpleDateFormat("yyyy-MM-dd", Locale.US);
        return fmt.format(new Date());
    }

    public static Date parseIso(String iso) {
        try {
            SimpleDateFormat fmt = new SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss.SSS'Z'", Locale.US);
            fmt.setTimeZone(TimeZone.getTimeZone("UTC"));
            return fmt.parse(iso);
        } catch (Exception e) {
            try {
                return new SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ssXXX", Locale.US).parse(iso);
            } catch (Exception ex) {
                return new Date();
            }
        }
    }

    public static Date parseDate(String yyyyMmDd) {
        try {
            SimpleDateFormat fmt = new SimpleDateFormat("yyyy-MM-dd", Locale.US);
            fmt.setTimeZone(TimeZone.getDefault());
            Date d = fmt.parse(yyyyMmDd);
            return d != null ? d : new Date();
        } catch (Exception e) {
            return new Date();
        }
    }

    public static String payday(String iso) {
        return new SimpleDateFormat("EEE, MMM d", Locale.getDefault()).format(parseDate(iso));
    }

    public static String relative(String iso) {
        Date d = parseIso(iso);
        Calendar dayOfD = Calendar.getInstance();
        dayOfD.setTime(d);
        Calendar today = Calendar.getInstance();
        boolean isToday = dayOfD.get(Calendar.YEAR) == today.get(Calendar.YEAR)
                && dayOfD.get(Calendar.DAY_OF_YEAR) == today.get(Calendar.DAY_OF_YEAR);
        if (isToday) {
            return new SimpleDateFormat("h:mm a", Locale.getDefault()).format(d);
        }
        return new SimpleDateFormat("MMM d", Locale.getDefault()).format(d);
    }

    public static String fullDate(String iso) {
        return new SimpleDateFormat("MMM d, yyyy", Locale.getDefault()).format(parseIso(iso));
    }

    public static String fullTime(String iso) {
        return new SimpleDateFormat("h:mm a", Locale.getDefault()).format(parseIso(iso));
    }

    public static String shortDate(String iso) {
        return new SimpleDateFormat("MMM d", Locale.getDefault()).format(parseIso(iso));
    }
}
