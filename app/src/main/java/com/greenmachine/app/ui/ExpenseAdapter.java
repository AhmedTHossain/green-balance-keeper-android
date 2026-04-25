package com.greenmachine.app.ui;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.greenmachine.app.R;
import com.greenmachine.app.data.Expense;
import com.greenmachine.app.util.Format;

import java.util.ArrayList;
import java.util.List;

public class ExpenseAdapter extends RecyclerView.Adapter<ExpenseAdapter.VH> {

    public interface OnSelect { void onSelect(Expense e); }

    private final List<Expense> items = new ArrayList<>();
    private final OnSelect onSelect;

    public ExpenseAdapter(OnSelect onSelect) {
        this.onSelect = onSelect;
    }

    public void submit(List<Expense> next) {
        items.clear();
        if (next != null) items.addAll(next);
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public VH onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_expense, parent, false);
        return new VH(v);
    }

    @Override
    public void onBindViewHolder(@NonNull VH h, int position) {
        Expense e = items.get(position);
        h.icon.setImageResource(e.category.iconRes);
        h.category.setText(e.category.labelRes);
        h.amount.setText("−" + Format.currency(e.amount));
        h.date.setText(Format.relative(e.createdAt));

        if (e.note != null && !e.note.isEmpty()) {
            h.note.setVisibility(View.VISIBLE);
            h.note.setText(e.note);
        } else {
            h.note.setVisibility(View.GONE);
        }
        h.receiptDot.setVisibility(e.receipt != null ? View.VISIBLE : View.GONE);

        h.itemView.setOnClickListener(v -> onSelect.onSelect(e));
    }

    @Override
    public int getItemCount() { return items.size(); }

    static class VH extends RecyclerView.ViewHolder {
        final ImageView icon, receiptDot;
        final TextView category, note, date, amount;

        VH(View v) {
            super(v);
            icon = v.findViewById(R.id.item_icon);
            receiptDot = v.findViewById(R.id.item_receipt_indicator);
            category = v.findViewById(R.id.item_category);
            note = v.findViewById(R.id.item_note);
            date = v.findViewById(R.id.item_date);
            amount = v.findViewById(R.id.item_amount);
        }
    }
}
