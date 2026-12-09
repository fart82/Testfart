package com.fart82.testfart;

import android.annotation.SuppressLint;
import android.graphics.Color;
import android.os.Bundle;
import android.view.View;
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
    private Button btnModeFm;
    private Button btnModeUsb;
    private Button btnModeLsb;
    private Button btnModeAm;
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
                cleanUpSdrPage();
                view.postDelayed(new Runnable() {
                    @Override
                    public void run() {
                        cleanUpSdrPage();
                    }
                }, 1000);
            }
        });

        Button btnReload = findViewById(R.id.btnReload);
        btnReload.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                webSdr.loadUrl(SDR_URL);
            }
        });

        Button btnFreqCall = findViewById(R.id.btnFreqCall);
        Button btnFreqRptr = findViewById(R.id.btnFreqRptr);
        Button btnFreqIn = findViewById(R.id.btnFreqIn);

        if (btnFreqCall != null) {
            btnFreqCall.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    applyFrequency(145500.0);
                }
            });
        }
        if (btnFreqRptr != null) {
            btnFreqRptr.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    applyFrequency(145750.0);
                }
            });
        }
        if (btnFreqIn != null) {
            btnFreqIn.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    applyFrequency(145100.0);
                }
            });
        }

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
                applyFrequency(currentFreqKhz);
            }
        });

        btnModeFm = findViewById(R.id.btnModeFm);
        btnModeUsb = findViewById(R.id.btnModeUsb);
        btnModeLsb = findViewById(R.id.btnModeLsb);
        btnModeAm = findViewById(R.id.btnModeAm);

        btnModeFm.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                selectMode("FM");
            }
        });
        btnModeUsb.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                selectMode("USB");
            }
        });
        btnModeLsb.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                selectMode("LSB");
            }
        });
        btnModeAm.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                selectMode("AM");
            }
        });

        highlightModeButton("FM");
        updateFreqLabel(currentFreqKhz);
        webSdr.loadUrl(SDR_URL);
    }

    private void applyFrequency(double freqKhz) {
        currentFreqKhz = freqKhz;
        updateFreqLabel(freqKhz);

        double ratio = (freqKhz - BASE_FREQ_KHZ) / (SPAN_KHZ / 2.0);
        int progress = (int) Math.max(0, Math.min(1000, Math.round(500 + ratio * 500)));
        seekFreq.setProgress(progress);

        String js = "(function(){" +
                "var inputs=document.getElementsByTagName('input');" +
                "for(var i=0;i<inputs.length;i++){" +
                "if(inputs[i].type==='text'||inputs[i].type==='number'){" +
                "var val=parseFloat(inputs[i].value);" +
                "if(!isNaN(val)&&val>100000&&val<200000){" +
                "inputs[i].value='" + freqKhz + "';" +
                "inputs[i].dispatchEvent(new Event('change',{bubbles:true}));" +
                "inputs[i].dispatchEvent(new Event('input',{bubbles:true}));" +
                "inputs[i].dispatchEvent(new KeyboardEvent('keydown',{key:'Enter',keyCode:13,bubbles:true}));" +
                "break;" +
                "}}}})();";
        webSdr.evaluateJavascript(js, null);
    }

    private void updateFreqLabel(double freqKhz) {
        tvFreqDisplay.setText(String.format("%.1f kHz", freqKhz));
    }

    private void highlightModeButton(String activeMode) {
        int normalBg = Color.parseColor("#111C24");
        int activeBg = Color.parseColor("#1F6FEB");
        int normalText = Color.parseColor("#58A6FF");
        int activeText = Color.parseColor("#FFFFFF");

        if (btnModeFm != null) {
            boolean sel = "FM".equals(activeMode);
            btnModeFm.setBackgroundColor(sel ? activeBg : normalBg);
            btnModeFm.setTextColor(sel ? activeText : normalText);
        }
        if (btnModeUsb != null) {
            boolean sel = "USB".equals(activeMode);
            btnModeUsb.setBackgroundColor(sel ? activeBg : normalBg);
            btnModeUsb.setTextColor(sel ? activeText : normalText);
        }
        if (btnModeLsb != null) {
            boolean sel = "LSB".equals(activeMode);
            btnModeLsb.setBackgroundColor(sel ? activeBg : normalBg);
            btnModeLsb.setTextColor(sel ? activeText : normalText);
        }
        if (btnModeAm != null) {
            boolean sel = "AM".equals(activeMode);
            btnModeAm.setBackgroundColor(sel ? activeBg : normalBg);
            btnModeAm.setTextColor(sel ? activeText : normalText);
        }
    }

    private void selectMode(String modeName) {
        highlightModeButton(modeName);

        String js = "(function(){" +
                "var target='" + modeName + "';" +
                "var els=document.querySelectorAll('input[type=button],input[type=submit],button,a,span,td');" +
                "for(var i=0;i<els.length;i++){" +
                "var el=els[i];" +
                "var raw=(el.tagName==='INPUT')?(el.value||''):(el.innerText||'');" +
                "var txt=raw.trim().toUpperCase();" +
                "if(txt===target){" +
                "try{el.focus();}catch(e){}" +
                "try{el.dispatchEvent(new MouseEvent('mousedown',{bubbles:true,cancelable:true}));}catch(e){}" +
                "try{el.click();}catch(e){}" +
                "try{el.dispatchEvent(new MouseEvent('mouseup',{bubbles:true,cancelable:true}));}catch(e){}" +
                "try{el.dispatchEvent(new Event('change',{bubbles:true}));}catch(e){}" +
                "if(typeof el.onclick==='function'){try{el.onclick();}catch(e){}}" +
                "}" +
                "}" +
                "var lower=target.toLowerCase();" +
                "var fns=['setmode','domode','set_mode','changemode','mode'];" +
                "for(var k=0;k<fns.length;k++){" +
                "if(typeof window[fns[k]]==='function'){" +
                "try{window[fns[k]](lower);}catch(e){}" +
                "try{window[fns[k]](target);}catch(e){}" +
                "}" +
                "}" +
                "})();";
        webSdr.evaluateJavascript(js, null);
    }

    private void cleanUpSdrPage() {
        String js = "(function(){" +
                "document.body.style.backgroundColor='#070B0E';" +
                "document.body.style.color='#8B949E';" +
                "var imgs=document.getElementsByTagName('img');" +
                "for(var i=0;i<imgs.length;i++){imgs[i].style.display='none';}" +
                "var hrs=document.getElementsByTagName('hr');" +
                "for(var h=0;h<hrs.length;h++){hrs[h].style.display='none';}" +
                "var ps=document.getElementsByTagName('p');" +
                "for(var p=0;p<ps.length;p++){ps[p].style.display='none';}" +
                "var blocks=document.querySelectorAll('table,tr,td,div,center');" +
                "var keys=['r9lr','mo27rd','bandwidth:','waterfall view:','memories:','audio recording:','signal strength plot:','please log in','statistics','copyright','users simultaneously'];" +
                "for(var b=0;b<blocks.length;b++){" +
                "var el=blocks[b];" +
                "if(el.tagName==='CANVAS'||el.querySelector('canvas')){continue;}" +
                "var t=(el.innerText||'').toLowerCase();" +
                "for(var k=0;k<keys.length;k++){" +
                "if(t.indexOf(keys[k])!==-1){el.style.display='none';break;}" +
                "}}" +
                "})();";
        webSdr.evaluateJavascript(js, null);
    }
}
