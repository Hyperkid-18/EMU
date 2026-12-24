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

public final class MainActivity extends Activity {
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        getWindow().setStatusBarColor(0xFF17182E);
        getWindow().setNavigationBarColor(0xFF111225);

        WebView webView = new WebView(this);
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
        webView.loadUrl("file:///android_asset/index.html");
        setContentView(webView);
    }
}
