package com.greenmachine.app.ui;

import android.graphics.Rect;
import android.os.Bundle;
import android.view.View;
import android.widget.ImageButton;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.greenmachine.app.R;
import com.greenmachine.app.data.Expense;
import com.greenmachine.app.data.Storage;
import com.greenmachine.app.util.Format;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;

public class ReceiptsActivity extends AppCompatActivity {

    private Storage storage;
    private ReceiptAdapter adapter;

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_receipts);

        storage = new Storage(this);

        ImageButton back = findViewById(R.id.btn_back);
        back.setOnClickListener(v -> finish());

        RecyclerView grid = findViewById(R.id.receipts_grid);
        TextView count = findViewById(R.id.saved_count);
        View emptyState = findViewById(R.id.empty_state);

        adapter = new ReceiptAdapter(e -> ReceiptViewerDialog.show(this, e.receipt));
        grid.setLayoutManager(new GridLayoutManager(this, 2));
        grid.setAdapter(adapter);

        final int gap = Math.round(12 * getResources().getDisplayMetrics().density);
        grid.addItemDecoration(new RecyclerView.ItemDecoration() {
            @Override
            public void getItemOffsets(@NonNull Rect out, @NonNull View view,
                                       @NonNull RecyclerView parent,
                                       @NonNull RecyclerView.State state) {
                int pos = parent.getChildAdapterPosition(view);
                int col = pos % 2;
                out.left = col == 0 ? 0 : gap / 2;
                out.right = col == 0 ? gap / 2 : 0;
                out.bottom = gap;
            }
        });

        List<Expense> withReceipts = loadReceipts();
        count.setText(getString(R.string.label_saved_count, withReceipts.size()));
        if (withReceipts.isEmpty()) {
            emptyState.setVisibility(View.VISIBLE);
            grid.setVisibility(View.GONE);
        } else {
            emptyState.setVisibility(View.GONE);
            grid.setVisibility(View.VISIBLE);
            adapter.submit(withReceipts);
        }
    }

    private List<Expense> loadReceipts() {
        List<Expense> out = new ArrayList<>();
        for (Expense e : storage.getExpenses()) {
            if (e.receipt != null && !e.receipt.isEmpty()) out.add(e);
        }
        Collections.sort(out, new Comparator<Expense>() {
            @Override public int compare(Expense a, Expense b) {
                return Format.parseIso(b.createdAt).compareTo(Format.parseIso(a.createdAt));
            }
        });
        return out;
    }
}
