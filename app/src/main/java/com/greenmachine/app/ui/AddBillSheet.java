package com.greenmachine.app.ui;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.GridLayout;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.content.ContextCompat;

import com.google.android.material.bottomsheet.BottomSheetDialog;
import com.google.android.material.bottomsheet.BottomSheetDialogFragment;
import com.google.android.material.textfield.TextInputEditText;
import com.greenmachine.app.R;
import com.greenmachine.app.data.Bill;
import com.greenmachine.app.data.Category;
import com.greenmachine.app.util.Format;
import com.greenmachine.app.util.Haptics;

public class AddBillSheet extends BottomSheetDialogFragment {

    public interface OnSaved { void onSaved(Bill b); }
    public interface OnDeleted { void onDeleted(String id); }

    private static final String ARG_BILL_ID = "billId";
    private static final String ARG_NAME = "name";
    private static final String ARG_AMOUNT = "amount";
    private static final String ARG_DUE_DAY = "dueDay";
    private static final String ARG_CATEGORY = "category";

    private OnSaved onSaved;
    private OnDeleted onDeleted;
    private Category selected = Category.Bills;

    private GridLayout categoryGrid;
    private TextInputEditText nameField;
    private TextInputEditText amountField;
    private TextInputEditText dueDayField;

    @Nullable private String existingId;

    public void setOnSaved(OnSaved cb) { this.onSaved = cb; }
    public void setOnDeleted(OnDeleted cb) { this.onDeleted = cb; }

    public static AddBillSheet forEdit(Bill bill) {
        AddBillSheet s = new AddBillSheet();
        Bundle b = new Bundle();
        b.putString(ARG_BILL_ID, bill.id);
        b.putString(ARG_NAME, bill.name);
        b.putDouble(ARG_AMOUNT, bill.amount);
        b.putInt(ARG_DUE_DAY, bill.dueDay);
        b.putString(ARG_CATEGORY, bill.category.name());
        s.setArguments(b);
        return s;
    }

    @Override
    public int getTheme() {
        return R.style.Theme_GreenMachine_BottomSheet;
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater,
                             @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.sheet_add_bill, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View root, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(root, savedInstanceState);
        nameField = root.findViewById(R.id.bill_name);
        amountField = root.findViewById(R.id.bill_amount);
        dueDayField = root.findViewById(R.id.bill_due_day);
        categoryGrid = root.findViewById(R.id.category_grid);

        TextView title = root.findViewById(R.id.sheet_title);
        Button submit = root.findViewById(R.id.btn_submit);
        Button delete = root.findViewById(R.id.btn_delete);

        Bundle args = getArguments();
        if (args != null && args.getString(ARG_BILL_ID) != null) {
            existingId = args.getString(ARG_BILL_ID);
            nameField.setText(args.getString(ARG_NAME));
            amountField.setText(Format.currencyPlain(args.getDouble(ARG_AMOUNT)));
            dueDayField.setText(String.valueOf(args.getInt(ARG_DUE_DAY)));
            selected = Category.safeValueOf(args.getString(ARG_CATEGORY));
            title.setText(R.string.sheet_edit_bill);
            delete.setVisibility(View.VISIBLE);
            delete.setOnClickListener(v -> {
                if (onDeleted != null) onDeleted.onDeleted(existingId);
                Haptics.impact(requireContext(), Haptics.Impact.MEDIUM);
                dismiss();
            });
        }

        buildCategoryTiles();
        submit.setOnClickListener(v -> submit());
    }

    @Override
    public void onStart() {
        super.onStart();
        BottomSheetDialog d = (BottomSheetDialog) getDialog();
        if (d != null) {
            View bottomSheet = d.findViewById(com.google.android.material.R.id.design_bottom_sheet);
            if (bottomSheet != null) {
                bottomSheet.getLayoutParams().height = ViewGroup.LayoutParams.MATCH_PARENT;
                d.getBehavior().setState(com.google.android.material.bottomsheet.BottomSheetBehavior.STATE_EXPANDED);
                d.getBehavior().setSkipCollapsed(true);
            }
        }
    }

    private void buildCategoryTiles() {
        categoryGrid.removeAllViews();
        LayoutInflater inflater = LayoutInflater.from(requireContext());
        Category[] all = Category.values();
        int columns = 4;
        for (int i = 0; i < all.length; i++) {
            Category c = all[i];
            View tile = inflater.inflate(R.layout.item_category_tile, categoryGrid, false);
            int col = i % columns;
            int row = i / columns;
            GridLayout.LayoutParams lp = new GridLayout.LayoutParams(
                    GridLayout.spec(row, 1, GridLayout.FILL, 0f),
                    GridLayout.spec(col, 1, GridLayout.FILL, 1f));
            lp.width = 0;
            lp.height = ViewGroup.LayoutParams.WRAP_CONTENT;
            if (col > 0) lp.setMarginStart(dp(8));
            if (row > 0) lp.topMargin = dp(8);
            tile.setLayoutParams(lp);

            ImageView icon = tile.findViewById(R.id.tile_icon);
            TextView label = tile.findViewById(R.id.tile_label);
            icon.setImageResource(c.iconRes);
            label.setText(c.labelRes);

            tile.setOnClickListener(v -> {
                selected = c;
                updateCategoryStyles();
                Haptics.impact(requireContext(), Haptics.Impact.LIGHT);
            });
            categoryGrid.addView(tile);
        }
        updateCategoryStyles();
    }

    private void updateCategoryStyles() {
        for (int i = 0; i < categoryGrid.getChildCount(); i++) {
            View tile = categoryGrid.getChildAt(i);
            Category c = Category.values()[i];
            boolean active = c == selected;
            tile.setSelected(active);
            ImageView icon = tile.findViewById(R.id.tile_icon);
            TextView label = tile.findViewById(R.id.tile_label);
            int tint = active
                    ? ContextCompat.getColor(requireContext(), R.color.primary)
                    : ContextCompat.getColor(requireContext(), R.color.muted_foreground);
            icon.setColorFilter(tint);
            label.setTextColor(tint);
        }
    }

    private int dp(int v) {
        return Math.round(v * getResources().getDisplayMetrics().density);
    }

    private void submit() {
        String name = nameField.getText() == null ? "" : nameField.getText().toString().trim();
        String amountText = amountField.getText() == null ? "" : amountField.getText().toString().trim();
        String dayText = dueDayField.getText() == null ? "" : dueDayField.getText().toString().trim();

        if (name.isEmpty()) {
            nameField.requestFocus();
            return;
        }
        double amt;
        try { amt = Double.parseDouble(amountText); } catch (NumberFormatException e) { amt = 0; }
        if (amt <= 0) {
            amountField.requestFocus();
            return;
        }
        int day;
        try { day = Integer.parseInt(dayText); } catch (NumberFormatException e) { day = 0; }
        if (day < 1 || day > 31) {
            dueDayField.requestFocus();
            return;
        }

        Bill b;
        if (existingId != null) {
            b = new Bill();
            b.id = existingId;
            b.name = name;
            b.amount = amt;
            b.dueDay = day;
            b.category = selected;
            b.createdAt = Format.nowIso();
        } else {
            b = new Bill(name, amt, day, selected, Format.nowIso());
        }
        if (onSaved != null) onSaved.onSaved(b);
        Haptics.success(requireContext());
        dismiss();
    }
}
