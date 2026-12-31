package org.masjidmj.miftahuljannahyangsan;

import android.app.Activity;
import android.app.AlertDialog;
import android.os.Bundle;
import android.os.Build;
import android.Manifest;
import android.content.pm.PackageManager;
import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Context;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import android.webkit.WebChromeClient;
import android.webkit.WebSettings;
import android.content.Intent;
import android.net.Uri;
import android.view.KeyEvent;
import android.widget.Toast;

import com.google.firebase.messaging.FirebaseMessaging;

public class MainActivity extends Activity {

    private WebView webView;

    private static final String HOME_URL =
        "https://mesjidmj.github.io/Mesjid-miftahul-jannah/";

    private static final int NOTIFICATION_PERMISSION_CODE = 1001;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        webView = new WebView(this);
        setContentView(webView);

        WebSettings settings = webView.getSettings();
        settings.setJavaScriptEnabled(true);
        settings.setDomStorageEnabled(true);
        settings.setDatabaseEnabled(true);
        settings.setLoadsImagesAutomatically(true);
        settings.setJavaScriptCanOpenWindowsAutomatically(true);
        settings.setSupportMultipleWindows(false);
        settings.setMixedContentMode(
            WebSettings.MIXED_CONTENT_NEVER_ALLOW
        );

        settings.setUserAgentString(
            settings.getUserAgentString() +
            " MiftahulJannahYangsan/1.4"
        );

        webView.setWebChromeClient(new WebChromeClient());

        webView.setWebViewClient(new WebViewClient() {
            @Override
            public boolean shouldOverrideUrlLoading(
                WebView view, String url
            ) {
                Uri uri = Uri.parse(url);

                String scheme = uri.getScheme() == null
                    ? "" : uri.getScheme();

                if (scheme.equals("http") || scheme.equals("https")) {
                    String host = uri.getHost() == null
                        ? "" : uri.getHost();

                    if (host.equals("mesjidmj.github.io")) {
                        return false;
                    }
                }

                try {
                    startActivity(new Intent(Intent.ACTION_VIEW, uri));
                } catch (Exception ignored) { }

                return true;
            }
        });

        webView.loadUrl(HOME_URL);

        requestNotificationPermission();
        getFirebaseToken();
    }

    private void requestNotificationPermission() {
        if (Build.VERSION.SDK_INT >= 33) {
            if (checkSelfPermission(
                Manifest.permission.POST_NOTIFICATIONS
            ) != PackageManager.PERMISSION_GRANTED) {
                requestPermissions(
                    new String[]{
                        Manifest.permission.POST_NOTIFICATIONS
                    },
                    NOTIFICATION_PERMISSION_CODE
                );
            }
        }
    }

    private void getFirebaseToken() {
        FirebaseMessaging.getInstance().getToken()
            .addOnCompleteListener(task -> {
                if (!task.isSuccessful()) {
                    Toast.makeText(
                        this,
                        "Gagal mengambil FCM Token",
                        Toast.LENGTH_LONG
                    ).show();
                    return;
                }

                String token = task.getResult();

                new AlertDialog.Builder(this)
                    .setTitle("FCM TOKEN HP ADMIN")
                    .setMessage(token)
                    .setPositiveButton("SALIN TOKEN", (dialog, which) -> {
                        ClipboardManager clipboard =
                            (ClipboardManager) getSystemService(
                                Context.CLIPBOARD_SERVICE
                            );

                        clipboard.setPrimaryClip(
                            ClipData.newPlainText("FCM Token", token)
                        );

                        Toast.makeText(
                            this,
                            "Token berhasil disalin",
                            Toast.LENGTH_SHORT
                        ).show();
                    })
                    .setNegativeButton("TUTUP", null)
                    .show();
            });
    }

    @Override
    public boolean onKeyDown(int keyCode, KeyEvent event) {
        if (keyCode == KeyEvent.KEYCODE_BACK
            && webView != null
            && webView.canGoBack()) {
            webView.goBack();
            return true;
        }

        return super.onKeyDown(keyCode, event);
    }

    @Override
    protected void onDestroy() {
        if (webView != null) {
            webView.loadUrl("about:blank");
            webView.destroy();
            webView = null;
        }

        super.onDestroy();
    }
}
