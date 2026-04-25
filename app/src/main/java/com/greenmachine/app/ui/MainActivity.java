package com.greenmachine.app.ui;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.ImageButton;
import android.widget.TextView;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.splashscreen.SplashScreen;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.greenmachine.app.R;
import com.greenmachine.app.data.Bill;
import com.greenmachine.app.data.Expense;
import com.greenmachine.app.data.Paycheck;
import com.greenmachine.app.data.RecoveryPlan;
import com.greenmachine.app.data.Storage;
import com.greenmachine.app.util.Bills;
import com.greenmachine.app.util.Format;
import com.greenmachine.app.util.SafeToSpend;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.Date;
import java.util.List;

public class MainActivity extends AppCompatActivity {

    private Storage storage;
    private ExpenseAdapter adapter;
    private BalanceHero hero;

    private RecyclerView list;
    private View emptyState;
    private TextView recentCount;
    private Paycheck paycheck;
    private List<Expense> expenses = new ArrayList<>();

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        SplashScreen.installSplashScreen(this);
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        storage = new Storage(this);
        hero = new BalanceHero(findViewById(R.id.hero));

        list = findViewById(R.id.expense_list);
        emptyState = findViewById(R.id.empty_state);
        recentCount = findViewById(R.id.recent_count);

        adapter = new ExpenseAdapter(this::showExpenseDetail);
        list.setLayoutManager(new LinearLayoutManager(this));
        list.setAdapter(adapter);

        ImageButton btnReceipts = findViewById(R.id.btn_receipts);
        ImageButton btnBills = findViewById(R.id.btn_bills);
        ImageButton btnEdit = findViewById(R.id.btn_edit);
        Button btnAdd = findViewById(R.id.btn_add);

        btnReceipts.setOnClickListener(v ->
                startActivity(new Intent(this, ReceiptsActivity.class)));
        btnBills.setOnClickListener(v ->
                startActivity(new Intent(this, BillsActivity.class)));
        btnEdit.setOnClickListener(v -> {
            Intent i = new Intent(this, PaycheckSetupActivity.class);
            i.putExtra(PaycheckSetupActivity.EXTRA_EDIT, true);
            startActivity(i);
        });
        btnAdd.setOnClickListener(v -> showAddExpense());

        hero.setOnBreakdownClick(v -> openBreakdown());
        hero.setOnRecoverClick(v -> openRecoveryPlan(false));
        hero.setOnRecoveryBadgeClick(v -> openRecoveryPlan(true));
    }

    @Override
    protected void onResume() {
        super.onResume();
        paycheck = storage.getPaycheck();
        if (paycheck == null) {
            startActivity(new Intent(this, PaycheckSetupActivity.class));
            finish();
            return;
        }
        expenses = storage.getExpenses();
        expireStalePlanIfNeeded();
        render();
        maybeShowTooltip();
    }

    /** Recovery plan is tied to a specific cycle start. Clear it when cycle flips. */
    private void expireStalePlanIfNeeded() {
        RecoveryPlan plan = storage.getRecoveryPlan();
        if (plan == null || paycheck == null) return;
        if (plan.cycleStartedAt == null || !plan.cycleStartedAt.equals(paycheck.startedAt)) {
            storage.clearRecoveryPlan();
        }
    }

    private void maybeShowTooltip() {
        if (storage.isHeroTooltipSeen()) return;
        findViewById(R.id.hero).post(() ->
                HeroTooltip.show(this, () -> storage.setHeroTooltipSeen()));
    }

    private void render() {
        if (paycheck == null) return;
        List<Expense> cycle = currentCycle(expenses, paycheck);

        List<Bill> bills = storage.getBills();
        double reserved = Bills.totalReserved(bills);

        double total = paycheck.amount;
        double spent = SafeToSpend.spentInCycle(cycle);
        double remainingCash = SafeToSpend.remaining(total, reserved, spent);
        int daysLeft = Format.daysUntil(paycheck.nextPayday);

        RecoveryPlan plan = storage.getRecoveryPlan();

        double safeToday;
        if (plan != null && plan.type == RecoveryPlan.Type.SPREAD) {
            // Under an active plan the daily number is the locked budget,
            // recomputed against current state so overages still surface.
            double rawNow = SafeToSpend.rawToday(total, reserved, spent, daysLeft);
            safeToday = Math.min(plan.dailyBudget, Math.max(0, rawNow));
        } else {
            safeToday = SafeToSpend.safeToday(total, reserved, spent, daysLeft);
        }

        SafeToSpend.Tier tier;
        if (remainingCash < 0 || (daysLeft > 0 && remainingCash / daysLeft < 0)) {
            tier = SafeToSpend.Tier.CRITICAL;
        } else {
            tier = SafeToSpend.tier(safeToday);
        }

        String message = statusMessage(tier, daysLeft);

        hero.bindReserved(reserved, v ->
                startActivity(new Intent(this, BillsActivity.class)));
        hero.bindRecoveryPlan(plan);
        hero.bindSafeToSpend(safeToday, remainingCash, total, spent, daysLeft,
                paycheck.nextPayday, tier, message);

        recentCount.setText(getString(R.string.label_count_cycle, cycle.size()));
        if (cycle.isEmpty()) {
            emptyState.setVisibility(View.VISIBLE);
            list.setVisibility(View.GONE);
        } else {
            emptyState.setVisibility(View.GONE);
            list.setVisibility(View.VISIBLE);
            adapter.submit(cycle);
        }
    }

    private String statusMessage(SafeToSpend.Tier tier, int daysLeft) {
        if (daysLeft <= 0) return getString(R.string.status_payday);
        switch (tier) {
            case CRITICAL: return getString(R.string.hero_status_critical);
            case LOW: return getString(R.string.hero_status_low);
            case OK: return getString(R.string.hero_status_ok);
            case GREAT:
            default: return getString(R.string.hero_status_great);
        }
    }

    private void openBreakdown() {
        if (paycheck == null) return;
        List<Expense> cycle = currentCycle(expenses, paycheck);
        double reserved = Bills.totalReserved(storage.getBills());
        double spent = SafeToSpend.spentInCycle(cycle);
        int daysLeft = Format.daysUntil(paycheck.nextPayday);
        double safe = SafeToSpend.safeToday(paycheck.amount, reserved, spent, daysLeft);

        BreakdownSheet.newInstance(paycheck.amount, reserved, spent, daysLeft, safe)
                .show(getSupportFragmentManager(), "breakdown");
    }

    private void openRecoveryPlan(boolean active) {
        if (paycheck == null) return;
        List<Expense> cycle = currentCycle(expenses, paycheck);
        double reserved = Bills.totalReserved(storage.getBills());
        double spent = SafeToSpend.spentInCycle(cycle);
        int daysLeft = Format.daysUntil(paycheck.nextPayday);

        Date cycleStart = Format.parseIso(paycheck.startedAt);
        int totalCycleDays = SafeToSpend.totalCycleDays(cycleStart, daysLeft);

        double currentDaily = SafeToSpend.rawToday(
                paycheck.amount, reserved, spent, daysLeft);
        // "Spread the pain" = available ÷ days left (always ≥ 0 target)
        double available = SafeToSpend.remaining(paycheck.amount, reserved, spent);
        double newDaily = Math.max(0, available) / Math.max(1, daysLeft);

        double overspent = SafeToSpend.overspentPerDay(
                paycheck.amount, reserved, spent, daysLeft, totalCycleDays);
        double projected = SafeToSpend.projectedEndOfCycle(
                paycheck.amount, reserved, spent, daysLeft, totalCycleDays);
        int daysBroke = SafeToSpend.daysUntilBroke(
                paycheck.amount, reserved, spent, daysLeft, totalCycleDays);

        RecoveryPlanSheet sheet = RecoveryPlanSheet.newInstance(
                currentDaily, newDaily, overspent, projected,
                daysLeft, paycheck.nextPayday, daysBroke,
                paycheck.startedAt, active);

        sheet.setOnLockedIn(plan -> {
            storage.setRecoveryPlan(plan);
            render();
        });
        sheet.setOnCanceled(() -> {
            storage.clearRecoveryPlan();
            render();
        });

        sheet.show(getSupportFragmentManager(), "recovery");
    }

    private void showAddExpense() {
        AddExpenseSheet sheet = new AddExpenseSheet();
        sheet.setOnAdded(this::onExpenseAdded);
        sheet.show(getSupportFragmentManager(), "add");
    }

    private void onExpenseAdded(Expense e) {
        expenses = storage.addExpense(e);
        render();
    }

    private void showExpenseDetail(Expense e) {
        ExpenseDetailDialog.show(this, e, id -> {
            expenses = storage.deleteExpense(id);
            render();
        });
    }

    private static List<Expense> currentCycle(List<Expense> all, Paycheck p) {
        Date start = Format.parseIso(p.startedAt);
        List<Expense> out = new ArrayList<>();
        for (Expense e : all) {
            Date when = Format.parseIso(e.createdAt);
            if (!when.before(start)) out.add(e);
        }
        Collections.sort(out, new Comparator<Expense>() {
            @Override public int compare(Expense a, Expense b) {
                return Format.parseIso(b.createdAt).compareTo(Format.parseIso(a.createdAt));
            }
        });
        return out;
    }
}
