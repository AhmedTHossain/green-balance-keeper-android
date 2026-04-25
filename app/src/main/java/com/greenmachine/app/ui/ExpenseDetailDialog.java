package com.greenmachine.app.ui;

import android.app.Dialog;
import android.content.Context;
import android.graphics.Color;
import android.graphics.drawable.ColorDrawable;
import android.view.LayoutInflater;
import android.view.View;
import android.view.Window;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.appcompat.app.AlertDialog;
import androidx.core.content.ContextCompat;

import com.greenmachine.app.R;
import com.greenmachine.app.data.Expense;
import com.greenmachine.app.util.Format;
import com.greenmachine.app.util.ImageUtil;

public final class ExpenseDetailDialog {

    public interface OnDelete { void onDelete(String id); }

    private ExpenseDetailDialog() {}

    public static void show(Context ctx, Expense e, OnDelete onDelete) {
        View view = LayoutInflater.from(ctx).inflate(R.layout.dialog_expense_detail, null);

        ImageView icon = view.findViewById(R.id.detail_icon);
        TextView category = view.findViewById(R.id.detail_category);
        TextView amount = view.findViewById(R.id.detail_amount);
        TextView date = view.findViewById(R.id.detail_date);
        TextView time = view.findViewById(R.id.detail_time);
        View noteWrap = view.findViewById(R.id.detail_note_wrap);
        TextView noteText = view.findViewById(R.id.detail_note);
        View receiptWrap = view.findViewById(R.id.detail_receipt_wrap);
        ImageView receiptImg = view.findViewById(R.id.detail_receipt);
        View noReceipt = view.findViewById(R.id.detail_no_receipt);

        icon.setImageResource(e.category.iconRes);
        category.setText(e.category.labelRes);
        amount.setText("−" + Format.currency(e.amount));
        amount.setTextColor(ContextCompat.getColor(ctx, R.color.foreground));
        date.setText(Format.fullDate(e.createdAt));
        time.setText(Format.fullTime(e.createdAt));

        if (e.note != null && !e.note.isEmpty()) {
            noteWrap.setVisibility(View.VISIBLE);
            noteText.setText(e.note);
        }

        AlertDialog dialog = new AlertDialog.Builder(ctx, R.style.Theme_GreenMachine_Dialog)
                .setView(view)
                .create();

        if (e.receipt != null) {
            receiptWrap.setVisibility(View.VISIBLE);
            noReceipt.setVisibility(View.GONE);
            receiptImg.setImageBitmap(ImageUtil.dataUrlToBitmap(e.receipt));
            receiptWrap.setOnClickListener(v -> ReceiptViewerDialog.show(ctx, e.receipt));
        }

        view.findViewById(R.id.detail_delete).setOnClickListener(v -> {
            onDelete.onDelete(e.id);
            dialog.dismiss();
        });

        Window w = dialog.getWindow();
        if (w != null) {
            w.setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
        }
        dialog.show();
    }
}
