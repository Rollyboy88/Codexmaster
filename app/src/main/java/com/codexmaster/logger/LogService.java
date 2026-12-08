package com.codexmaster.logger;

import android.app.Service;
import android.content.Intent;
import android.os.IBinder;
import java.io.BufferedReader;
import java.io.File;
import java.io.FileWriter;
import java.io.InputStreamReader;

public class LogService extends Service {
    private boolean isRunning = true;
    private File crashFile;

    @Override
    public void onCreate() {
        super.onCreate();
        crashFile = new File(getExternalFilesDir(null), "BGMI_CrashLogs.txt");
    }

    @Override
    public int onStartCommand(Intent intent, int flags, int startId) {
        new Thread(() -> {
            try {
                // Logcat command (bina root ke ye sirf apni app ke logs padh payega)
                Process process = Runtime.getRuntime().exec("logcat -b crash");
                BufferedReader reader = new BufferedReader(new InputStreamReader(process.getInputStream()));
                String line;
                while (isRunning && (line = reader.readLine()) != null) {
                    // Check karein agar BGMI ya koi bhi fatal error aaya hai
                    if (line.contains("FATAL") || line.contains("com.tencent.ig") || line.contains("com.pubg.imobile")) {
                        FileWriter fw = new FileWriter(crashFile, true);
                        fw.write(line + "\n");
                        fw.close();
                    }
                }
            } catch (Exception e) {
                e.printStackTrace();
            }
        }).start();
        return START_STICKY; // Agar system app ko kill kare toh dobara start ho jaye
    }

    @Override
    public void onDestroy() {
        isRunning = false;
        super.onDestroy();
    }

    @Override
    public IBinder onBind(Intent intent) {
        return null;
    }
}
