package com.greenmachine.app.ui;

import android.content.Context;
import android.view.View;
import android.widget.Button;
import android.widget.ProgressBar;
import android.widget.TextView;

import androidx.core.content.ContextCompat;

import com.greenmachine.app.R;
import com.greenmachine.app.data.RecoveryPlan;
import com.greenmachine.app.util.Format;
import com.greenmachine.app.util.SafeToSpend;

public final class BalanceHero {

    public enum Status { GREAT, OK, WARNING, OVER }

    private final View root;
    private final View tapZone;
    private final TextView dailyAmount;
    private final TextView subtitle;
    private final ProgressBar progress;
    private final TextView spent, pct, status, days, payday, remaining, ofTotal, reserved, recoveryBadge;
    private final View dot;
    private final Button ctaRecover;

    public BalanceHero(View root) {
        this.root = root;
        this.tapZone = root.findViewById(R.id.hero_tap_zone);
        this.dailyAmount = root.findViewById(R.id.hero_daily_amount);
        this.subtitle = root.findViewById(R.id.hero_subtitle);
        this.progress = root.findViewById(R.id.hero_progress);
        this.spent = root.findViewById(R.id.hero_spent);
        this.pct = root.findViewById(R.id.hero_pct);
        this.dot = root.findViewById(R.id.hero_dot);
        this.status = root.findViewById(R.id.hero_status);
        this.days = root.findViewById(R.id.hero_days);
        this.payday = root.findViewById(R.id.hero_payday);
        this.remaining = root.findViewById(R.id.hero_remaining);
        this.ofTotal = root.findViewById(R.id.hero_of_total);
        this.reserved = root.findViewById(R.id.hero_reserved);
        this.ctaRecover = root.findViewById(R.id.hero_cta_recover);
        this.recoveryBadge = root.findViewById(R.id.hero_recovery_badge);
    }

    public void setOnBreakdownClick(View.OnClickListener l) {
        tapZone.setOnClickListener(l);
    }

    public void setOnRecoverClick(View.OnClickListener l) {
        ctaRecover.setOnClickListener(l);
    }

    public void setOnRecoveryBadgeClick(View.OnClickListener l) {
        recoveryBadge.setOnClickListener(l);
    }

    public void bindReserved(double reservedAmount, View.OnClickListener onClick) {
        if (reservedAmount > 0) {
            reserved.setVisibility(View.VISIBLE);
            reserved.setText(root.getContext().getString(
                    R.string.label_reserved_bills_hero, Format.currency(reservedAmount)));
            reserved.setOnClickListener(onClick);
        } else {
            reserved.setVisibility(View.GONE);
            reserved.setOnClickListener(null);
        }
    }

    public void bindRecoveryPlan(RecoveryPlan plan) {
        if (plan == null) {
            recoveryBadge.setVisibility(View.GONE);
            return;
        }
        recoveryBadge.setVisibility(View.VISIBLE);
        recoveryBadge.setText(root.getContext().getString(
                R.string.recovery_badge, Format.currency(plan.dailyBudget)));
    }

    /**
     * @param safeToday     daily-safe value; pass the plan's locked budget if a recovery plan is active
     * @param remainingCash paycheck − reserved − spent
     * @param total         paycheck amount
     * @param spentAmount   cycle spend (excluding bill-derived)
     * @param daysLeft      days until next payday
     * @param nextPayday    ISO date
     * @param tier          tier for the safe-to-spend value
     * @param message       status sentence
     */
    public void bindSafeToSpend(double safeToday, double remainingCash, double total,
                                double spentAmount, int daysLeft, String nextPayday,
                                SafeToSpend.Tier tier, String message) {
        Context ctx = root.getContext();

        int colorRes = tierColor(tier);
        dailyAmount.setText(Format.currency(Math.max(0, safeToday)));
        dailyAmount.setTextColor(ContextCompat.getColor(ctx, colorRes));

        if (daysLeft <= 0) {
            subtitle.setText(R.string.hero_subtitle_payday);
        } else {
            subtitle.setText(ctx.getString(R.string.hero_subtitle_remaining,
                    Format.currency(Math.max(0, remainingCash)), daysLeft));
        }

        int pctInt = total > 0
                ? Math.max(0, Math.min(100, (int) Math.round(remainingCash / total * 100.0)))
                : 0;
        progress.setProgress(pctInt);
        progress.setProgressDrawable(ContextCompat.getDrawable(ctx,
                tier == SafeToSpend.Tier.CRITICAL ? R.drawable.bg_progress_danger
                        : tier == SafeToSpend.Tier.LOW ? R.drawable.bg_progress_warning
                        : R.drawable.bg_progress_track));

        spent.setText(ctx.getString(R.string.label_spent, Format.currency(spentAmount)));
        pct.setText(ctx.getString(R.string.label_pct_left, pctInt));

        dot.setBackgroundResource(
                tier == SafeToSpend.Tier.CRITICAL ? R.drawable.bg_pill_dot_danger
                        : tier == SafeToSpend.Tier.LOW ? R.drawable.bg_pill_dot_warning
                        : R.drawable.bg_pill_dot_primary);

        status.setText(message);
        status.setTextColor(ContextCompat.getColor(ctx, colorRes));

        days.setText(String.valueOf(Math.max(0, daysLeft)));
        payday.setText(ctx.getString(R.string.label_pays_on, Format.payday(nextPayday)));

        remaining.setText(Format.currency(remainingCash));
        remaining.setTextColor(ContextCompat.getColor(ctx,
                remainingCash < 0 ? R.color.destructive : R.color.foreground));
        ofTotal.setText(ctx.getString(R.string.label_of_total, Format.currency(total)));

        // CTA shown only when critical and no recovery plan already bound
        boolean showCta = tier == SafeToSpend.Tier.CRITICAL
                && recoveryBadge.getVisibility() != View.VISIBLE;
        ctaRecover.setVisibility(showCta ? View.VISIBLE : View.GONE);
    }

    private static int tierColor(SafeToSpend.Tier tier) {
        switch (tier) {
            case CRITICAL: return R.color.destructive;
            case LOW: return R.color.warning;
            case OK: return R.color.warning;
            case GREAT:
            default: return R.color.primary;
        }
    }

    // --- Legacy status enum mapping (kept for compat if referenced elsewhere) ---

    public static SafeToSpend.Tier tierFromStatus(Status s) {
        switch (s) {
            case OVER: return SafeToSpend.Tier.CRITICAL;
            case WARNING: return SafeToSpend.Tier.LOW;
            case OK: return SafeToSpend.Tier.OK;
            case GREAT:
            default: return SafeToSpend.Tier.GREAT;
        }
    }
}
