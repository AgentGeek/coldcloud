package network.revolutions.app.coldcloud.work;

import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.widget.ImageView;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.net.HttpURLConnection;

import network.revolutions.app.coldcloud.object.Logger;

public class ImageManager {

    private static final String TAG = "ImageManager";

    public static Builder with(Context context) {
        return new Builder(context);
    }

    public static void verify(Context context) {
        try {
            String path = context.getExternalMediaDirs()[0].getPath() + "/img/";
            File folder = new File(path);
            if (!folder.isDirectory() || !folder.exists()) {
                Logger.info(TAG, String.format("%s, not found creating ...", folder.getAbsolutePath()));
                folder.mkdir();
            } else {
                Logger.info(TAG, String.format("%s, found", folder.getAbsolutePath()));
            }
        } catch (Exception e) {
            e.printStackTrace();
            Logger.error(e);
        }
    }

    private static void run(Builder builder) {
        // convert to id
        builder.id = getId(builder.source);
        Logger.info(TAG, String.format("From id: %s -> %s", builder.source, builder.id));

        // try load img from cache
        Bitmap bitmap = loadFromCache(builder);

        // download image if null
        if (bitmap == null) {
            Logger.info(TAG, String.format("%s not found in cache downloading ...", builder.id));
            bitmap = downloadImage(builder.source);
            saveImage(builder, bitmap);
        }

        // show image
        builder.imageView.setImageBitmap(bitmap);
    }

    private static Bitmap loadFromCache(Builder builder) {
        try {
            File file = new File(builder.context.getExternalMediaDirs()[0].getPath() + "/img/" + builder.id);
            if (!file.exists()) return null;
            return BitmapFactory.decodeFile(file.getPath());
        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
    }

    private static String getId(String source) {
        String id = source.replace("://", "");
        id = id.replace("https", "");
        id = id.replace("http", "");
        id = id.replace("/", "_");
        id = id.replace("?", "__");
        return id;
    }

    private static Bitmap downloadImage(String source) {
        try {
            java.net.URL url = new java.net.URL(source);
            HttpURLConnection connection = (HttpURLConnection) url.openConnection();
            connection.setDoInput(true);
            connection.connect();
            InputStream input = connection.getInputStream();
            return BitmapFactory.decodeStream(input);
        } catch (IOException e) {
            e.printStackTrace();
            return null;
        }
    }

    private static void saveImage(Builder builder, Bitmap bitmap) {
        File file = new File(builder.context.getExternalMediaDirs()[0].getPath() + "/img/" + builder.id);
        Logger.info(String.format("save image: %s", file.getPath()));

        try {
            if (!file.exists()) file.createNewFile();
            FileOutputStream out = new FileOutputStream(file.getPath());
            bitmap.compress(Bitmap.CompressFormat.PNG, 80, out);
        }catch (IOException e) {
            e.printStackTrace();
        }
    }

    /*
        Builder
     */

    public static class Builder implements Runnable {

        public String id;
        public String source = "";
        public ImageView imageView = null;
        public Context context;

        public Builder(Context context) {
            this.context = context;
        }

        public Builder load(String url) {
            this.source = url;
            return this;
        }

        public Builder into(ImageView view) {
            this.imageView = view;
            return this;
        }

        public void run() {
            ImageManager.run(this);
        }
    }

}
