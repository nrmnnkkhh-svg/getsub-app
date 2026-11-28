package com.getsub.share;

import android.app.Activity;
import android.content.Intent;
import android.graphics.Color;
import android.graphics.Typeface;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.Gravity;
import android.view.View;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

/**
 * v2.6: the share entry point now shows a tiny language-picker dialog before
 * starting the job (v2.0–v2.5: invisible Theme.NoDisplay pass-through, always
 * 'en'). The translucent theme keeps it feeling like a dialog floating over
 * whatever app the share came from. Cancel = no job at all.
 */
public class ShareActivity extends Activity {

    private String lang;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        String sharedText = null;
        Intent in = getIntent();
        if (in != null && Intent.ACTION_SEND.equals(in.getAction())) {
            sharedText = in.getStringExtra(Intent.EXTRA_TEXT);
        }
        if (sharedText == null || sharedText.trim().length() == 0) {
            Toast.makeText(this, "GetSub: no link found in share", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }
        final String url = sharedText.trim();
        lang = LangPicker.get(this);

        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setGravity(Gravity.CENTER);
        root.setPadding(dp(32), dp(32), dp(32), dp(32));

        LinearLayout card = new LinearLayout(this);
        card.setOrientation(LinearLayout.VERTICAL);
        card.setBackground(MainActivity.roundRect(MainActivity.C_SURFACE, dp(16)));
        card.setPadding(dp(20), dp(20), dp(20), dp(20));

        TextView title = new TextView(this);
        title.setText("GetSub — language");
        title.setTextColor(MainActivity.C_TEXT1);
        title.setTextSize(17);
        title.setTypeface(null, Typeface.BOLD);
        card.addView(title);

        TextView link = new TextView(this);
        link.setText(url);
        link.setTextColor(MainActivity.C_TEXT2);
        link.setTextSize(12);
        link.setSingleLine(true);
        link.setEllipsize(TextUtils.TruncateAt.MIDDLE);
        LinearLayout.LayoutParams linkLp = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        linkLp.setMargins(0, dp(6), 0, dp(12));
        card.addView(link, linkLp);

        final LinearLayout chipHost = new LinearLayout(this);
        chipHost.setOrientation(LinearLayout.HORIZONTAL);
        card.addView(chipHost, new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT));
        rebuildChips(chipHost);

        LinearLayout buttons = new LinearLayout(this);
        buttons.setOrientation(LinearLayout.HORIZONTAL);
        buttons.setGravity(Gravity.END);
        LinearLayout.LayoutParams btnLp = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        btnLp.setMargins(0, dp(16), 0, 0);

        Button cancel = new Button(this);
        cancel.setText("Cancel");
        cancel.setAllCaps(false);
        cancel.setTextColor(MainActivity.C_TEXT2);
        cancel.setBackground(MainActivity.roundRect(MainActivity.C_INPUT, dp(10)));
        cancel.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                finish();
            }
        });
        LinearLayout.LayoutParams cancelLp = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.WRAP_CONTENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        cancelLp.setMargins(0, 0, dp(8), 0);
        buttons.addView(cancel, cancelLp);

        Button get = new Button(this);
        get.setText("Get");
        get.setAllCaps(false);
        get.setTextColor(Color.WHITE);
        get.setTypeface(null, Typeface.BOLD);
        get.setBackground(MainActivity.roundRect(MainActivity.C_ACCENT, dp(10)));
        get.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                startJob(url);
            }
        });
        buttons.addView(get, new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.WRAP_CONTENT, LinearLayout.LayoutParams.WRAP_CONTENT));
        card.addView(buttons, btnLp);

        root.addView(card, new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT));
        setContentView(root);
    }

    private void rebuildChips(final LinearLayout host) {
        host.removeAllViews();
        host.addView(LangPicker.build(this, lang, new LangPicker.Listener() {
            @Override
            public void onLanguage(String code) {
                lang = code;
                rebuildChips(host);
            }
        }));
    }

    private void startJob(String url) {
        int jobId = JobStore.addJob(this, url, lang);
        Intent si = new Intent(this, SubtitleDownloadService.class);
        si.putExtra(SubtitleDownloadService.EXTRA_JOB_ID, jobId);
        si.putExtra(SubtitleDownloadService.EXTRA_URL, url);
        si.putExtra(SubtitleDownloadService.EXTRA_LANG, lang);
        startForegroundService(si);
        Toast.makeText(this, "GetSub: fetching subtitles...", Toast.LENGTH_SHORT).show();
        finish();
    }

    private int dp(int v) {
        return Math.round(v * getResources().getDisplayMetrics().density);
    }
}
