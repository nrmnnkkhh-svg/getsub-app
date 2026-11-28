package com.getsub.share;

import android.app.AlertDialog;
import android.content.Context;
import android.content.SharedPreferences;
import android.graphics.Color;
import android.graphics.Typeface;
import android.view.Gravity;
import android.view.View;
import android.widget.EditText;
import android.widget.HorizontalScrollView;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import java.util.Locale;

/**
 * v2.6: shared language chip-row builder used by MainActivity (paste flow)
 * and ShareActivity (share flow picker dialog). Zero-dependency UI in the
 * v2.3 dark palette. The chosen code persists in app-private prefs; the
 * trailing "..." chip opens a prompt accepting any code (e.g. en-US, zh-Hans).
 */
public class LangPicker {

    public static final String[] COMMON =
            {"en", "es", "de", "fr", "ja", "pt", "hi", "ar", "ru", "ko"};

    private static final String PREFS = "getsub_prefs";
    private static final String KEY_LANG = "lang";

    public interface Listener {
        void onLanguage(String code);
    }

    public static String get(Context ctx) {
        SharedPreferences p = ctx.getSharedPreferences(PREFS, Context.MODE_PRIVATE);
        String v = p.getString(KEY_LANG, "en");
        return (v == null || v.trim().isEmpty()) ? "en" : v;
    }

    public static void set(Context ctx, String code) {
        ctx.getSharedPreferences(PREFS, Context.MODE_PRIVATE).edit()
                .putString(KEY_LANG, code).apply();
    }

    public static boolean isCommon(String code) {
        for (String c : COMMON) {
            if (c.equals(code)) return true;
        }
        return false;
    }

    /** Horizontal, scrollable chip row; taps report the code via listener. */
    public static HorizontalScrollView build(final Context ctx, String selected,
                                             final Listener listener) {
        HorizontalScrollView scroll = new HorizontalScrollView(ctx);
        scroll.setHorizontalScrollBarEnabled(false);
        LinearLayout row = new LinearLayout(ctx);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setGravity(Gravity.CENTER_VERTICAL);
        for (final String code : COMMON) {
            row.addView(chip(ctx, code, code.equals(selected), new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    set(ctx, code);
                    listener.onLanguage(code);
                }
            }));
        }
        boolean customSelected = !isCommon(selected);
        row.addView(chip(ctx, customSelected ? selected : "...", customSelected,
                new View.OnClickListener() {
                    @Override
                    public void onClick(View v) {
                        promptCustom(ctx, listener);
                    }
                }));
        scroll.addView(row, new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.WRAP_CONTENT,
                LinearLayout.LayoutParams.WRAP_CONTENT));
        return scroll;
    }

    private static TextView chip(Context ctx, String label, boolean selected,
                                 View.OnClickListener onClick) {
        TextView t = new TextView(ctx);
        t.setText(label.toUpperCase(Locale.ROOT));
        t.setTextSize(12);
        t.setTypeface(null, Typeface.BOLD);
        t.setPadding(dp(ctx, 14), dp(ctx, 8), dp(ctx, 14), dp(ctx, 8));
        t.setBackground(MainActivity.roundRect(
                selected ? MainActivity.C_ACCENT : MainActivity.C_INPUT, dp(ctx, 10)));
        t.setTextColor(selected ? Color.WHITE : MainActivity.C_TEXT2);
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.WRAP_CONTENT,
                LinearLayout.LayoutParams.WRAP_CONTENT);
        lp.setMargins(0, 0, dp(ctx, 6), 0);
        t.setLayoutParams(lp);
        t.setOnClickListener(onClick);
        return t;
    }

    private static void promptCustom(final Context ctx, final Listener listener) {
        final EditText input = new EditText(ctx);
        input.setHint("e.g. en-US, pt-BR, zh-Hans");
        input.setSingleLine(true);
        new AlertDialog.Builder(ctx)
                .setTitle("Subtitle language")
                .setView(input)
                .setPositiveButton("Use", new android.content.DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(android.content.DialogInterface d, int w) {
                        String code = input.getText().toString().trim().toLowerCase(Locale.ROOT);
                        if (code.isEmpty()) {
                            Toast.makeText(ctx, "Enter a language code first",
                                    Toast.LENGTH_SHORT).show();
                            return;
                        }
                        set(ctx, code);
                        listener.onLanguage(code);
                    }
                })
                .setNegativeButton("Cancel", null)
                .show();
    }

    private static int dp(Context c, int v) {
        return Math.round(v * c.getResources().getDisplayMetrics().density);
    }
}
