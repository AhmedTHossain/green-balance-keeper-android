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
import com.greenmachine.app.util.ImageUtil;

import java.util.ArrayList;
import java.util.List;

public class ReceiptAdapter extends RecyclerView.Adapter<ReceiptAdapter.VH> {

    public interface OnOpen { void onOpen(Expense e); }

    private final List<Expense> items = new ArrayList<>();
    private final OnOpen onOpen;

    public ReceiptAdapter(OnOpen onOpen) { this.onOpen = onOpen; }

    public void submit(List<Expense> next) {
        items.clear();
        if (next != null) items.addAll(next);
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public VH onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_receipt, parent, false);
        return new VH(v);
    }

    @Override
    public void onBindViewHolder(@NonNull VH h, int position) {
        Expense e = items.get(position);
        h.thumb.setImageBitmap(ImageUtil.dataUrlToBitmap(e.receipt));
        h.category.setText(e.category.labelRes);
        h.amount.setText(Format.currency(e.amount));
        h.date.setText(Format.shortDate(e.createdAt));
        h.itemView.setOnClickListener(v -> onOpen.onOpen(e));
    }

    @Override
    public int getItemCount() { return items.size(); }

    static class VH extends RecyclerView.ViewHolder {
        final ImageView thumb;
        final TextView category, amount, date;

        VH(View v) {
            super(v);
            thumb = v.findViewById(R.id.receipt_thumb);
            category = v.findViewById(R.id.receipt_category);
            amount = v.findViewById(R.id.receipt_amount);
            date = v.findViewById(R.id.receipt_date);
        }
    }
}
