package com.greenmachine.app.ui;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import com.google.android.material.bottomsheet.BottomSheetDialogFragment;
import com.greenmachine.app.R;
import com.greenmachine.app.data.RecoveryPlan;
import com.greenmachine.app.util.Format;
import com.greenmachine.app.util.Haptics;

public class RecoveryPlanSheet extends BottomSheetDialogFragment {

    public interface OnLockedIn { void onLockedIn(RecoveryPlan plan); }
    public interface OnCanceled { void onCanceled(); }

    private static final String ARG_CURRENT_DAILY = "currentDaily";
    private static final String ARG_NEW_DAILY = "newDaily";
    private static final String ARG_OVERSPENT = "overspent";
    private static final String ARG_PROJECTED = "projected";
    private static final String ARG_DAYS_LEFT = "daysLeft";
    private static final String ARG_PAYDAY_ISO = "paydayIso";
    private static final String ARG_DAYS_BROKE = "daysBroke";
    private static final String ARG_CYCLE_START = "cycleStart";
    private static final String ARG_ACTIVE = "active";

    private OnLockedIn onLockedIn;
    private OnCanceled onCanceled;

    public static RecoveryPlanSheet newInstance(double currentDaily, double newDaily,
                                                double overspentPerDay, double projectedShortfall,
                                                int daysLeft, String paydayIso, int daysUntilBroke,
                                                String cycleStartIso, boolean active) {
        RecoveryPlanSheet s = new RecoveryPlanSheet();
        Bundle b = new Bundle();
        b.putDouble(ARG_CURRENT_DAILY, currentDaily);
        b.putDouble(ARG_NEW_DAILY, newDaily);
        b.putDouble(ARG_OVERSPENT, overspentPerDay);
        b.putDouble(ARG_PROJECTED, projectedShortfall);
        b.putInt(ARG_DAYS_LEFT, daysLeft);
        b.putString(ARG_PAYDAY_ISO, paydayIso);
        b.putInt(ARG_DAYS_BROKE, daysUntilBroke);
        b.putString(ARG_CYCLE_START, cycleStartIso);
        b.putBoolean(ARG_ACTIVE, active);
        s.setArguments(b);
        return s;
    }

    public void setOnLockedIn(OnLockedIn l) { this.onLockedIn = l; }
    public void setOnCanceled(OnCanceled l) { this.onCanceled = l; }

    @Override
    public int getTheme() { return R.style.Theme_GreenMachine_BottomSheet; }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.sheet_recovery_plan, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        Bundle a = getArguments() == null ? new Bundle() : getArguments();
        double currentDaily = a.getDouble(ARG_CURRENT_DAILY);
        double newDaily = a.getDouble(ARG_NEW_DAILY);
        double overspent = a.getDouble(ARG_OVERSPENT);
        double projected = a.getDouble(ARG_PROJECTED);
        int daysLeft = a.getInt(ARG_DAYS_LEFT);
        String paydayIso = a.getString(ARG_PAYDAY_ISO);
        int daysBroke = a.getInt(ARG_DAYS_BROKE);
        String cycleStart = a.getString(ARG_CYCLE_START);
        boolean active = a.getBoolean(ARG_ACTIVE);

        TextView mirrorBody = view.findViewById(R.id.rp_mirror_body);
        if (daysBroke >= 0 && daysBroke < daysLeft) {
            int daysBefore = Math.max(1, daysLeft - daysBroke);
            mirrorBody.setText(getString(R.string.recovery_mirror_body,
                    Format.currency(overspent), daysBefore, Format.payday(paydayIso)));
        } else {
            mirrorBody.setText(getString(R.string.recovery_mirror_body_safe,
                    Format.currency(overspent),
                    Format.currency(Math.abs(Math.min(0, projected))),
                    Format.payday(paydayIso)));
        }

        ((TextView) view.findViewById(R.id.rp_overspent))
                .setText(Format.currency(overspent) + "/day");
        ((TextView) view.findViewById(R.id.rp_projected))
                .setText(Format.currency(Math.min(0, projected)));

        ((TextView) view.findViewById(R.id.rp_option_body))
                .setText(getString(R.string.recovery_option_body, Math.max(1, daysLeft)));

        ((TextView) view.findViewById(R.id.rp_before))
                .setText(getString(R.string.recovery_per_day, Format.currency(Math.max(0, currentDaily))));
        ((TextView) view.findViewById(R.id.rp_after))
                .setText(getString(R.string.recovery_per_day, Format.currency(Math.max(0, newDaily))));

        Button lockIn = view.findViewById(R.id.rp_lock_in);
        Button cancel = view.findViewById(R.id.rp_cancel);

        lockIn.setOnClickListener(v -> {
            RecoveryPlan plan = new RecoveryPlan(
                    RecoveryPlan.Type.SPREAD,
                    Math.max(0, newDaily),
                    cycleStart,
                    Format.nowIso()
            );
            Haptics.success(requireContext());
            Toast.makeText(requireContext(), R.string.recovery_toast_locked,
                    Toast.LENGTH_SHORT).show();
            if (onLockedIn != null) onLockedIn.onLockedIn(plan);
            dismiss();
        });

        if (active) {
            cancel.setVisibility(View.VISIBLE);
            cancel.setOnClickListener(v -> {
                Haptics.impact(requireContext(), Haptics.Impact.LIGHT);
                Toast.makeText(requireContext(), R.string.recovery_toast_canceled,
                        Toast.LENGTH_SHORT).show();
                if (onCanceled != null) onCanceled.onCanceled();
                dismiss();
            });
        }
    }
}
