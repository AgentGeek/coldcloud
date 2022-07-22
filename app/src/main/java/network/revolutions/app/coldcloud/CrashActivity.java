package network.revolutions.app.coldcloud;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.app.AppCompatDelegate;

import android.app.Activity;
import android.app.Application;
import android.content.Context;
import android.content.Intent;
import android.os.Build;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import com.android.volley.Request;
import com.android.volley.RequestQueue;
import com.android.volley.Response;
import com.android.volley.toolbox.BasicNetwork;
import com.android.volley.toolbox.HurlStack;
import com.android.volley.toolbox.JsonObjectRequest;
import com.android.volley.toolbox.NoCache;
import com.google.android.material.checkbox.MaterialCheckBox;

import org.json.JSONException;
import org.json.JSONObject;

import java.io.IOException;
import java.io.InputStreamReader;

import network.revolutions.app.coldcloud.object.Logger;
import network.revolutions.app.coldcloud.object.Parser;

public class CrashActivity extends AppCompatActivity {

    private static final String REPORT_URL = "https://coldcloud.app/report";
    private static final String TAG = "ErrorActivity";

    private ProgressBar progress;
    private TextView statusView;

    private StringBuilder builder = new StringBuilder();
    private JSONObject data = null;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(null);

        // set black theme and content
        AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_YES);
        setTheme(R.style.Theme_ColdCloud_Amoled);
        setContentView(R.layout.activity_error);

        Log.d(TAG, "onCreate: Starting");

        progress = findViewById(R.id.progress);
        statusView = findViewById(R.id.status);

        //extractStackTrace();
    }

    @Override
    protected void onResume() {
        super.onResume();
        extractStackTrace();
    }

    private void extractStackTrace() {
        try {
            // get device model
            String model = Build.MODEL;
            if (!model.startsWith(Build.MANUFACTURER)) model = Build.MANUFACTURER + " " + model;

            String cmd = "logcat -d -v time";

            // get input stream
            Process process = Runtime.getRuntime().exec(cmd);
            InputStreamReader reader = new InputStreamReader (process.getInputStream());

            // write output stream
            builder.append("Android version: ").append(Build.VERSION.SDK_INT).append("\n");
            builder.append("Device: ").append(model).append("\n");
            builder.append("App version: ").append(BuildConfig.VERSION_NAME).append("\n");

            // read log
            char[] buffer = new char[1000];
            do
            {
                int n = reader.read(buffer, 0, buffer.length);
                if (n == -1) break;
                builder.append(buffer, 0, n);
            } while (true);

            reader.close();
            create(model);
        } catch (IOException e) {
            e.printStackTrace();
            status(true, "Error: reading stack trace");
            Toast.makeText(this, "Error reading stack trace", Toast.LENGTH_LONG).show();
        }
    }

    private void create(String model) {
        try {
            data = new JSONObject();
            data.put("platform", "android");
            data.put("os_version", Build.VERSION.SDK_INT);
            data.put("model", model);
            data.put("app_version", BuildConfig.VERSION_NAME);
            data.put("stack_trace", builder.toString());
            data.put("log", Parser.toStringList(Logger.logs));
            status(false, "Stack Trace ready to be send");
            sendIfAlwaysEnable();
        } catch (JSONException e) {
            e.printStackTrace();
            status(true, "Error: creating JSON data");
            Toast.makeText(this, e.getLocalizedMessage(), Toast.LENGTH_LONG).show();
        }
    }

    private void status(boolean error, String label) {
        statusView.setText(label);
        statusView.setTextColor(getColor(error ? R.color.cf_status_red : R.color.cf_status_green));
        progress.setVisibility(View.INVISIBLE);
        if (!error) showSend();
    }

    private void showSend() {
        findViewById(R.id.send_stack_trace).setOnClickListener(view -> send());
        findViewById(R.id.dont_send_stack_trace).setOnClickListener(view -> {
            getSharedPreferences("CRASH", MODE_PRIVATE).edit().putBoolean("avoid_restart", true).apply();
            finish();
        });
        findViewById(R.id.send_layout).setVisibility(View.VISIBLE);
    }

    private void send() {
        registerAlways();
        if (data == null) {
            status(true, "Data is null");
            return;
        }

        status(true, "Sending ...");
        progress.setVisibility(View.VISIBLE);
        JsonObjectRequest request = new JsonObjectRequest(Request.Method.POST, REPORT_URL, data, response -> {
            getSharedPreferences("CRASH", MODE_PRIVATE).edit().putBoolean("avoid_restart", true).apply();
            finish();
            Toast.makeText(CrashActivity.this, getString(R.string.thanks_report), Toast.LENGTH_LONG).show();
        }, (Response.ErrorListener) error -> {
            error.printStackTrace();
            progress.setVisibility(View.VISIBLE);
            status(false, error.getLocalizedMessage());
        });

        RequestQueue rq = new RequestQueue(new NoCache(), new BasicNetwork(new HurlStack()));
        rq.start();
        rq.add(request);
    }

    private void registerAlways() {
        MaterialCheckBox checkBox = findViewById(R.id.always_send_crash);
        if (checkBox.isChecked()) getSharedPreferences("CRASH", MODE_PRIVATE).edit().putBoolean("always_send", true).apply();
    }

    private void sendIfAlwaysEnable() {
        if (!getSharedPreferences("CRASH", MODE_PRIVATE).getBoolean("always_send", false)) return;

        ((MaterialCheckBox) findViewById(R.id.always_send_crash)).setChecked(true);
        send();
    }

    /*
        Registration part
     */

    public static void init(Application app) {
        app.registerActivityLifecycleCallbacks(new Application.ActivityLifecycleCallbacks() {
            @Override
            public void onActivityCreated(@NonNull Activity activity, @Nullable Bundle bundle) {
                boolean exit = activity.getSharedPreferences("CRASH", Context.MODE_PRIVATE).getBoolean("avoid_restart", false);
                Log.d(TAG, "onActivityCreated: VERIFY START: "+exit);
                if (!exit) return;

                activity.getSharedPreferences("CRASH", Context.MODE_PRIVATE).edit().putBoolean("avoid_restart", false).apply();
                activity.finish();
                System.exit(0);
            }

            @Override public void onActivityStarted(@NonNull Activity activity) {}
            @Override public void onActivityResumed(@NonNull Activity activity) {}
            @Override public void onActivityPaused(@NonNull Activity activity) {}
            @Override public void onActivityStopped(@NonNull Activity activity) {}
            @Override public void onActivitySaveInstanceState(@NonNull Activity activity, @NonNull Bundle bundle) {}
            @Override public void onActivityDestroyed(@NonNull Activity activity) {}
        });

        Thread.setDefaultUncaughtExceptionHandler((thread, throwable) -> {
            Log.d(TAG, "uncaughtException: APPLICATION CRASH !");
            throwable.printStackTrace();

            Intent intent = new Intent();
            intent.setAction ("network.revolutions.app.coldcloud.SEND_LOG");
            intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TASK);
            intent.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP);
            intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK); // required when starting from Application

            app.startActivity(intent);

            System.exit(1);
        });
    }
}