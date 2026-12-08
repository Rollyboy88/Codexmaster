package com.codexmaster.logger;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import java.io.BufferedReader;
import java.io.File;
import java.io.FileReader;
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
        Button btnShizuku = findViewById(R.id.btnRequestShizuku); 

        btnShizuku.setVisibility(android.view.View.GONE);

        crashFile = new File(getExternalFilesDir(null), "BGMI_CrashLogs.txt");

        // Background Service start karein
        Intent serviceIntent = new Intent(this, LogService.class);
        startService(serviceIntent);

        btnReadLogs.setOnClickListener(v -> {
            logTextView.setText("Reading logs...\n");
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
                if(crashFile.exists()) {
                    BufferedReader fileReader = new BufferedReader(new FileReader(crashFile));
                    String fileLine;
                    while ((fileLine = fileReader.readLine()) != null) {
                        logBuilder.append(fileLine).append("\n");
                    }
                    fileReader.close();
                } else {
                    logBuilder.append("No crashes recorded yet. Open BGMI and let it crash.");
                }
            } catch (Exception e) {
                logBuilder.append("Error: ").append(e.getMessage());
            }
            
            String finalLog = logBuilder.toString();
            runOnUiThread(() -> {
                logTextView.setText(finalLog);
                scrollView.post(() -> scrollView.fullScroll(ScrollView.FOCUS_DOWN));
            });
        }).start();
    }
}
