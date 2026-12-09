package com.fart82.testfart;

import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;

public class MainActivity extends AppCompatActivity {

    private int count = 0;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        TextView tvStatus = findViewById(R.id.tvStatus);
        TextView tvCounter = findViewById(R.id.tvCounter);
        Button btnTap = findViewById(R.id.btnTap);

        tvStatus.setText("Собрано в облаке");

        btnTap.setOnClickListener(v -> {
            count++;
            tvCounter.setText("Нажатий: " + count);
        });
    }
}
