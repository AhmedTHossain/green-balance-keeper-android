package com.greenmachine.app.ui;

import android.Manifest;
import android.content.ContentUris;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.database.Cursor;
import android.graphics.Rect;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.provider.MediaStore;
import android.view.View;
import android.widget.Button;
import android.widget.ImageButton;
import android.widget.TextView;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.greenmachine.app.R;

import java.util.ArrayList;
import java.util.List;

public class InvoicePickerActivity extends AppCompatActivity {

    public static final String EXTRA_URI = "picked_uri";
    private static final String ALBUM = "Invoice";

    private InvoiceAdapter adapter;
    private RecyclerView grid;
    private View emptyNoAlbum;
    private View emptyNoPerm;
    private TextView count;

    private ActivityResultLauncher<String> permLauncher;

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_invoice_picker);

        ImageButton back = findViewById(R.id.btn_back);
        back.setOnClickListener(v -> finish());

        grid = findViewById(R.id.invoices_grid);
        emptyNoAlbum = findViewById(R.id.empty_no_album);
        emptyNoPerm = findViewById(R.id.empty_no_perm);
        count = findViewById(R.id.invoice_count);

        adapter = new InvoiceAdapter(this::returnPicked);
        grid.setLayoutManager(new GridLayoutManager(this, 3));
        grid.setAdapter(adapter);

        final int gap = Math.round(8 * getResources().getDisplayMetrics().density);
        grid.addItemDecoration(new RecyclerView.ItemDecoration() {
            @Override
            public void getItemOffsets(@NonNull Rect out, @NonNull View view,
                                       @NonNull RecyclerView parent,
                                       @NonNull RecyclerView.State state) {
                int pos = parent.getChildAdapterPosition(view);
                int col = pos % 3;
                out.left = col == 0 ? 0 : gap / 2;
                out.right = col == 2 ? 0 : gap / 2;
                out.bottom = gap;
            }
        });

        Button grant = findViewById(R.id.btn_grant);
        grant.setOnClickListener(v -> permLauncher.launch(requiredPermission()));

        permLauncher = registerForActivityResult(
                new ActivityResultContracts.RequestPermission(),
                granted -> {
                    if (granted) loadAlbum();
                    else showPermEmpty();
                });

        String perm = requiredPermission();
        if (ContextCompat.checkSelfPermission(this, perm) == PackageManager.PERMISSION_GRANTED) {
            loadAlbum();
        } else {
            permLauncher.launch(perm);
        }
    }

    private void returnPicked(Uri uri) {
        Intent res = new Intent();
        res.setData(uri);
        res.putExtra(EXTRA_URI, uri.toString());
        setResult(RESULT_OK, res);
        finish();
    }

    private static String requiredPermission() {
        return Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU
                ? Manifest.permission.READ_MEDIA_IMAGES
                : Manifest.permission.READ_EXTERNAL_STORAGE;
    }

    private void loadAlbum() {
        List<Uri> uris = new ArrayList<>();
        Uri baseUri = MediaStore.Images.Media.EXTERNAL_CONTENT_URI;
        String[] proj = { MediaStore.Images.Media._ID };
        String sel = MediaStore.Images.Media.BUCKET_DISPLAY_NAME + " LIKE ?";
        String[] args = { ALBUM };
        String sort = MediaStore.Images.Media.DATE_ADDED + " DESC";

        try (Cursor c = getContentResolver().query(baseUri, proj, sel, args, sort)) {
            if (c != null) {
                int idCol = c.getColumnIndexOrThrow(MediaStore.Images.Media._ID);
                while (c.moveToNext()) {
                    long id = c.getLong(idCol);
                    uris.add(ContentUris.withAppendedId(baseUri, id));
                }
            }
        }

        count.setText(getString(R.string.label_invoice_count, uris.size()));
        emptyNoPerm.setVisibility(View.GONE);
        if (uris.isEmpty()) {
            emptyNoAlbum.setVisibility(View.VISIBLE);
            grid.setVisibility(View.GONE);
        } else {
            emptyNoAlbum.setVisibility(View.GONE);
            grid.setVisibility(View.VISIBLE);
            adapter.submit(uris);
        }
    }

    private void showPermEmpty() {
        emptyNoAlbum.setVisibility(View.GONE);
        grid.setVisibility(View.GONE);
        emptyNoPerm.setVisibility(View.VISIBLE);
        count.setText(getString(R.string.label_invoice_count, 0));
    }
}
