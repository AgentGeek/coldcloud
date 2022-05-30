package network.revolutions.app.coldcloud.work;

import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.os.AsyncTask;
import android.widget.ImageView;

import java.io.InputStream;

import network.revolutions.app.coldcloud.object.Logger;

public class DownloadImageWork extends AsyncTask<String, Void, Bitmap> {

    private static final String TAG = "DownloadImageWork";
    private final ImageView imageView;

    public DownloadImageWork(ImageView imageView) {
        this.imageView = imageView;
    }

    protected Bitmap doInBackground(String... urls) {
        String url = urls[0];
        if (url.isEmpty()) return null;
        Bitmap bitmap = null;
        try {
            Logger.info(TAG, "Downloading: "+url);
            InputStream in = new java.net.URL(url).openStream();
            bitmap = BitmapFactory.decodeStream(in);
        } catch (Exception e) {
            Logger.error(e);
        }
        return bitmap;
    }

    protected void onPostExecute(Bitmap result) {
        if (result == null) return;
        imageView.setImageBitmap(result);
    }
}
