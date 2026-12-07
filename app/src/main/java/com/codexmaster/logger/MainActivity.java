package com.codexmaster.logger;

import android.os.Bundle;
import android.os.Environment;
import android.widget.Button;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import java.io.BufferedReader;
import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.InputStreamReader;

public class MainActivity extends AppCompatActivity {
    private TextView logTextView;
    private ScrollView scrollView;
    private File crashFile;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        logTextView = findViewById(R.id.logTextView);
        scrollView = findViewById(R.id.scrollView);
        Button btnReadLogs = findViewById(R.id.btnReadLogs);
        Button btnClearLogs = findViewById(R.id.btnClearLogs);

        // Crash logs file path
        crashFile = new File(Environment.getExternalStorageDirectory(), "CodexCrashLogs.txt");

        btnReadLogs.setOnClickListener(v -> {
            logTextView.setText("Fetching logs...\n");
            fetchCrashLogs();
        });

        btnClearLogs.setOnClickListener(v -> {
            logTextView.setText("");
            if(crashFile.exists()) crashFile.delete();
            Toast.makeText(this, "Logs Cleared", Toast.LENGTH_SHORT).show();
        });
    }

    private void fetchCrashLogs() {
        new Thread(() -> {
            StringBuilder logBuilder = new StringBuilder();
            try {
                // System logs read karne ki koshish (sirf apni app ke liye)
                Process process = Runtime.getRuntime().exec("logcat -d -b crash");
                BufferedReader reader = new BufferedReader(new InputStreamReader(process.getInputStream()));
                String line;
                while ((line = reader.readLine()) != null) {
                    if (line.contains("FATAL") || line.contains("AndroidRuntime")) {
                        logBuilder.append(line).append("\n");
                    }
                }
                
                // Agar purani crash file hai toh wo bhi padhein
                if(crashFile.exists()) {
                    BufferedReader fileReader = new BufferedReader(new FileReader(crashFile));
                    String fileLine;
                    logBuilder.append("\n--- Saved Logs ---\n");
                    while ((fileLine = fileReader.readLine()) != null) {
                        logBuilder.append(fileLine).append("\n");
                    }
                    fileReader.close();
                }

            } catch (Exception e) {
                logBuilder.append("Error: ").append(e.getMessage());
            }
            
            String finalLog = logBuilder.toString();
            runOnUiThread(() -> {
                if (finalLog.trim().isEmpty()) {
                    logTextView.setText("No crashes found.");
                } else {
                    logTextView.append(finalLog);
                    scrollView.post(() -> scrollView.fullScroll(ScrollView.FOCUS_DOWN));
                }
            });
        }).start();
    }
}
