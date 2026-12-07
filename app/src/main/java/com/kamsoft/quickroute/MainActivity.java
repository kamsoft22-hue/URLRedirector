package com.kamsoft.quickroute;

import android.app.Activity;
import android.os.Bundle;
import android.content.Intent;
import android.content.ActivityNotFoundException;
import android.net.Uri;
import android.view.Gravity;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;
import android.graphics.Color;

import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class MainActivity extends Activity {

    private static final String WORKER_URL =
        "https://wild-fire-8ac0.kamsoft22.workers.dev/view";
    private static final String CHROME_PACKAGE = "com.android.chrome";

    private static final Pattern URL_PATTERN =
        Pattern.compile("https?://[^\\s<>\\\"']+", Pattern.CASE_INSENSITIVE);

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        showHomeScreen();
        handleIncomingIntent(getIntent());
    }

    @Override
    protected void onNewIntent(Intent intent) {
        super.onNewIntent(intent);
        setIntent(intent);
        handleIncomingIntent(intent);
    }

    private void showHomeScreen() {
        LinearLayout layout = new LinearLayout(this);
        layout.setOrientation(LinearLayout.VERTICAL);
        layout.setGravity(Gravity.CENTER);
        layout.setPadding(32, 32, 32, 32);
        layout.setFitsSystemWindows(true);
        layout.setBackgroundColor(Color.rgb(245, 247, 250));

        TextView title = new TextView(this);
        title.setText("QuickRoute");
        title.setTextSize(28);
        title.setTextColor(Color.rgb(25, 70, 120));
        title.setGravity(Gravity.CENTER);

        TextView description = new TextView(this);
        description.setText(
            "برای پردازش یک لینک:\n\n" +
            "در Chrome لینک موردنظر را انتخاب کن،\n" +
            "گزینه Share را بزن و QuickRoute را انتخاب کن.\n\n" +
            "نتیجه مستقیماً در Chrome باز خواهد شد."
        );
        description.setTextSize(16);
        description.setTextColor(Color.DKGRAY);
        description.setGravity(Gravity.CENTER);
        description.setPadding(0, 35, 0, 0);

        layout.addView(title);
        layout.addView(description);
        setContentView(layout);
    }

    private void handleIncomingIntent(Intent intent) {
        if (intent == null) return;

        String action = intent.getAction();
        CharSequence sharedText = null;

        if (Intent.ACTION_SEND.equals(action)) {
            sharedText = intent.getCharSequenceExtra(Intent.EXTRA_TEXT);
        } else if (Intent.ACTION_PROCESS_TEXT.equals(action)) {
            sharedText = intent.getCharSequenceExtra(Intent.EXTRA_PROCESS_TEXT);
        } else {
            return;
        }

        if (sharedText == null || sharedText.length() == 0) {
            showMessage("لینکی دریافت نشد.");
            return;
        }

        String selectedUrl = extractUrl(sharedText.toString());
        if (selectedUrl == null) {
            showMessage("متن انتخاب‌شده حاوی لینک معتبر HTTP یا HTTPS نیست.");
            return;
        }

        openWorkerResult(selectedUrl);
    }

    private String extractUrl(String text) {
        Matcher matcher = URL_PATTERN.matcher(text);
        if (!matcher.find()) return null;

        String candidate = matcher.group();

        while (!candidate.isEmpty()) {
            char last = candidate.charAt(candidate.length() - 1);
            if (last == '.' || last == ',' || last == ';' || last == ':' ||
                last == '!' || last == '?' || last == ')' || last == ']' ||
                last == '}') {
                candidate = candidate.substring(0, candidate.length() - 1);
            } else {
                break;
            }
        }

        try {
            Uri uri = Uri.parse(candidate);
            String scheme = uri.getScheme();

            if (scheme == null || uri.getHost() == null ||
                uri.getHost().isEmpty() || uri.getUserInfo() != null) {
                return null;
            }

            if (!scheme.equalsIgnoreCase("http") &&
                !scheme.equalsIgnoreCase("https")) {
                return null;
            }
            return candidate;
        } catch (Exception e) {
            return null;
        }
    }

    private void openWorkerResult(String selectedUrl) {
        try {
            Uri destination = Uri.parse(WORKER_URL)
                .buildUpon()
                .appendQueryParameter("url", selectedUrl)
                .build();

            Intent browserIntent = new Intent(Intent.ACTION_VIEW, destination);
            browserIntent.setPackage(CHROME_PACKAGE);
            browserIntent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
            startActivity(browserIntent);
            finish();

        } catch (ActivityNotFoundException e) {
            showMessage("Google Chrome روی دستگاه نصب نیست.");
        } catch (Exception e) {
            showMessage("خطا در باز کردن لینک.");
        }
    }

    private void showMessage(String message) {
        Toast.makeText(this, message, Toast.LENGTH_LONG).show();
    }
}
