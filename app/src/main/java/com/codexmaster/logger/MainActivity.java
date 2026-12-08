package com.codexmaster.logger;

import android.content.Context;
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
import java.io.PrintWriter;
import java.io.StringWriter;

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
        Button btnShizuku = findViewById(R.id.btnRequestShizuku); // Purana button

        // Shizuku button ko hide kar dein kyunki ab hum bina shizuku ke chalayenge
        btnShizuku.setVisibility(android.view.View.GONE);

        // File path setup
        crashFile = new File(getExternalFilesDir(null), "CrashLogs.txt");

        // Crash Handler set karein
        Thread.setDefaultUncaughtExceptionHandler((thread, throwable) -> {
            StringWriter sw = new StringWriter();
            PrintWriter pw = new PrintWriter(sw);
            throwable.printStackTrace(pw);
            try {
                FileWriter fw = new FileWriter(crashFile, true);
                fw.write("--- CRASH AT: " + System.currentTimeMillis() + " ---\n");
                fw.write(sw.toString());
                fw.write("\n\n");
                fw.close();
            } catch (Exception e) {
                e.printStackTrace();
            }
            // App ko band karne do
            android.os.Process.killProcess(android.os.Process.myPid());
            System.exit(10);
        });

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
                // System crash logs read karein
                Process process = Runtime.getRuntime().exec("logcat -d -b crash");
                BufferedReader reader = new BufferedReader(new InputStreamReader(process.getInputStream()));
                String line;
                while ((line = reader.readLine()) != null) {
                    if (line.contains("FATAL") || line.contains("AndroidRuntime")) {
                        logBuilder.append(line).append("\n");
                    }
                }
                
                // Hamari saved file read karein
                if(crashFile.exists()) {
                    BufferedReader fileReader = new BufferedReader(new FileReader(crashFile));
                    String fileLine;
                    logBuilder.append("\n--- Saved App Crashes ---\n");
                    while ((fileLine = fileReader.readLine()) != null) {
                        logBuilder.append(fileLine).append("\n");
                    }
                    fileReader.close();
                } else {
                    logBuilder.append("\nNo app crashes saved yet.");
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
