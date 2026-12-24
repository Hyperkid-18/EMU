package com.hyperkid.sol;

import android.app.Activity;
import android.net.Uri;
import android.os.Bundle;
import android.webkit.WebView;
import android.webkit.WebViewClient;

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
            public boolean shouldOverrideUrlLoading(
                    WebView view,
                    android.webkit.WebResourceRequest request
            ) {
                Uri uri = request.getUrl();
                return !"file".equals(uri.getScheme())
                        || !"/android_asset/index.html".equals(uri.getPath());
            }
        });
        webView.getSettings().setJavaScriptEnabled(true);
        webView.loadUrl("file:///android_asset/index.html");
        setContentView(webView);
    }
}
