package com.codexmaster.logger;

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
        Button btnStart = findViewById(R.id.btnRequestShizuku); // Renamed for Start
        Button btnReadLogs = findViewById(R.id.btnReadLogs);
        Button btnClearLogs = findViewById(R.id.btnClearLogs);

        btnStart.setText("START MONITORING");

        crashFile = new File(getExternalFilesDir(null), "Canary_CrashLogs.txt");

        // Start Monitoring Button
        btnStart.setOnClickListener(v -> {
            Toast.makeText(this, "Monitoring Started in Background!", Toast.LENGTH_LONG).show();
            // Yahan hum ek simple background thread start kar rahe hain
            startRootLogger(); 
            finishAffinity(); // App minimize ho jayegi
        });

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

    private void startRootLogger() {
        new Thread(() -> {
            try {
                // Root command run karein
                Process process = Runtime.getRuntime().exec("su");
                java.io.DataOutputStream os = new java.io.DataOutputStream(process.getOutputStream());
                // 'logcat' command run karein root ke through
                os.writeBytes("logcat -b crash -v time > " + crashFile.getAbsolutePath() + " &\n");
                os.writeBytes("exit\n");
                os.flush();
                process.waitFor();
            } catch (Exception e) {
                e.printStackTrace();
            }
        }).start();
    }

    private void fetchCrashLogs() {
        new Thread(() -> {
            StringBuilder logBuilder = new StringBuilder();
            try {
                if(crashFile.exists()) {
                    BufferedReader fileReader = new BufferedReader(new FileReader(crashFile));
                    String fileLine;
                    boolean found = false;
                    while ((fileLine = fileReader.readLine()) != null) {
                        // Sirf crash wali lines filter karein
                        if (fileLine.contains("FATAL") || fileLine.contains("signal") || fileLine.contains("Fault address") || fileLine.contains("pc 000000")) {
                            logBuilder.append(fileLine).append("\n");
                            found = true;
                        }
                    }
                    fileReader.close();
                    if(!found) logBuilder.append("No crashes detected yet. Play BGMI and crash it.");
                } else {
                    logBuilder.append("Start monitoring first!");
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
