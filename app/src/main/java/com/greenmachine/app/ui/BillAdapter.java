package com.greenmachine.app.ui;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.RecyclerView;

import com.greenmachine.app.R;
import com.greenmachine.app.data.Bill;
import com.greenmachine.app.data.BillsResetMode;
import com.greenmachine.app.data.Paycheck;
import com.greenmachine.app.util.Bills;
import com.greenmachine.app.util.Format;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

public class BillAdapter extends RecyclerView.Adapter<BillAdapter.VH> {

    public interface OnEdit { void onEdit(Bill bill); }
    public interface OnTogglePaid { void onTogglePaid(Bill bill, boolean paid); }

    private final List<Bill> items = new ArrayList<>();
    private final Set<String> paidIds = new HashSet<>();
    private final OnEdit onEdit;
    private final OnTogglePaid onTogglePaid;

    @androidx.annotation.Nullable private Paycheck paycheck;
    @androidx.annotation.Nullable private BillsResetMode resetMode;

    public BillAdapter(OnEdit onEdit, OnTogglePaid onTogglePaid) {
        this.onEdit = onEdit;
        this.onTogglePaid = onTogglePaid;
    }

    public void submit(List<Bill> next, Set<String> paid,
                       Paycheck paycheck, BillsResetMode mode) {
        items.clear();
        if (next != null) items.addAll(next);
        paidIds.clear();
        if (paid != null) paidIds.addAll(paid);
        this.paycheck = paycheck;
        this.resetMode = mode;
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public VH onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_bill, parent, false);
        return new VH(v);
    }

    @Override
    public void onBindViewHolder(@NonNull VH h, int position) {
        Bill b = items.get(position);
        boolean paid = paidIds.contains(b.id);
        h.icon.setImageResource(b.category.iconRes);
        h.name.setText(b.name);
        h.amount.setText(Format.currency(b.amount));
        h.check.setVisibility(paid ? View.VISIBLE : View.GONE);

        int daysUntil = paycheck != null && resetMode != null
                ? Bills.daysUntilDue(b, paycheck, resetMode)
                : 0;

        String label;
        int color;
        if (paid) {
            label = h.itemView.getContext().getString(R.string.label_paid);
            color = ContextCompat.getColor(h.itemView.getContext(), R.color.primary);
        } else if (daysUntil < 0) {
            label = h.itemView.getContext().getString(R.string.label_past_due);
            color = ContextCompat.getColor(h.itemView.getContext(), R.color.destructive);
        } else if (daysUntil == 0) {
            label = h.itemView.getContext().getString(R.string.label_due_today);
            color = ContextCompat.getColor(h.itemView.getContext(), R.color.warning);
        } else if (daysUntil == 1) {
            label = h.itemView.getContext().getString(R.string.label_due_tomorrow);
            color = ContextCompat.getColor(h.itemView.getContext(), R.color.warning);
        } else if (daysUntil <= 7) {
            label = h.itemView.getContext().getString(R.string.label_due_in_days, daysUntil);
            color = ContextCompat.getColor(h.itemView.getContext(), R.color.warning);
        } else {
            label = h.itemView.getContext().getString(R.string.label_day_of_month, b.dueDay);
            color = ContextCompat.getColor(h.itemView.getContext(), R.color.muted_foreground);
        }
        h.dueLabel.setText(label);
        h.dueLabel.setTextColor(color);

        h.itemView.setOnClickListener(v -> onEdit.onEdit(b));
        h.paidToggle.setOnClickListener(v -> onTogglePaid.onTogglePaid(b, !paid));
    }

    @Override
    public int getItemCount() { return items.size(); }

    static class VH extends RecyclerView.ViewHolder {
        final ImageView icon, check;
        final TextView name, dueLabel, amount;
        final View paidToggle;

        VH(View v) {
            super(v);
            icon = v.findViewById(R.id.bill_icon);
            name = v.findViewById(R.id.bill_name);
            dueLabel = v.findViewById(R.id.bill_due_label);
            amount = v.findViewById(R.id.bill_amount);
            paidToggle = v.findViewById(R.id.bill_paid_toggle);
            check = v.findViewById(R.id.bill_paid_check);
        }
    }
}
