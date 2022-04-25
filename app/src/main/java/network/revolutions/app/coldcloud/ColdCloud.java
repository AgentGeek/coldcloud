package network.revolutions.app.coldcloud;

import android.app.Application;
import android.content.Intent;
import android.util.Log;

import network.revolutions.app.coldcloud.work.ImageManager;

public class ColdCloud extends Application {

    @Override
    public void onCreate() {
        super.onCreate();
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
