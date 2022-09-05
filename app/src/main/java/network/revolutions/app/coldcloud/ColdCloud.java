package network.revolutions.app.coldcloud;

import android.annotation.SuppressLint;
import android.app.Application;
import android.util.Log;

import org.json.JSONException;
import org.json.JSONObject;

import network.revolutions.app.coldcloud.object.Logger;
import network.revolutions.app.coldcloud.object.Parser;
import network.revolutions.app.coldcloud.ui.LayoutManager;
import network.revolutions.app.coldcloud.work.ImageManager;
import network.revolutions.lib.android.hamac.Config;
import network.revolutions.lib.android.hamac.Hamac;

public class ColdCloud extends Application {

    @SuppressLint("DefaultLocale")
    @Override
    public void onCreate() {
        super.onCreate();
        Logger.init();
        Logger.info(String.format("Coldcloud %s [%d] Starting ...", BuildConfig.VERSION_NAME, BuildConfig.VERSION_CODE));
        ImageManager.start(this);
        LayoutManager.init(this);
        startHamac();
    }

    private void startHamac() {
        try {
            Config.LOG_LINES = 1000;
            Config.RESTART = false;
            Config.AUTO_SEND = false;
            Config.ACTIVITY_ACTION = "network.revolutions.app.coldcloud.SEND_LOG";
            Config config = Config.with(this).setHost(getString(R.string.hamac_url));
            config.setListener(new Config.CrashListener() {
                @Override
                public void onCrash(Throwable error) {
                    // oh no :(
                }

                @Override
                public void appendData(JSONObject data) throws JSONException {
                    data.put("logger", Parser.toStringList(Logger.logs));
                }
            });

            Hamac.init(config);
        } catch (Exception e) {
            e.printStackTrace();
            Log.d("ColdCloud", "Error Starting Hamac");
        }
    }

}
