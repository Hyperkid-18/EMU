package com.hyperkid.sol;

import android.app.Activity;
import android.content.ActivityNotFoundException;
import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.webkit.JavascriptInterface;
import android.webkit.WebResourceRequest;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import android.widget.Toast;

public final class MainActivity extends Activity {
    private WebView webView;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        getWindow().setStatusBarColor(0xFF17182E);
        getWindow().setNavigationBarColor(0xFF111225);

        webView = new WebView(this);
        webView.setBackgroundColor(0xFF111225);
        webView.setWebViewClient(new WebViewClient() {
            @Override
            public boolean shouldOverrideUrlLoading(WebView view, WebResourceRequest request) {
                Uri uri = request.getUrl();
                if ("file".equals(uri.getScheme())
                        && "/android_asset/index.html".equals(uri.getPath())) {
                    return false;
                }
                if ("https".equals(uri.getScheme())
                        && ("huggingface.co".equals(uri.getHost())
                        || "github.com".equals(uri.getHost()))) {
                    try {
                        startActivity(new Intent(Intent.ACTION_VIEW, uri));
                    } catch (ActivityNotFoundException exception) {
                        Toast.makeText(
                                MainActivity.this,
                                "No browser is available to download this image.",
                                Toast.LENGTH_LONG
                        ).show();
                    }
                    return true;
                }
                return true;
            }
        });
        webView.getSettings().setJavaScriptEnabled(true);
        webView.getSettings().setDomStorageEnabled(true);
        webView.addJavascriptInterface(new EngineBridge(), "SolEngine");
        webView.loadUrl("file:///android_asset/index.html");
        setContentView(webView);
    }

    private final class EngineBridge {
        @JavascriptInterface
        public void openOneOS() {
            runOnUiThread(() -> {
                Intent launchIntent = getPackageManager().getLaunchIntentForPackage("com.fahadali.oneos");
                if (launchIntent != null) {
                    try {
                        startActivity(launchIntent);
                    } catch (ActivityNotFoundException exception) {
                        showInstallPage();
                    }
                } else {
                    showInstallPage();
                }
            });
        }

        private void showInstallPage() {
            Toast.makeText(
                    MainActivity.this,
                    "Install the official OneOS app to use its switching engine.",
                    Toast.LENGTH_LONG
            ).show();
            try {
                startActivity(new Intent(
                        Intent.ACTION_VIEW,
                        Uri.parse("https://github.com/fahadalijaved/OneOS/releases/latest")
                ));
            } catch (ActivityNotFoundException exception) {
                Toast.makeText(
                        MainActivity.this,
                        "No browser is available to open the OneOS release page.",
                        Toast.LENGTH_LONG
                ).show();
            }
        }
    }
}
