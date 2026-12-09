package com.fart82.testfart;

import android.annotation.SuppressLint;
import android.os.Bundle;
import android.webkit.WebChromeClient;
import android.webkit.WebSettings;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import android.widget.Button;
import android.widget.SeekBar;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

public class MainActivity extends AppCompatActivity {

    private static final String SDR_URL = "http://websdr.electrosystem.ru:8081/";
    private static final double BASE_FREQ_KHZ = 145500.0;
    private static final double SPAN_KHZ = 500.0;

    private WebView webSdr;
    private TextView tvFreqDisplay;
    private SeekBar seekFreq;
    private double currentFreqKhz = BASE_FREQ_KHZ;

    @SuppressLint("SetJavaScriptEnabled")
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        tvFreqDisplay = findViewById(R.id.tvFreqDisplay);
        seekFreq = findViewById(R.id.seekFreq);
        webSdr = findViewById(R.id.webSdr);

        WebSettings settings = webSdr.getSettings();
        settings.setJavaScriptEnabled(true);
        settings.setDomStorageEnabled(true);
        settings.setMediaPlaybackRequiresUserGesture(false);
        settings.setLoadWithOverviewMode(true);
        settings.setUseWideViewPort(true);
        settings.setBuiltInZoomControls(true);
        settings.setDisplayZoomControls(false);

        webSdr.setWebChromeClient(new WebChromeClient());
        webSdr.setWebViewClient(new WebViewClient() {
            @Override
            public void onPageFinished(WebView view, String url) {
                super.onPageFinished(view, url);
                cleanUpAndZoomSdr();
                view.postDelayed(() -> cleanUpAndZoomSdr(), 800);
                view.postDelayed(() -> applyFrequency(currentFreqKhz, true), 1200);
            }
        });

        Button btnReload = findViewById(R.id.btnReload);
        btnReload.setOnClickListener(v -> webSdr.loadUrl(SDR_URL));

        Button btnMinus10 = findViewById(R.id.btnMinus10);
        Button btnMinus1 = findViewById(R.id.btnMinus1);
        Button btnPlus1 = findViewById(R.id.btnPlus1);
        Button btnPlus10 = findViewById(R.id.btnPlus10);

        if (btnMinus10 != null) btnMinus10.setOnClickListener(v -> stepFrequency(-10.0));
        if (btnMinus1 != null) btnMinus1.setOnClickListener(v -> stepFrequency(-1.0));
        if (btnPlus1 != null) btnPlus1.setOnClickListener(v -> stepFrequency(1.0));
        if (btnPlus10 != null) btnPlus10.setOnClickListener(v -> stepFrequency(10.0));

        seekFreq.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            @Override
            public void onProgressChanged(SeekBar seekBar, int progress, boolean fromUser) {
                if (fromUser) {
                    double offset = ((progress - 500) / 500.0) * (SPAN_KHZ / 2.0);
                    double targetFreq = Math.round((BASE_FREQ_KHZ + offset) * 10.0) / 10.0;
                    currentFreqKhz = targetFreq;
                    updateFreqLabel(targetFreq);
                }
            }

            @Override
            public void onStartTrackingTouch(SeekBar seekBar) {
            }

            @Override
            public void onStopTrackingTouch(SeekBar seekBar) {
                applyFrequency(currentFreqKhz, false);
            }
        });

        Button btnModeFm = findViewById(R.id.btnModeFm);
        Button btnModeUsb = findViewById(R.id.btnModeUsb);
        Button btnModeLsb = findViewById(R.id.btnModeLsb);
        Button btnModeAm = findViewById(R.id.btnModeAm);

        btnModeFm.setOnClickListener(v -> selectMode("FM"));
        btnModeUsb.setOnClickListener(v -> selectMode("USB"));
        btnModeLsb.setOnClickListener(v -> selectMode("LSB"));
        btnModeAm.setOnClickListener(v -> selectMode("AM"));

        updateFreqLabel(currentFreqKhz);
        webSdr.loadUrl(SDR_URL);
    }

    private void stepFrequency(double deltaKhz) {
        double nextFreq = Math.round((currentFreqKhz + deltaKhz) * 10.0) / 10.0;
        applyFrequency(nextFreq, true);
    }

    private void applyFrequency(double freqKhz, boolean syncSlider) {
        currentFreqKhz = freqKhz;
        updateFreqLabel(freqKhz);

        if (syncSlider) {
            double ratio = (freqKhz - BASE_FREQ_KHZ) / (SPAN_KHZ / 2.0);
            int progress = (int) Math.max(0, Math.min(1000, Math.round(500 + ratio * 500)));
            seekFreq.setProgress(progress);
        }

        String js = "(function(){" +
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
                "})();";
        webSdr.evaluateJavascript(js, null);
    }

    private void updateFreqLabel(double freqKhz) {
        tvFreqDisplay.setText(String.format("%.1f kHz", freqKhz));
    }

    private void selectMode(String modeName) {
        String js = "(function(){" +
                "var els = document.querySelectorAll('button, input[type=button], input[type=submit], a, span, td');" +
                "for (var i = 0; i < els.length; i++) {" +
                "  var txt = (els[i].innerText || els[i].value || '').trim().toUpperCase();" +
                "  if (txt === '" + modeName + "' && els[i].children.length === 0) {" +
                "    els[i].click();" +
                "    break;" +
                "  }" +
                "}" +
                "})();";
        webSdr.evaluateJavascript(js, null);
    }

    private void cleanUpAndZoomSdr() {
        String js = "(function(){" +
                "document.body.style.backgroundColor = '#070B0E';" +
                "document.body.style.color = '#8B949E';" +
                "document.body.style.margin = '0';" +
                "document.body.style.padding = '0';" +
                "var imgs = document.getElementsByTagName('img');" +
                "for (var i = 0; i < imgs.length; i++) { imgs[i].style.display = 'none'; }" +
                "var links = document.getElementsByTagName('a');" +
                "for (var k = 0; k < links.length; k++) { links[k].style.display = 'none'; }" +
                "var all = document.querySelectorAll('p, hr, center, h1, h2, h3, table, tr, td, div');" +
                "for (var m = 0; m < all.length; m++) {" +
                "  var el = all[m];" +
                "  var hasCanvas = el.querySelector('canvas') !== null;" +
                "  var isCanvas = el.tagName === 'CANVAS';" +
                "  var txt = (el.innerText || '').toLowerCase();" +
                "  var isControlBlock = txt.indexOf('frequency:') !== -1 || txt.indexOf('bandwidth:') !== -1 || txt.indexOf('waterfall view:') !== -1 || txt.indexOf('copyright') !== -1 || txt.indexOf('statistics') !== -1 || txt.indexOf('users simultaneously') !== -1 || txt.indexOf('please log in') !== -1 || txt.indexOf('chrome audio start') !== -1;" +
                "  if (!hasCanvas && !isCanvas && (isControlBlock || (el.tagName === 'P' || el.tagName === 'HR' || el.tagName === 'CENTER'))) {" +
                "    el.style.display = 'none';" +
                "  }" +
                "}" +
                "var zoomBtns = document.querySelectorAll('button, input[type=button], a, span');" +
                "for (var j = 0; j < zoomBtns.length; j++) {" +
                "  var t = (zoomBtns[j].innerText || zoomBtns[j].value || '').trim().toLowerCase();" +
                "  if (t === 'zoom in' && zoomBtns[j].children.length === 0) {" +
                "    zoomBtns[j].click();" +
                "    zoomBtns[j].click();" +
                "    break;" +
                "  }" +
                "}" +
                "})();";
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
