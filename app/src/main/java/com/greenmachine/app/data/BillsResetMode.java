package com.greenmachine.app.data;

public enum BillsResetMode {
    NEXT_PAYDAY,
    MONTH_ROLLOVER;

    public static BillsResetMode safeValueOf(String name) {
        if (name == null) return NEXT_PAYDAY;
        try {
            return BillsResetMode.valueOf(name);
        } catch (IllegalArgumentException e) {
            return NEXT_PAYDAY;
        }
    }
}
