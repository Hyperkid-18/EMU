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

import org.json.JSONObject;

import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.concurrent.TimeUnit;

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
            runOnUiThread(() -> {
                Toast.makeText(
                        MainActivity.this,
                        "Approve Sol's root request in your root manager.",
                        Toast.LENGTH_LONG
                ).show();
                webView.evaluateJavascript("window.onRootCheckStarted()", null);
            });
            new Thread(() -> {
                String result = "unavailable";
                try {
                    Process process = Runtime.getRuntime().exec(new String[]{"su", "-c", "id -u"});
                    if (!process.waitFor(20, TimeUnit.SECONDS)) {
                        process.destroyForcibly();
                        result = "timeout";
                    } else {
                        byte[] output;
                        try (InputStream input = process.getInputStream()) {
                            output = input.readNBytes(128);
                        }
                        int exitCode = process.exitValue();
                        String uid = new String(output, StandardCharsets.UTF_8).trim();
                        result = exitCode == 0 && "0".equals(uid) ? "granted" : "denied";
                    }
                } catch (IOException exception) {
                    result = "unavailable";
                } catch (InterruptedException exception) {
                    Thread.currentThread().interrupt();
                    result = "timeout";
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
