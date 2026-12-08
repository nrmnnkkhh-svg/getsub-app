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
 * v2.6: tiny language picker for the share path. ShareActivity stays
 * invisible (Theme.NoDisplay) and forwards the shared text here; this
 * dialog-themed activity asks which subtitle language to fetch before
 * starting the download service. Cancel = no job, nothing downloaded.
 */
public class PickerActivity extends Activity {

    public static final String EXTRA_SHARED_TEXT = "com.getsub.share.SHARED_TEXT";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        String text = getIntent().getStringExtra(EXTRA_SHARED_TEXT);
        if (text == null || text.trim().length() == 0) {
            finish();
            return;
        }
        final String shared = text.trim();

        int pad = Math.round(24 * getResources().getDisplayMetrics().density);

        LinearLayout box = new LinearLayout(this);
        box.setOrientation(LinearLayout.VERTICAL);
        box.setPadding(pad, pad / 2, pad, 0);

        final EditText langInput = new EditText(this);
        langInput.setSingleLine(true);
        langInput.setText("en");
        langInput.setSelectAllOnFocus(true);
        langInput.setGravity(Gravity.CENTER);
        box.addView(langInput);

        TextView hint = new TextView(this);
        hint.setText("Language code of the track to fetch (en, es, de, ja, ...).\n"
                + "If the video lacks it, the job reports the available languages.");
        hint.setTextSize(12);
        box.addView(hint);

        new AlertDialog.Builder(this)
                .setTitle("GetSub — subtitle language")
                .setMessage(shared)
                .setView(box)
                .setPositiveButton("Fetch", new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface d, int which) {
                        String lang = langInput.getText().toString().trim();
                        if (lang.length() == 0) {
                            lang = "en";
                        }
                        int jobId = JobStore.addJob(PickerActivity.this, shared, lang);
                        Intent si = new Intent(PickerActivity.this, SubtitleDownloadService.class);
                        si.putExtra(SubtitleDownloadService.EXTRA_JOB_ID, jobId);
                        si.putExtra(SubtitleDownloadService.EXTRA_URL, shared);
                        si.putExtra(SubtitleDownloadService.EXTRA_LANG, lang);
                        startForegroundService(si);
                        Toast.makeText(PickerActivity.this,
                                "GetSub: fetching subtitles...", Toast.LENGTH_SHORT).show();
                        finish();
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
}
