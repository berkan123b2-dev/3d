package com.aylaruzgarkusu.kayipada;

import android.app.Activity;
import android.os.Build;
import android.os.Bundle;
import android.view.View;
import android.view.WindowInsets;
import android.view.WindowInsetsController;
import android.view.WindowManager;
import android.speech.tts.TextToSpeech;
import android.webkit.JavascriptInterface;
import java.util.Locale;
import android.webkit.WebChromeClient;
import android.webkit.WebSettings;
import android.webkit.WebView;
import android.webkit.WebViewClient;

/**
 * Ayla: Kayıp Ada — oyunu tam ekran bir WebView içinde, internetsiz çalıştırır.
 * Oyunun bütün dosyaları app/src/main/assets/game/ klasöründedir.
 */
public class MainActivity extends Activity {
    private WebView web;
    private TextToSpeech tts;
    private volatile boolean ttsOk = false;

    /** Oyundaki karakterlerin repliklerini telefonun Türkçe ses motoruyla okur (Ayarlar > Seslendirme). */
    public class SesKoprusu {
        @JavascriptInterface public boolean ok() { return ttsOk; }
        @JavascriptInterface public void speak(String text, float pitch, float rate) {
            if (!ttsOk || tts == null) return;
            tts.setPitch(pitch);
            tts.setSpeechRate(rate);
            tts.speak(text, TextToSpeech.QUEUE_FLUSH, null, "ayla");
        }
        @JavascriptInterface public void stop() { if (tts != null) tts.stop(); }
    }

    @Override
    protected void onCreate(Bundle state) {
        super.onCreate(state);
        getWindow().addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);
        if (Build.VERSION.SDK_INT >= 28) {
            WindowManager.LayoutParams lp = getWindow().getAttributes();
            lp.layoutInDisplayCutoutMode = WindowManager.LayoutParams.LAYOUT_IN_DISPLAY_CUTOUT_MODE_SHORT_EDGES;
            getWindow().setAttributes(lp);
        }

        web = new WebView(this);
        web.setBackgroundColor(0xFF1B1230);
        WebSettings s = web.getSettings();
        s.setJavaScriptEnabled(true);
        s.setDomStorageEnabled(true);          // kayıt (localStorage)
        s.setDatabaseEnabled(true);
        s.setAllowFileAccess(true);            // file:///android_asset/ içeriği
        s.setMediaPlaybackRequiresUserGesture(false);
        tts = new TextToSpeech(this, status -> {
            if (status == TextToSpeech.SUCCESS && tts != null) {
                int r = tts.setLanguage(new Locale("tr", "TR"));
                ttsOk = r != TextToSpeech.LANG_MISSING_DATA && r != TextToSpeech.LANG_NOT_SUPPORTED;
            }
        });
        web.addJavascriptInterface(new SesKoprusu(), "AylaTTS");
        web.setWebViewClient(new WebViewClient());
        web.setWebChromeClient(new WebChromeClient());
        setContentView(web);
        hideSystemBars();

        if (state != null) {
            web.restoreState(state);
        } else {
            web.loadUrl("file:///android_asset/game/index.html");
        }
    }

    private void hideSystemBars() {
        if (Build.VERSION.SDK_INT >= 30) {
            getWindow().setDecorFitsSystemWindows(false);
            WindowInsetsController c = getWindow().getInsetsController();
            if (c != null) {
                c.hide(WindowInsets.Type.systemBars());
                c.setSystemBarsBehavior(WindowInsetsController.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE);
            }
        } else {
            getWindow().getDecorView().setSystemUiVisibility(
                    View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY
                            | View.SYSTEM_UI_FLAG_FULLSCREEN
                            | View.SYSTEM_UI_FLAG_HIDE_NAVIGATION
                            | View.SYSTEM_UI_FLAG_LAYOUT_STABLE
                            | View.SYSTEM_UI_FLAG_LAYOUT_HIDE_NAVIGATION
                            | View.SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN);
        }
    }

    @Override
    public void onWindowFocusChanged(boolean hasFocus) {
        super.onWindowFocusChanged(hasFocus);
        if (hasFocus) hideSystemBars();
    }

    @Override
    protected void onPause() {
        // Oyunu kaydet, sesi durdur, sonra WebView'i dondur (pil için).
        if (tts != null) tts.stop();
        web.evaluateJavascript("window.__appPause&&window.__appPause()", null);
        web.onPause();
        web.pauseTimers();
        super.onPause();
    }

    @Override
    protected void onResume() {
        super.onResume();
        web.resumeTimers();
        web.onResume();
        web.evaluateJavascript("window.__appResume&&window.__appResume()", null);
        hideSystemBars();
    }

    @Override
    public void onBackPressed() {
        // Geri tuşu önce sahneyi, menüyü ya da pencereyi kapatır; açık bir şey yoksa uygulamadan çıkar.
        web.evaluateJavascript("(window.__appBack?window.__appBack():0)", result -> {
            if ("0".equals(result)) finish();
        });
    }

    @Override
    protected void onSaveInstanceState(Bundle out) {
        super.onSaveInstanceState(out);
        web.saveState(out);
    }

    @Override
    protected void onDestroy() {
        if (tts != null) { tts.shutdown(); tts = null; }
        if (web != null) {
            web.destroy();
            web = null;
        }
        super.onDestroy();
    }
}
