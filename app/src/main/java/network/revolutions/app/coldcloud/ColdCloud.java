package network.revolutions.app.coldcloud;

import android.annotation.SuppressLint;
import android.app.Application;
import android.content.Intent;
import android.util.Log;

import network.revolutions.app.coldcloud.object.Logger;
import network.revolutions.app.coldcloud.work.ImageManager;

public class ColdCloud extends Application {

    @SuppressLint("DefaultLocale")
    @Override
    public void onCreate() {
        super.onCreate();
        Logger.init();
        Logger.info(String.format("Coldcloud %s [%d] Starting ...", BuildConfig.VERSION_NAME, BuildConfig.VERSION_CODE));
        ImageManager.verify(this);
        //Thread.setDefaultUncaughtExceptionHandler((thread, e) -> handleUncaughtException (thread, e));
    }

    private void handleUncaughtException(Thread thread, Throwable e) {
        e.printStackTrace();
        Log.d("ColdCloud", "uncaught error, run error activity");
        Intent intent = new Intent(getApplicationContext(), ErrorActivity.class);
        startActivity(intent);


        //Toast.makeText(this, "ERROR HANDLED", Toast.LENGTH_SHORT).show();
    }
}
