package com.getsub.share;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.DialogInterface;
import android.content.Intent;
import android.os.Bundle;
import android.view.Gravity;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

/**
 * Share-sheet entry point. v2.6: instead of being fully invisible and always
 * fetching English, shows a tiny language picker dialog over the sharing app
 * (translucent theme in the manifest). One tap ("Get") starts the background
 * job; Cancel / back aborts without creating a job. The chosen language is
 * remembered in SharedPreferences and reused as the next default.
 */
public class ShareActivity extends Activity {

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
        final String text = sharedText.trim();

        String lastLang = getSharedPreferences("getsub", MODE_PRIVATE).getString("lang", "en");

        final EditText langInput = new EditText(this);
        langInput.setText(lastLang);
        langInput.setSingleLine(true);
        langInput.setGravity(Gravity.CENTER);
        TextView label = new TextView(this);
        label.setText("Language code:");
        label.setPadding(0, 0, 24, 0);
        LinearLayout box = new LinearLayout(this);
        box.setOrientation(LinearLayout.HORIZONTAL);
        box.setPadding(48, 24, 48, 0);
        box.addView(label);
        box.addView(langInput, new LinearLayout.LayoutParams(
                0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f));

        new AlertDialog.Builder(this)
                .setTitle("GetSub")
                .setMessage("Fetch subtitles for:\n"
                        + (text.length() > 90 ? text.substring(0, 90) + "\u2026" : text))
                .setView(box)
                .setPositiveButton("Get", new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface d, int which) {
                        String lang = langInput.getText().toString().trim();
                        if (lang.isEmpty()) lang = "en";
                        getSharedPreferences("getsub", MODE_PRIVATE)
                                .edit().putString("lang", lang).apply();
                        startJob(text, lang);
                    }
                })
                .setNegativeButton("Cancel", new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface d, int which) {
                        finish();
                    }
                })
                .setOnCancelListener(new DialogInterface.OnCancelListener() {
                    @Override
                    public void onCancel(DialogInterface d) {
                        finish();
                    }
                })
                .show();
    }

    private void startJob(String sharedText, String lang) {
        int jobId = JobStore.addJob(this, sharedText, lang);

        Intent serviceIntent = new Intent(this, SubtitleDownloadService.class);
        serviceIntent.putExtra(SubtitleDownloadService.EXTRA_JOB_ID, jobId);
        serviceIntent.putExtra(SubtitleDownloadService.EXTRA_URL, sharedText);
        serviceIntent.putExtra(SubtitleDownloadService.EXTRA_LANG, lang);
        startForegroundService(serviceIntent);

        Toast.makeText(this, "GetSub: fetching subtitles...", Toast.LENGTH_SHORT).show();
        finish();
    }
}
