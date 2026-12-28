package ma.greentales.app;

import android.app.Activity;
import android.os.Bundle;
import android.speech.tts.TextToSpeech;
import android.webkit.JavascriptInterface;
import android.webkit.WebView;
import java.util.Locale;

public class MainActivity extends Activity {
    private WebView web;
    private TextToSpeech tts;
    private volatile boolean ready;

    @Override
    protected void onCreate(Bundle state) {
        super.onCreate(state);
        tts = new TextToSpeech(this, status -> ready = status == TextToSpeech.SUCCESS);
        web = new WebView(this);
        web.getSettings().setJavaScriptEnabled(true);
        web.getSettings().setDomStorageEnabled(true);
        web.addJavascriptInterface(this, "Android");
        web.loadUrl("file:///android_asset/index.html");
        setContentView(web);
    }

    @JavascriptInterface
    public boolean speak(String text, String lang) {
        if (!ready || tts.setLanguage(new Locale(lang)) < TextToSpeech.LANG_AVAILABLE) return false;
        tts.setSpeechRate(0.85f);
        return tts.speak(text, TextToSpeech.QUEUE_FLUSH, null, "page") == TextToSpeech.SUCCESS;
    }

    @JavascriptInterface
    public void stop() {
        if (ready) tts.stop();
    }

    @Override
    public void onBackPressed() {
        web.evaluateJavascript("window.goBack()", handled -> {
            if (!"true".equals(handled)) finish();
        });
    }

    @Override
    protected void onDestroy() {
        tts.shutdown();
        super.onDestroy();
    }
}
