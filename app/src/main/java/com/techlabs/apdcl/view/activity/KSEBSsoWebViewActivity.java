package com.techlabs.apdcl.view.activity;

import android.annotation.SuppressLint;
import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.view.View;
import android.webkit.WebView;
import android.webkit.WebViewClient;

import androidx.activity.OnBackPressedCallback;
import androidx.appcompat.app.AppCompatActivity;

import com.techlabs.apdcl.Utils.sso.KSEBSsoConfig;
import com.techlabs.apdcl.databinding.ActivityKsebSsoWebviewBinding;

/**
 * pkce-client8's redirect_uri (KSEBSsoConfig.REDIRECT_URI) is a plain http:// URL on our own
// * backend rather than a custom app scheme, so Android can't catch it via a deep-link
 * intent-filter. Instead we load the Keycloak login page here and intercept the navigation
 * to that redirect URL ourselves before it ever loads, pulling "code"/"state"/"error" off it.
 */
public class KSEBSsoWebViewActivity extends AppCompatActivity {

    public static final String EXTRA_AUTH_URL = "auth_url";
    public static final String EXTRA_REQUEST_JSON = "request_json";
    public static final String EXTRA_CODE = "code";
    public static final String EXTRA_STATE = "state";
    public static final String EXTRA_ERROR = "error";

    private ActivityKsebSsoWebviewBinding binding;
    private String requestJson;

    @SuppressLint("SetJavaScriptEnabled")
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityKsebSsoWebviewBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());
        setSupportActionBar(binding.toolbar);

        String authUrl = getIntent().getStringExtra(EXTRA_AUTH_URL);
        requestJson = getIntent().getStringExtra(EXTRA_REQUEST_JSON);
        if (authUrl == null || requestJson == null) {
            finishWithCancel();
            return;
        }

        binding.ssoWebView.getSettings().setJavaScriptEnabled(true);
        binding.ssoWebView.getSettings().setDomStorageEnabled(true);
        binding.ssoWebView.setWebViewClient(new SsoWebViewClient());
        binding.ssoWebView.loadUrl(authUrl);

        getOnBackPressedDispatcher().addCallback(this, new OnBackPressedCallback(true) {
            @Override
            public void handleOnBackPressed() {
                if (binding.ssoWebView.canGoBack()) {
                    binding.ssoWebView.goBack();
                } else {
                    setEnabled(false);
                    finishWithCancel();
                }
            }
        });
    }

    private class SsoWebViewClient extends WebViewClient {
        @Override
        public boolean shouldOverrideUrlLoading(WebView view, String url) {
            if (url != null && url.startsWith(KSEBSsoConfig.REDIRECT_URI)) {
                handleRedirect(url);
                return true;
            }
            return false;
        }

        @Override
        public void onPageStarted(WebView view, String url, android.graphics.Bitmap favicon) {
            binding.ssoProgressBar.setVisibility(View.VISIBLE);
        }

        @Override
        public void onPageFinished(WebView view, String url) {
            binding.ssoProgressBar.setVisibility(View.GONE);
        }
    }

    private void handleRedirect(String redirectUrl) {
        Uri uri = Uri.parse(redirectUrl);
        Intent result = new Intent();
        result.putExtra(EXTRA_REQUEST_JSON, requestJson);
        result.putExtra(EXTRA_CODE, uri.getQueryParameter("code"));
        result.putExtra(EXTRA_STATE, uri.getQueryParameter("state"));
        result.putExtra(EXTRA_ERROR, uri.getQueryParameter("error"));
        setResult(RESULT_OK, result);
        finish();
    }

    private void finishWithCancel() {
        setResult(RESULT_CANCELED);
        finish();
    }

    @Override
    protected void onDestroy() {
        binding.ssoWebView.destroy();
        super.onDestroy();
    }
}
