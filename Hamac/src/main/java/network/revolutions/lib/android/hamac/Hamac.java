package network.revolutions.lib.android.hamac;

import android.app.Activity;
import android.app.Application;
import android.content.Context;
import android.content.Intent;
import android.os.Bundle;
import android.util.Log;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.nio.charset.StandardCharsets;

public class Hamac {

    private static Config config = null;

    private static final String TAG = "Hamac";
    private static final String COLL = "HAMAC";

    private static boolean KILL_NEXT = false;

    public static void init(Config config) {
        Hamac.config = config;
        register();
    }

    private static void register() {
        if (config == null) return;

        config.app.registerActivityLifecycleCallbacks(new Application.ActivityLifecycleCallbacks() {
            @Override
            public void onActivityCreated(@NonNull Activity activity, @Nullable Bundle bundle) {
                if (KILL_NEXT) {
                    activity.finish();
                    System.exit(0);
                }

                boolean kill = activity.getIntent().getBooleanExtra("KILL_AT_END", false);
                Log.d(TAG, "onActivityCreated: kill on end ? "+kill);

                boolean exit = config.app.getSharedPreferences(COLL, Context.MODE_PRIVATE).getBoolean("avoid_restart", false);

                Log.d(TAG, "onActivityCreated: avoid restart ? "+exit);
                String action = activity.getIntent().getAction();
                Log.d(TAG, "onActivityCreated: running activity: " + activity);
                if (action != null && action.equals(Config.ACTIVITY_ACTION)) {
                    //config.app.getSharedPreferences(COLL, Context.MODE_PRIVATE).edit().putBoolean("avoid_restart", true).apply();
                } else if (exit) {
                    //activity.getSharedPreferences(COLL, Context.MODE_PRIVATE).edit().putBoolean("avoid_restart", false).apply();
                    activity.finishAndRemoveTask();
                    System.exit(10);
                }
            }

            @Override public void onActivityStopped(@NonNull Activity activity) {
                boolean exit = activity.getIntent().getBooleanExtra("KILL_AT_END", false);
                Log.d(TAG, "onActivityStopped: " + exit);
                KILL_NEXT = exit;
            }

            @Override public void onActivityStarted(@NonNull Activity activity) {}
            @Override public void onActivityResumed(@NonNull Activity activity) {}
            @Override public void onActivityPaused(@NonNull Activity activity) {}
            @Override public void onActivitySaveInstanceState(@NonNull Activity activity, @NonNull Bundle bundle) {}
            @Override public void onActivityDestroyed(@NonNull Activity activity) {}
        });

        Thread.setDefaultUncaughtExceptionHandler((thread, throwable) -> {
            Log.d(TAG, "----- Application Crash -----");
            throwable.printStackTrace();

            // send to listener the crash
            if (config.listener != null) config.listener.onCrash(throwable);

            // check auto send
            if (Config.AUTO_SEND) sendCrash();

            // check for custom activity
            if (!Config.ACTIVITY_ACTION.isEmpty()) {
                // run custom activity
                Intent intent = new Intent();
                intent.setAction(Config.ACTIVITY_ACTION);
                intent.putExtra("KILL_AT_END", true);
                intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TASK);
                intent.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP);
                intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK); // required when starting from Application

                config.app.startActivity(intent);
            }

            System.exit(1);
        });
    }

    private static void sendCrash() {
        try {
            HttpURLConnection connection = (HttpURLConnection) config.host.openConnection();
            connection.setRequestMethod("POST");
            connection.setRequestProperty("Content-Type", "application/json");
            connection.setDoOutput(true);
            connection.connect();

            OutputStream stream = connection.getOutputStream();
            byte[] content = config.toJSON().toString().getBytes(StandardCharsets.UTF_8);
            stream.write(content, 0, content.length);

        } catch (Exception e) {
            e.printStackTrace();
            Log.d(TAG, "Error sending crash report");
        }
    }
}
