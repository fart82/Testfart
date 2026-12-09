package com.fart82.testfart;

import android.annotation.SuppressLint;
import android.os.Bundle;
import android.webkit.WebChromeClient;
import android.webkit.WebSettings;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import android.widget.Button;

import androidx.appcompat.app.AppCompatActivity;

public class MainActivity extends AppCompatActivity {

    private static final String SDR_URL = "http://websdr.electrosystem.ru:8081/";
    private WebView webSdr;

    @SuppressLint("SetJavaScriptEnabled")
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        webSdr = findViewById(R.id.webSdr);
        WebSettings settings = webSdr.getSettings();
        settings.setJavaScriptEnabled(true);
        settings.setDomStorageEnabled(true);
        settings.setMediaPlaybackRequiresUserGesture(false);
        settings.setLoadWithOverviewMode(true);
        settings.setUseWideViewPort(true);
        settings.setBuiltInZoomControls(true);
        settings.setDisplayZoomControls(false);

        webSdr.setWebViewClient(new WebViewClient());
        webSdr.setWebChromeClient(new WebChromeClient());

        Button btnReload = findViewById(R.id.btnReload);
        Button btnFreq145500 = findViewById(R.id.btnFreq145500);
        Button btnFreq145200 = findViewById(R.id.btnFreq145200);
        Button btnFreq144800 = findViewById(R.id.btnFreq144800);

        btnReload.setOnClickListener(v -> webSdr.loadUrl(SDR_URL));
        btnFreq145500.setOnClickListener(v -> setFrequency(145500.0));
        btnFreq145200.setOnClickListener(v -> setFrequency(145200.0));
        btnFreq144800.setOnClickListener(v -> setFrequency(144800.0));

        webSdr.loadUrl(SDR_URL);
    }

    private void setFrequency(double freqKhz) {
        String js = "javascript:(function(){" +
                "var inputs = document.getElementsByTagName('input');" +
                "for (var i = 0; i < inputs.length; i++) {" +
                "  if (inputs[i].type === 'text' || inputs[i].type === 'number') {" +
                "    var val = parseFloat(inputs[i].value);" +
                "    if (!isNaN(val) && val > 100000 && val < 200000) {" +
                "      inputs[i].value = '" + freqKhz + "';" +
                "      inputs[i].dispatchEvent(new Event('change', {bubbles: true}));" +
                "      inputs[i].dispatchEvent(new KeyboardEvent('keydown', {key:'Enter', keyCode:13, bubbles:true}));" +
                "      break;" +
                "    }" +
                "  }" +
                "}" +
                "})()";
        webSdr.evaluateJavascript(js, null);
    }

    @Override
    public void onBackPressed() {
        if (webSdr != null && webSdr.canGoBack()) {
            webSdr.goBack();
        } else {
            super.onBackPressed();
        }
    }
}
