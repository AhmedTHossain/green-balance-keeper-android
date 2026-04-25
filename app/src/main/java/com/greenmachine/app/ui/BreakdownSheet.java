package com.greenmachine.app.ui;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import com.google.android.material.bottomsheet.BottomSheetDialogFragment;
import com.greenmachine.app.R;
import com.greenmachine.app.util.Format;

public class BreakdownSheet extends BottomSheetDialogFragment {

    private static final String ARG_PAYCHECK = "paycheck";
    private static final String ARG_RESERVED = "reserved";
    private static final String ARG_SPENT = "spent";
    private static final String ARG_DAYS = "days";
    private static final String ARG_SAFE = "safe";

    public static BreakdownSheet newInstance(double paycheck, double reserved, double spent,
                                             int daysLeft, double safeToday) {
        BreakdownSheet s = new BreakdownSheet();
        Bundle b = new Bundle();
        b.putDouble(ARG_PAYCHECK, paycheck);
        b.putDouble(ARG_RESERVED, reserved);
        b.putDouble(ARG_SPENT, spent);
        b.putInt(ARG_DAYS, daysLeft);
        b.putDouble(ARG_SAFE, safeToday);
        s.setArguments(b);
        return s;
    }

    @Override
    public int getTheme() { return R.style.Theme_GreenMachine_BottomSheet; }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.sheet_breakdown, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        Bundle a = getArguments() == null ? new Bundle() : getArguments();
        double paycheck = a.getDouble(ARG_PAYCHECK);
        double reserved = a.getDouble(ARG_RESERVED);
        double spent = a.getDouble(ARG_SPENT);
        int days = a.getInt(ARG_DAYS);
        double safe = a.getDouble(ARG_SAFE);
        double available = paycheck - reserved - spent;

        ((TextView) view.findViewById(R.id.bd_paycheck))
                .setText("+ " + Format.currency(paycheck));
        ((TextView) view.findViewById(R.id.bd_reserved))
                .setText("− " + Format.currency(reserved));
        ((TextView) view.findViewById(R.id.bd_spent))
                .setText("− " + Format.currency(spent));
        ((TextView) view.findViewById(R.id.bd_available))
                .setText(Format.currency(available));
        ((TextView) view.findViewById(R.id.bd_divide))
                .setText(getString(R.string.breakdown_divide, Math.max(1, days)));
        ((TextView) view.findViewById(R.id.bd_result))
                .setText(getString(R.string.recovery_per_day, Format.currency(Math.max(0, safe))));
    }
}
