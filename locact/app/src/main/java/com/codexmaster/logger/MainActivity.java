package com.codexmaster.logger;

import android.content.pm.PackageManager;
import android.os.Bundle;
import android.widget.Button;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import java.io.BufferedReader;
import java.io.InputStreamReader;

import rikka.shizuku.Shizuku;

public class MainActivity extends AppCompatActivity {
    private TextView logTextView;
    private ScrollView scrollView;
    private static final int SHIZUKU_REQUEST_CODE = 1001;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        logTextView = findViewById(R.id.logTextView);
        scrollView = findViewById(R.id.scrollView);
        Button btnRequestShizuku = findViewById(R.id.btnRequestShizuku);
        Button btnReadLogs = findViewById(R.id.btnReadLogs);
        Button btnClearLogs = findViewById(R.id.btnClearLogs);

        // Shizuku Permission
        btnRequestShizuku.setOnClickListener(v -> {
            if (Shizuku.isPreV11() || Shizuku.checkSelfPermission() == PackageManager.PERMISSION_GRANTED) {
                Toast.makeText(this, "Permission Already Granted", Toast.LENGTH_SHORT).show();
            } else {
                Shizuku.requestPermission(SHIZUKU_REQUEST_CODE);
            }
        });

        // Read Crash Logs
        btnReadLogs.setOnClickListener(v -> {
            if (Shizuku.checkSelfPermission() == PackageManager.PERMISSION_GRANTED) {
                logTextView.setText("Fetching logs...\n");
                fetchCrashLogs();
            } else {
                Toast.makeText(this, "Grant Shizuku Permission First!", Toast.LENGTH_SHORT).show();
            }
        });

        // Clear Text
        btnClearLogs.setOnClickListener(v -> logTextView.setText(""));
    }

    private void fetchCrashLogs() {
        new Thread(() -> {
            StringBuilder logBuilder = new StringBuilder();
            try {
                // Shizuku ke zariye 'logcat' command run karna (crash buffer)
                Process process = Shizuku.newProcess(new String[]{"logcat", "-b", "crash", "-d", "-v", "time"}, null, null);
                BufferedReader reader = new BufferedReader(new InputStreamReader(process.getInputStream()));
                String line;
                while ((line = reader.readLine()) != null) {
                    // Sirf Fatal aur AndroidRuntime errors filter karna
                    if (line.contains("FATAL EXCEPTION") || line.contains("Fatal signal") || line.contains("AndroidRuntime")) {
                        logBuilder.append(line).append("\n");
                    }
                }
                process.waitFor();
            } catch (Exception e) {
                logBuilder.append("Error: ").append(e.getMessage());
            }
            
            runOnUiThread(() -> {
                if (logBuilder.length() == 0) {
                    logTextView.setText("No crashes found in recent logs.");
                } else {
                    logTextView.append(logBuilder.toString());
                    // Auto-scroll to bottom
                    scrollView.post(() -> scrollView.fullScroll(ScrollView.FOCUS_DOWN));
                }
            });
        }).start();
    }
}