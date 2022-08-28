package network.revolutions.lib.android.hamac;

import android.app.Application;
import android.content.pm.PackageInfo;
import android.content.pm.PackageManager;
import android.os.Build;

import org.json.JSONException;
import org.json.JSONObject;

import java.io.IOException;
import java.io.InputStreamReader;
import java.net.MalformedURLException;
import java.net.URL;

public class Config {

    // static
    public static int LOG_LINES = 1000;
    public static boolean AUTO_SEND = false;
    public static boolean RESTART = false;
    public static String ACTIVITY_ACTION = "";
    private static final String PLATFORM = "android";

    public CrashListener listener = null;
    public interface CrashListener {
        void onCrash(Throwable error);
        void appendData(JSONObject data) throws JSONException;
    }

    // required
    public Application app;
    public URL host;

    // related to debug
    private String packageName = "";
    private String versionName = "";
    private int versionCode = -1;

    // device
    private String manufacturer = "";
    private String brand = "";
    private String model = "";
    private String device = "";
    private int sdk = -1;

    public Config(Application app) throws PackageManager.NameNotFoundException {
        this.app = app;

        this.packageName = app.getPackageName();
        PackageInfo info = app.getPackageManager().getPackageInfo(packageName, 0);
        this.versionCode = info.versionCode;
        this.versionName = info.versionName;

        this.manufacturer = Build.MANUFACTURER;
        this.brand = Build.BRAND;
        this.model = Build.MODEL;
        this.device = Build.DEVICE;
        this.sdk = Build.VERSION.SDK_INT;
    }

    public static Config with(Application app) throws PackageManager.NameNotFoundException {
        Config config = new Config(app);
        return config;
    }

    public Config setHost(String host) throws MalformedURLException {
        this.host = new URL(host);
        return this;
    }

    public Config setListener(CrashListener listener) {
        this.listener = listener;
        return this;
    }

    public JSONObject toJSON() throws JSONException {
        JSONObject a = new JSONObject();
        a.put("package", packageName);
        a.put("code", versionCode);
        a.put("version", versionName);

        JSONObject d = new JSONObject();
        d.put("manufacturer", manufacturer);
        d.put("brand", brand);
        d.put("model", model);
        d.put("device", device);
        d.put("sdk", sdk);

        JSONObject data = new JSONObject();
        data.put("type", PLATFORM);
        data.put("device", d);
        data.put("app", a);
        data.put("stack_trace", getStackTrace());

        if (listener != null) listener.appendData(data);

        return data;
    }

    private String getStackTrace() {
        try {
            StringBuilder builder = new StringBuilder();
            String cmd = "logcat -d -v time";

            // get input stream
            Process process = Runtime.getRuntime().exec(cmd);
            InputStreamReader reader = new InputStreamReader(process.getInputStream());

            // read log
            char[] buffer = new char[1000];
            do
            {
                int n = reader.read(buffer, 0, buffer.length);
                if (n == -1) break;
                builder.append(buffer, 0, n);
            } while (true);

            reader.close();
            return builder.toString();
        } catch (IOException e) {
            e.printStackTrace();
            return e.getMessage();
        }
    }

}