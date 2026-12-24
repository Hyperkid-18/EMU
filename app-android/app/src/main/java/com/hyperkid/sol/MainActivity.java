package com.hyperkid.sol;

import android.content.ActivityNotFoundException;
import android.content.Intent;
import android.app.Activity;
import android.net.Uri;
import android.os.Bundle;
import android.webkit.WebResourceRequest;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import android.widget.Toast;
import android.webkit.JavascriptInterface;
import org.json.JSONObject;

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
                        && "huggingface.co".equals(uri.getHost())) {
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
        webView.addJavascriptInterface(new RootDiagnostics(), "SolRoot");
        webView.loadUrl("file:///android_asset/index.html");
        setContentView(webView);
    }

    private final class RootDiagnostics {
        @JavascriptInterface
        public void checkRoot() {
            new Thread(() -> {
                String result = "unavailable";
                try {
                    Process process = Runtime.getRuntime().exec(new String[]{"su", "-c", "id -u"});
                    byte[] output = process.getInputStream().readNBytes(128);
                    int exitCode = process.waitFor();
                    String uid = new String(output, java.nio.charset.StandardCharsets.UTF_8).trim();
                    if (exitCode == 0 && "0".equals(uid)) {
                        result = "granted";
                    } else if (exitCode == 1 || exitCode == 126 || exitCode == 127) {
                        result = "denied";
                    }
                } catch (java.io.IOException | InterruptedException exception) {
                    if (exception instanceof InterruptedException) {
                        Thread.currentThread().interrupt();
                    }
                }
                String status = result;
                runOnUiThread(() -> webView.evaluateJavascript(
                        "window.onRootCheckResult(" + JSONObject.quote(status) + ")",
                        null
                ));
            }, "sol-root-check").start();
        }
    }
}
