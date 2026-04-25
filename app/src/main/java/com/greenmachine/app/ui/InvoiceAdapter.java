package com.greenmachine.app.ui;

import android.content.ContentResolver;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.net.Uri;
import android.os.Build;
import android.os.Handler;
import android.os.Looper;
import android.util.Size;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.greenmachine.app.R;

import java.io.InputStream;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class InvoiceAdapter extends RecyclerView.Adapter<InvoiceAdapter.VH> {

    public interface OnPick { void onPick(Uri uri); }

    private final List<Uri> items = new ArrayList<>();
    private final OnPick onPick;
    private final ExecutorService bg = Executors.newFixedThreadPool(3);
    private final Handler main = new Handler(Looper.getMainLooper());

    public InvoiceAdapter(OnPick onPick) { this.onPick = onPick; }

    public void submit(List<Uri> next) {
        items.clear();
        if (next != null) items.addAll(next);
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public VH onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_invoice_thumb, parent, false);
        return new VH(v);
    }

    @Override
    public void onBindViewHolder(@NonNull VH h, int position) {
        final Uri uri = items.get(position);
        h.thumb.setImageDrawable(null);
        h.boundUri = uri;
        h.itemView.setOnClickListener(v -> onPick.onPick(uri));

        final ContentResolver cr = h.itemView.getContext().getContentResolver();
        bg.execute(() -> {
            final Bitmap b = loadThumb(cr, uri);
            main.post(() -> {
                if (h.boundUri == uri) h.thumb.setImageBitmap(b);
            });
        });
    }

    @Override
    public int getItemCount() { return items.size(); }

    private static Bitmap loadThumb(ContentResolver cr, Uri uri) {
        try {
            if (Build.VERSION.SDK_INT >= 29) {
                return cr.loadThumbnail(uri, new Size(400, 400), null);
            }
            BitmapFactory.Options bounds = new BitmapFactory.Options();
            bounds.inJustDecodeBounds = true;
            try (InputStream in = cr.openInputStream(uri)) {
                BitmapFactory.decodeStream(in, null, bounds);
            }
            int sample = 1;
            while (bounds.outWidth / sample > 800) sample *= 2;
            BitmapFactory.Options opts = new BitmapFactory.Options();
            opts.inSampleSize = sample;
            try (InputStream in = cr.openInputStream(uri)) {
                return BitmapFactory.decodeStream(in, null, opts);
            }
        } catch (Exception e) {
            return null;
        }
    }

    static class VH extends RecyclerView.ViewHolder {
        final ImageView thumb;
        Uri boundUri;

        VH(View v) {
            super(v);
            thumb = v.findViewById(R.id.invoice_thumb);
        }
    }
}
