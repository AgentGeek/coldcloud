package network.revolutions.app.coldcloud.work;

import android.content.Context;

import androidx.work.ExistingPeriodicWorkPolicy;
import androidx.work.PeriodicWorkRequest;
import androidx.work.WorkManager;

import java.util.concurrent.TimeUnit;

import network.revolutions.app.coldcloud.object.AppParameter;

public class WorkerManager {

    private static final String BLOG = "BLOG";
    private static final String STATS = "STATS";

    public static void init(Context context) {
        WorkManager manager = WorkManager.getInstance(context);

        // blog work
        if (AppParameter.getBoolean(context, AppParameter.BLOG_NOTIFICATION, false)) {
            PeriodicWorkRequest blogWork = new PeriodicWorkRequest.Builder(BlogNotificationWorker.class, 1, TimeUnit.HOURS).build();
            manager.enqueueUniquePeriodicWork(BLOG, ExistingPeriodicWorkPolicy.KEEP, blogWork);
        } else {
            manager.cancelUniqueWork(BLOG);
        }

        // Daily Stat
        PeriodicWorkRequest statsWork = new PeriodicWorkRequest.Builder(DailyStatsWorker.class, 15, TimeUnit.MINUTES).build();
        manager.enqueueUniquePeriodicWork(STATS, ExistingPeriodicWorkPolicy.KEEP, statsWork);
    }

}
