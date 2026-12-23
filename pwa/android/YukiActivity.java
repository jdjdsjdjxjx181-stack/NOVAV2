package com.nova.yuki;

import android.app.Activity;
import android.content.Intent;
import android.content.ActivityNotFoundException;
import android.graphics.Insets;
import android.net.Uri;
import android.os.*;
import android.speech.RecognizerIntent;
import android.view.WindowInsets;
import android.webkit.*;
import android.widget.FrameLayout;
import java.io.*;
import java.util.*;
import org.json.JSONObject;

public final class YukiActivity extends Activity {
    private static final String HOST = "appassets.androidplatform.net";
    private WebView web;

    @Override public void onCreate(Bundle saved) {
        super.onCreate(saved);
        FrameLayout root = new FrameLayout(this);
        web = new WebView(this);
        web.setBackgroundColor(0xff1a1d2e);
        root.addView(web, -1, -1);
        if (Build.VERSION.SDK_INT >= 30) {
            getWindow().setDecorFitsSystemWindows(false);
            root.setOnApplyWindowInsetsListener((view, insets) -> {
                Insets safe = insets.getInsets(WindowInsets.Type.systemBars()
                    | WindowInsets.Type.displayCutout() | WindowInsets.Type.ime());
                view.setPadding(safe.left, safe.top, safe.right, safe.bottom);
                return WindowInsets.CONSUMED;
            });
        }
        setContentView(root);
        WebSettings settings = web.getSettings();
        settings.setAllowFileAccess(false);
        settings.setAllowContentAccess(false);
        settings.setMixedContentMode(WebSettings.MIXED_CONTENT_NEVER_ALLOW);
        settings.setDomStorageEnabled(true);
        settings.setJavaScriptEnabled(true);
        settings.setSupportZoom(true);
        settings.setBuiltInZoomControls(true);
        settings.setDisplayZoomControls(false);
        web.setWebViewClient(new WebViewClient() {
            @Override public boolean shouldOverrideUrlLoading(WebView v, WebResourceRequest req) {
                return true;
            }
            @Override public WebResourceResponse shouldInterceptRequest(WebView v, WebResourceRequest req) {
                Uri u = req.getUrl();
                String host = u.getHost();
                if ("https".equals(u.getScheme()) && ("api.groq.com".equals(host)
                    || "api.deepseek.com".equals(host) || "generativelanguage.googleapis.com".equals(host))) return null;
                if (HOST.equals(u.getAuthority()) && "https".equals(u.getScheme())) {
                    String path = u.getPath();
                    if (path != null && path.matches("/[a-zA-Z0-9_-]+[.](js|html|css|webp|png|json)")) {
                        String ext = path.substring(path.lastIndexOf('.') + 1);
                        String mime = ext.equals("js") ? "text/javascript" : ext.equals("json") ?
                            "application/json" : (ext.equals("html") || ext.equals("css") ? "text/" : "image/") + ext;
                        Map<String, String> headers = new HashMap<>();
                        headers.put("Cache-Control", "no-store");
                        headers.put("Content-Security-Policy", "default-src 'self'; style-src 'self' 'unsafe-inline'; frame-src 'none'; object-src 'none'; base-uri 'none'; connect-src https://api.groq.com https://api.deepseek.com https://generativelanguage.googleapis.com");
                        try {
                            return new WebResourceResponse(mime, mime.startsWith("image/") ? null : "UTF-8",
                                200, "OK", headers, getAssets().open(path.substring(1)));
                        } catch (IOException ignored) {}
                    }
                }
                return new WebResourceResponse("text/plain", "UTF-8", 404, "Not Found",
                    Collections.emptyMap(), new ByteArrayInputStream(new byte[0]));
            }
        });
        web.addJavascriptInterface(new Controls(), "NovaControls");
        web.loadUrl("https://" + HOST + "/index.html");
    }

    private String pendingExport;
    public final class Controls {
        @JavascriptInterface public void exportData(String data) {
            runOnUiThread(() -> {
                if (pendingExport != null) return;
                pendingExport = data;
                try {
                    startActivityForResult(new Intent(Intent.ACTION_CREATE_DOCUMENT)
                        .addCategory(Intent.CATEGORY_OPENABLE).setType("application/json")
                        .putExtra(Intent.EXTRA_TITLE,"NOVA-Yuki.json"), 2);
                } catch (ActivityNotFoundException e) {
                    pendingExport = null;
                    android.widget.Toast.makeText(YukiActivity.this,"Нет приложения для сохранения",0).show();
                }
            });
        }
        @JavascriptInterface public void pulse() {
            Vibrator motor = getSystemService(Vibrator.class);
            if (motor != null && motor.hasVibrator())
                motor.vibrate(VibrationEffect.createOneShot(15, VibrationEffect.DEFAULT_AMPLITUDE));
        }
        @JavascriptInterface public void dictate() {
            runOnUiThread(() -> {
                Intent i = new Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH)
                    .putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
                    .putExtra(RecognizerIntent.EXTRA_LANGUAGE, "ru-RU");
                try { startActivityForResult(i, 1); }
                catch (ActivityNotFoundException | SecurityException ex) {
                    web.evaluateJavascript("window.novaSpeech(null)", null);
                }
            });
        }
    }

    @Override protected void onActivityResult(int request, int result, Intent data) {
        super.onActivityResult(request, result, data);
        if (request == 2) {
            String body = pendingExport;
            pendingExport = null;
            if (result != RESULT_OK || data == null || data.getData() == null) return;
            try (OutputStream out = getContentResolver().openOutputStream(data.getData())) {
                if (body == null || out == null) throw new IOException();
                out.write(body.getBytes(java.nio.charset.StandardCharsets.UTF_8));
                out.flush();
                android.widget.Toast.makeText(this,"Экспорт сохранён",0).show();
            } catch (IOException | SecurityException e) {
                android.widget.Toast.makeText(this,"Повтори экспорт",0).show();
            }
            return;
        }
        if (request != 1 || result != RESULT_OK || data == null) return;
        List<String> words = data.getStringArrayListExtra(RecognizerIntent.EXTRA_RESULTS);
        if (words != null && !words.isEmpty())
            web.evaluateJavascript("window.novaSpeech(" + JSONObject.quote(words.get(0)) + ")", null);
    }
    @Override public void onBackPressed() {
        web.evaluateJavascript("window.novaBack?.()", handled -> {
            if (!"true".equals(handled)) moveTaskToBack(true);
        });
    }
    @Override protected void onPause() { web.onPause(); super.onPause(); }
    @Override protected void onResume() { super.onResume(); web.onResume(); }
    @Override protected void onDestroy() {
        ((FrameLayout) web.getParent()).removeView(web);
        web.destroy();
        super.onDestroy();
    }
}
