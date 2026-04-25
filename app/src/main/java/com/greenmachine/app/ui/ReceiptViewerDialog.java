package com.greenmachine.app.ui;

import android.app.Dialog;
import android.content.Context;
import android.graphics.Color;
import android.graphics.drawable.ColorDrawable;
import android.view.LayoutInflater;
import android.view.View;
import android.view.Window;
import android.widget.ImageView;

import androidx.appcompat.app.AlertDialog;

import com.greenmachine.app.R;
import com.greenmachine.app.util.ImageUtil;

public final class ReceiptViewerDialog {
    private ReceiptViewerDialog() {}

    public static void show(Context ctx, String dataUrl) {
        if (dataUrl == null) return;
        View v = LayoutInflater.from(ctx).inflate(R.layout.dialog_receipt_viewer, null);
        ImageView img = v.findViewById(R.id.viewer_image);
        img.setImageBitmap(ImageUtil.dataUrlToBitmap(dataUrl));

        AlertDialog d = new AlertDialog.Builder(ctx, R.style.Theme_GreenMachine_Dialog)
                .setView(v)
                .create();
        Window w = d.getWindow();
        if (w != null) w.setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
        d.show();
    }
}
