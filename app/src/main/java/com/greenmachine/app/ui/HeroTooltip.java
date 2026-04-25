package com.greenmachine.app.ui;

import android.app.Dialog;
import android.content.Context;
import android.graphics.Color;
import android.graphics.drawable.ColorDrawable;
import android.view.Gravity;
import android.view.LayoutInflater;
import android.view.View;
import android.view.Window;
import android.view.WindowManager;
import android.widget.Button;
import android.widget.TextView;

import androidx.appcompat.app.AlertDialog;

import com.greenmachine.app.R;

public final class HeroTooltip {

    public interface OnDismiss { void onDismiss(); }

    private HeroTooltip() {}

    public static void show(Context ctx, OnDismiss onDismiss) {
        View view = LayoutInflater.from(ctx).inflate(R.layout.dialog_hero_tooltip, null);
        TextView title = view.findViewById(R.id.tooltip_title);
        TextView body = view.findViewById(R.id.tooltip_body);
        Button gotIt = view.findViewById(R.id.tooltip_got_it);

        title.setText(R.string.hero_tooltip_title);
        body.setText(R.string.hero_tooltip_body);

        AlertDialog dialog = new AlertDialog.Builder(ctx, R.style.Theme_GreenMachine_Dialog)
                .setView(view)
                .setCancelable(true)
                .create();

        gotIt.setOnClickListener(v -> {
            dialog.dismiss();
            if (onDismiss != null) onDismiss.onDismiss();
        });

        dialog.setOnDismissListener(d -> {
            if (onDismiss != null) onDismiss.onDismiss();
        });

        Window w = dialog.getWindow();
        if (w != null) {
            w.setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
        }
        dialog.show();
    }
}
