package com.example.myapplication;

import android.os.Bundle;
import android.webkit.WebSettings;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;

public class MainActivity extends AppCompatActivity {

    private WebView webView;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_main);

        EditText edtDiemDi = findViewById(R.id.edtDiemDi);
        EditText edtDiemDen = findViewById(R.id.edtDiemDen);
        Button btnTimDuong = findViewById(R.id.btnTimDuong);
        webView = findViewById(R.id.webView);

        WebSettings webSettings = webView.getSettings();
        webSettings.setJavaScriptEnabled(true);
        webView.getSettings().setDomStorageEnabled(true);

        webView.loadUrl("file:///android_asset/map.html");

        webView.setWebViewClient(new WebViewClient() {
            @Override
            public void onPageFinished(WebView view, String url) {
                loadHospitals();
            }
        });

        btnTimDuong.setOnClickListener(v -> {
            String diemDi = edtDiemDi.getText().toString().trim();
            String diemDen = edtDiemDen.getText().toString().trim();
            if (diemDi.isEmpty() || diemDen.isEmpty()) {
                Toast.makeText(this, "Vui lòng nhập điểm đi và điểm đến", Toast.LENGTH_SHORT).show();
                return;
            }
            String js = "drawRouteFromAddress('" + diemDi + "','" + diemDen + "');";
            webView.evaluateJavascript(js, null);
        });

        ViewCompat.setOnApplyWindowInsetsListener(webView, (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });
    }

    private void loadHospitals() {
        new Thread(() -> {
            try {
                URL url = new URL("http://10.0.2.2:5000/api/hospital");
                HttpURLConnection conn = (HttpURLConnection) url.openConnection();
                conn.setRequestMethod("GET");
                conn.setConnectTimeout(5000);
                conn.setReadTimeout(5000);

                InputStreamReader reader = new InputStreamReader(conn.getInputStream());
                StringBuilder sb = new StringBuilder();
                int ch;
                while ((ch = reader.read()) != -1) sb.append((char) ch);
                reader.close();

                String json = sb.toString();

                runOnUiThread(() -> webView.evaluateJavascript("addHospitalMarkers(" + json + ");", null));

            } catch (Exception e) {
                e.printStackTrace();
                runOnUiThread(() -> Toast.makeText(MainActivity.this, "Lỗi tải dữ liệu bệnh viện", Toast.LENGTH_SHORT).show());
            }
        }).start();
    }
}