package com.getsub.share;

import android.app.Activity;
import android.content.Intent;
import android.os.Bundle;
import android.widget.Toast;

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
        sharedText = sharedText.trim();

        // v2.6: the share path now asks for a language first (PickerActivity,
        // dialog-themed). ShareActivity itself stays invisible by design.
        Intent picker = new Intent(this, PickerActivity.class);
        picker.putExtra(PickerActivity.EXTRA_SHARED_TEXT, sharedText);
        startActivity(picker);
        finish();
    }
}
