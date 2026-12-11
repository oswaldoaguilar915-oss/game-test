package com.cheemsdash.game;

import android.app.Activity;
import android.content.Context;
import android.content.pm.ActivityInfo;
import android.os.Bundle;
import android.os.Vibrator;
import android.view.View;
import android.view.WindowManager;
import android.webkit.JavascriptInterface;
import android.webkit.WebSettings;
import android.webkit.WebView;

public class MainActivity extends Activity {
    private WebView web;

    public class Bridge {
        @JavascriptInterface public void vibrate(String ms) {
            try { Vibrator v = (Vibrator) getSystemService(Context.VIBRATOR_SERVICE);
                  long t = Long.parseLong(ms.split(",")[0].trim()); if (v != null) v.vibrate(t); } catch (Exception e) {}
        }
        @JavascriptInterface public void setOrientation(final String m) {
            runOnUiThread(new Runnable() { public void run() {
                setRequestedOrientation("unlock".equals(m) ? ActivityInfo.SCREEN_ORIENTATION_UNSPECIFIED
                    : (m != null && m.contains("landscape") ? ActivityInfo.SCREEN_ORIENTATION_SENSOR_LANDSCAPE : ActivityInfo.SCREEN_ORIENTATION_SENSOR_PORTRAIT));
            }});
        }
    }

    @Override protected void onCreate(Bundle b) {
        super.onCreate(b);
        getWindow().addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);
        web = new WebView(this);
        WebSettings s = web.getSettings();
        s.setJavaScriptEnabled(true); s.setDomStorageEnabled(true); s.setMediaPlaybackRequiresUserGesture(false);
        web.addJavascriptInterface(new Bridge(), "CheemsNative");
        web.loadUrl("file:///android_asset/index.html");
        setContentView(web);
        immersive();
    }
    private void immersive() {
        getWindow().getDecorView().setSystemUiVisibility(View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY | View.SYSTEM_UI_FLAG_FULLSCREEN
            | View.SYSTEM_UI_FLAG_HIDE_NAVIGATION | View.SYSTEM_UI_FLAG_LAYOUT_STABLE);
    }
    @Override public void onWindowFocusChanged(boolean f) { super.onWindowFocusChanged(f); if (f) immersive(); }
    @Override protected void onPause() { super.onPause(); web.onPause(); }
    @Override protected void onResume() { super.onResume(); web.onResume(); }
}
