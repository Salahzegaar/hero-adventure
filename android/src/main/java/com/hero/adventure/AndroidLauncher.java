package com.hero.adventure;

import android.os.Bundle;
import android.os.Environment;
import android.widget.Toast;
import android.util.Log;
import com.badlogic.gdx.backends.android.AndroidApplication;
import com.badlogic.gdx.backends.android.AndroidApplicationConfiguration;
import java.io.File;
import java.io.FileWriter;
import java.io.PrintWriter;
import java.io.StringWriter;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

public class AndroidLauncher extends AndroidApplication {
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        
        // Setup crash handler
        Thread.setDefaultUncaughtExceptionHandler(new Thread.UncaughtExceptionHandler() {
            @Override
            public void uncaughtException(Thread thread, Throwable ex) {
                String timestamp = new SimpleDateFormat("yyyy-MM-dd_HH-mm-ss", Locale.getDefault()).format(new Date());
                StringWriter sw = new StringWriter();
                ex.printStackTrace(new PrintWriter(sw));
                String stackTrace = sw.toString();
                
                // Write to file
                File crashFile = new File(getExternalFilesDir(null), "crash_" + timestamp + ".txt");
                try (FileWriter fw = new FileWriter(crashFile)) {
                    fw.write("Crash at: " + timestamp + "\n");
                    fw.write("Thread: " + thread.getName() + "\n");
                    fw.write("Exception: " + ex.getClass().getName() + "\n");
                    fw.write("Message: " + ex.getMessage() + "\n\n");
                    fw.write(stackTrace);
                } catch (Exception e) {
                    Log.e("CrashHandler", "Failed to write crash file", e);
                }
                
                // Show toast
                runOnUiThread(() -> {
                    Toast.makeText(AndroidLauncher.this, 
                        "Crash! Log saved to: " + crashFile.getAbsolutePath(), 
                        Toast.LENGTH_LONG).show();
                });
                
                Log.e("CrashHandler", "Uncaught exception", ex);
            }
        });
        
        AndroidApplicationConfiguration config = new AndroidApplicationConfiguration();
        config.useImmersiveMode = true;
        config.numSamples = 2;
        config.r = config.g = config.b = config.a = 8;
        config.depth = 16;
        config.stencil = 8;
        
        initialize(new HeroAdventure(), config);
    }
}