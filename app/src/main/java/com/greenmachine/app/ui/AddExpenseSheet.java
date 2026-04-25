package com.greenmachine.app.ui;

import android.Manifest;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.net.Uri;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.GridLayout;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.result.ActivityResult;
import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.content.ContextCompat;
import androidx.core.content.FileProvider;

import com.google.android.material.bottomsheet.BottomSheetDialog;
import com.google.android.material.bottomsheet.BottomSheetDialogFragment;
import com.google.android.material.textfield.TextInputEditText;
import com.greenmachine.app.R;
import com.greenmachine.app.data.Category;
import com.greenmachine.app.data.Expense;
import com.greenmachine.app.util.Format;
import com.greenmachine.app.util.Haptics;
import com.greenmachine.app.util.ImageUtil;

import java.io.File;

public class AddExpenseSheet extends BottomSheetDialogFragment {

    public interface OnAdded { void onAdded(Expense e); }

    private OnAdded onAdded;
    private Category selected = Category.Food;
    private String receiptDataUrl;
    private Uri pendingCameraUri;
    private File pendingCameraFile;

    private GridLayout categoryGrid;
    private TextInputEditText amountField;
    private TextInputEditText noteField;
    private View receiptWrap;
    private ImageView receiptImage;
    private View receiptButtons;

    private ActivityResultLauncher<Uri> takePicture;
    private ActivityResultLauncher<Intent> pickInvoice;
    private ActivityResultLauncher<String> requestCameraPermission;

    public void setOnAdded(OnAdded cb) { this.onAdded = cb; }

    @Override
    public int getTheme() {
        return R.style.Theme_GreenMachine_BottomSheet;
    }

    @Override
    public void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        takePicture = registerForActivityResult(
                new ActivityResultContracts.TakePicture(),
                success -> {
                    if (success != null && success && pendingCameraUri != null) {
                        loadReceipt(pendingCameraUri);
                    }
                });

        pickInvoice = registerForActivityResult(
                new ActivityResultContracts.StartActivityForResult(),
                (ActivityResult r) -> {
                    if (r.getResultCode() != android.app.Activity.RESULT_OK || r.getData() == null) return;
                    String s = r.getData().getStringExtra(InvoicePickerActivity.EXTRA_URI);
                    Uri uri = s != null ? Uri.parse(s) : r.getData().getData();
                    if (uri != null) loadReceipt(uri);
                });

        requestCameraPermission = registerForActivityResult(
                new ActivityResultContracts.RequestPermission(),
                granted -> {
                    if (granted) launchCamera();
                    else Toast.makeText(requireContext(),
                            R.string.toast_camera_permission, Toast.LENGTH_SHORT).show();
                });
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater,
                             @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.sheet_add_expense, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View root, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(root, savedInstanceState);
        amountField = root.findViewById(R.id.amount);
        noteField = root.findViewById(R.id.note);
        categoryGrid = root.findViewById(R.id.category_grid);
        receiptWrap = root.findViewById(R.id.receipt_preview_wrap);
        receiptImage = root.findViewById(R.id.receipt_preview);
        receiptButtons = root.findViewById(R.id.receipt_buttons);

        categoryGrid.post(this::buildCategoryTiles);

        root.findViewById(R.id.btn_camera).setOnClickListener(v -> onCameraClicked());
        root.findViewById(R.id.btn_library).setOnClickListener(v -> onLibraryClicked());
        ImageButton clear = root.findViewById(R.id.receipt_clear);
        clear.setOnClickListener(v -> setReceipt(null));

        root.findViewById(R.id.btn_submit).setOnClickListener(v -> submit());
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
        int gap = dp(8);
        int minTile = dp(80);
        int available = categoryGrid.getWidth();
        int columns = Math.max(1, (available + gap) / (minTile + gap));
        categoryGrid.setColumnCount(columns);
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

    private void onCameraClicked() {
        if (ContextCompat.checkSelfPermission(requireContext(), Manifest.permission.CAMERA)
                != PackageManager.PERMISSION_GRANTED) {
            requestCameraPermission.launch(Manifest.permission.CAMERA);
            return;
        }
        launchCamera();
    }

    private void launchCamera() {
        pendingCameraFile = ImageUtil.newCameraFile(requireContext());
        pendingCameraUri = FileProvider.getUriForFile(
                requireContext(),
                requireContext().getPackageName() + ".fileprovider",
                pendingCameraFile);
        takePicture.launch(pendingCameraUri);
    }

    private void onLibraryClicked() {
        pickInvoice.launch(new Intent(requireContext(), InvoicePickerActivity.class));
    }

    private void loadReceipt(Uri uri) {
        try {
            String dataUrl = ImageUtil.uriToDataUrl(requireContext(), uri);
            setReceipt(dataUrl);
        } catch (Exception e) {
            Toast.makeText(requireContext(), R.string.toast_camera_error, Toast.LENGTH_SHORT).show();
        }
    }

    private void setReceipt(@Nullable String dataUrl) {
        this.receiptDataUrl = dataUrl;
        if (dataUrl == null) {
            receiptWrap.setVisibility(View.GONE);
            receiptButtons.setVisibility(View.VISIBLE);
            receiptImage.setImageDrawable(null);
        } else {
            receiptButtons.setVisibility(View.GONE);
            receiptWrap.setVisibility(View.VISIBLE);
            receiptImage.setImageBitmap(ImageUtil.dataUrlToBitmap(dataUrl));
        }
    }

    private void submit() {
        String text = amountField.getText() == null ? "" : amountField.getText().toString().trim();
        double amt = 0;
        try { amt = Double.parseDouble(text); } catch (NumberFormatException ignore) {}
        if (amt <= 0) {
            amountField.requestFocus();
            return;
        }
        String note = noteField.getText() == null ? "" : noteField.getText().toString().trim();
        Expense e = new Expense(
                amt,
                selected,
                note.isEmpty() ? null : note,
                receiptDataUrl,
                Format.nowIso()
        );
        if (onAdded != null) onAdded.onAdded(e);
        Haptics.success(requireContext());
        Toast.makeText(requireContext(),
                getString(R.string.toast_logged, Format.currency(amt), getString(selected.labelRes)),
                Toast.LENGTH_SHORT).show();
        dismiss();
    }
}
