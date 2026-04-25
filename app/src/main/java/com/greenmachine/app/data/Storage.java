package com.greenmachine.app.data;

import android.content.Context;
import android.content.SharedPreferences;

import androidx.annotation.Nullable;

import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

public final class Storage {
    private static final String PREFS = "greenmachine";
    private static final String KEY_PAYCHECK = "gm.paycheck";
    private static final String KEY_EXPENSES = "gm.expenses";
    private static final String KEY_BILLS = "gm.bills";
    private static final String KEY_BILLS_PAID = "gm.bills.paidByCycle";
    private static final String KEY_BILLS_RESET_MODE = "gm.bills.resetMode";
    private static final String KEY_RECOVERY_PLAN = "gm.recoveryPlan";
    private static final String KEY_HERO_TOOLTIP_SEEN = "gm.hero.tooltipSeen";

    private final SharedPreferences prefs;
    private final Gson gson = new Gson();

    public Storage(Context context) {
        this.prefs = context.getApplicationContext()
                .getSharedPreferences(PREFS, Context.MODE_PRIVATE);
    }

    @Nullable
    public Paycheck getPaycheck() {
        String raw = prefs.getString(KEY_PAYCHECK, null);
        if (raw == null) return null;
        try {
            return gson.fromJson(raw, Paycheck.class);
        } catch (Exception e) {
            return null;
        }
    }

    public void setPaycheck(Paycheck p) {
        prefs.edit().putString(KEY_PAYCHECK, gson.toJson(p)).apply();
    }

    public void clearPaycheck() {
        prefs.edit().remove(KEY_PAYCHECK).apply();
    }

    public List<Expense> getExpenses() {
        String raw = prefs.getString(KEY_EXPENSES, null);
        if (raw == null) return new ArrayList<>();
        try {
            List<Expense> list = gson.fromJson(
                    raw, new TypeToken<List<Expense>>() {}.getType());
            return list != null ? list : new ArrayList<>();
        } catch (Exception e) {
            return new ArrayList<>();
        }
    }

    public void setExpenses(List<Expense> expenses) {
        prefs.edit().putString(KEY_EXPENSES, gson.toJson(expenses)).apply();
    }

    public List<Expense> addExpense(Expense e) {
        List<Expense> list = getExpenses();
        list.add(0, e);
        setExpenses(list);
        return list;
    }

    public List<Expense> deleteExpense(String id) {
        List<Expense> list = getExpenses();
        List<Expense> next = new ArrayList<>(list.size());
        for (Expense e : list) {
            if (!e.id.equals(id)) next.add(e);
        }
        setExpenses(next);
        return next;
    }

    public static List<Expense> emptyList() {
        return Collections.emptyList();
    }

    // --- Bills ---

    public List<Bill> getBills() {
        String raw = prefs.getString(KEY_BILLS, null);
        if (raw == null) return new ArrayList<>();
        try {
            List<Bill> list = gson.fromJson(
                    raw, new TypeToken<List<Bill>>() {}.getType());
            return list != null ? list : new ArrayList<>();
        } catch (Exception e) {
            return new ArrayList<>();
        }
    }

    public void setBills(List<Bill> bills) {
        prefs.edit().putString(KEY_BILLS, gson.toJson(bills)).apply();
    }

    public List<Bill> addBill(Bill b) {
        List<Bill> list = getBills();
        list.add(b);
        setBills(list);
        return list;
    }

    public List<Bill> updateBill(Bill updated) {
        List<Bill> list = getBills();
        for (int i = 0; i < list.size(); i++) {
            if (list.get(i).id.equals(updated.id)) {
                list.set(i, updated);
                break;
            }
        }
        setBills(list);
        return list;
    }

    public List<Bill> deleteBill(String id) {
        List<Bill> list = getBills();
        List<Bill> next = new ArrayList<>(list.size());
        for (Bill b : list) {
            if (!b.id.equals(id)) next.add(b);
        }
        setBills(next);
        return next;
    }

    // --- Bills paid tracking (per cycle) ---

    private Map<String, Set<String>> getPaidMap() {
        String raw = prefs.getString(KEY_BILLS_PAID, null);
        if (raw == null) return new HashMap<>();
        try {
            Map<String, Set<String>> m = gson.fromJson(
                    raw, new TypeToken<Map<String, Set<String>>>() {}.getType());
            return m != null ? m : new HashMap<>();
        } catch (Exception e) {
            return new HashMap<>();
        }
    }

    private void setPaidMap(Map<String, Set<String>> m) {
        prefs.edit().putString(KEY_BILLS_PAID, gson.toJson(m)).apply();
    }

    public Set<String> getPaidBillIds(String cycleKey) {
        Set<String> s = getPaidMap().get(cycleKey);
        return s != null ? s : new HashSet<>();
    }

    public void setBillPaid(String cycleKey, String billId, boolean paid) {
        Map<String, Set<String>> m = getPaidMap();
        Set<String> s = m.get(cycleKey);
        if (s == null) s = new HashSet<>();
        if (paid) s.add(billId);
        else s.remove(billId);
        m.put(cycleKey, s);
        setPaidMap(m);
    }

    public boolean isBillPaid(String cycleKey, String billId) {
        return getPaidBillIds(cycleKey).contains(billId);
    }

    // --- Reset mode preference ---

    public BillsResetMode getBillsResetMode() {
        return BillsResetMode.safeValueOf(prefs.getString(KEY_BILLS_RESET_MODE, null));
    }

    public void setBillsResetMode(BillsResetMode mode) {
        prefs.edit().putString(KEY_BILLS_RESET_MODE, mode.name()).apply();
    }

    // --- Recovery plan ---

    @Nullable
    public RecoveryPlan getRecoveryPlan() {
        String raw = prefs.getString(KEY_RECOVERY_PLAN, null);
        if (raw == null) return null;
        try {
            return gson.fromJson(raw, RecoveryPlan.class);
        } catch (Exception e) {
            return null;
        }
    }

    public void setRecoveryPlan(RecoveryPlan plan) {
        prefs.edit().putString(KEY_RECOVERY_PLAN, gson.toJson(plan)).apply();
    }

    public void clearRecoveryPlan() {
        prefs.edit().remove(KEY_RECOVERY_PLAN).apply();
    }

    // --- Hero onboarding tooltip ---

    public boolean isHeroTooltipSeen() {
        return prefs.getBoolean(KEY_HERO_TOOLTIP_SEEN, false);
    }

    public void setHeroTooltipSeen() {
        prefs.edit().putBoolean(KEY_HERO_TOOLTIP_SEEN, true).apply();
    }
}
