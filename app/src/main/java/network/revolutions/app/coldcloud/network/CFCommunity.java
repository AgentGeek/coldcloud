package network.revolutions.app.coldcloud.network;

import android.annotation.SuppressLint;
import android.content.Context;
import android.content.SharedPreferences;
import android.util.Log;
import android.widget.Toast;

import androidx.annotation.Nullable;

import com.android.volley.Request;
import com.android.volley.RequestQueue;
import com.android.volley.toolbox.BasicNetwork;
import com.android.volley.toolbox.HurlStack;
import com.android.volley.toolbox.NoCache;
import com.android.volley.toolbox.StringRequest;

import org.json.JSONException;
import org.json.JSONObject;

import java.util.ArrayList;

import network.revolutions.app.coldcloud.object.Category;
import network.revolutions.app.coldcloud.object.Certificate;
import network.revolutions.app.coldcloud.object.DNSRecord;
import network.revolutions.app.coldcloud.object.FirewallRule;
import network.revolutions.app.coldcloud.object.Mode;
import network.revolutions.app.coldcloud.object.Notification;
import network.revolutions.app.coldcloud.object.OriginCertificate;
import network.revolutions.app.coldcloud.object.Topic;
import network.revolutions.app.coldcloud.object.User;
import network.revolutions.app.coldcloud.object.Zone;

public class CFCommunity {

    public static final String BASE_URL = "https://community.cloudflare.com";

    private static final RequestQueue requestQ = initRequestQueue();

    /*
        Listener
     */

    public interface TopicListener { void onResult(boolean success, ArrayList<Topic> topics); }
    public interface CategoryListener { void onResult(boolean success, ArrayList<Category> categories); }

    /*
        Core
     */

    private static RequestQueue initRequestQueue() {
        RequestQueue rq = new RequestQueue(new NoCache(), new BasicNetwork(new HurlStack()));
        rq.start();
        return rq;
    }

    /*
        Request
     */

    public static void getLatest(Context context, int page, TopicListener listener) {
        @SuppressLint("DefaultLocale") final String url = String.format("%s/latest.json?ascending=false&page=%d", BASE_URL, page);

        CFRequest r = new CFRequest(Request.Method.GET, url, null, (result, body, error) -> {
            try {
                ArrayList<Topic> topics = Topic.parse(body.getJSONObject("topic_list").getJSONArray("topics"), context);
                listener.onResult(true, topics);
            } catch (Exception e) {
                e.printStackTrace();
                Toast.makeText(context, e.getMessage(), Toast.LENGTH_LONG).show();
                listener.onResult(false, new ArrayList<>());
            }
        });
        requestQ.add(r);
    }

    public static void getTop(Context context, int page, TopicListener listener) {
        @SuppressLint("DefaultLocale") final String url = String.format("%s/top.json?ascending=false&page=%d", BASE_URL, page);

        CFRequest r = new CFRequest(Request.Method.GET, url, null, (result, body, error) -> {
            try {
                ArrayList<Topic> topics = Topic.parse(body.getJSONObject("topic_list").getJSONArray("topics"), context);
                listener.onResult(true, topics);
            } catch (Exception e) {
                e.printStackTrace();
                Toast.makeText(context, e.getMessage(), Toast.LENGTH_LONG).show();
                listener.onResult(false, new ArrayList<>());
            }
        });
        requestQ.add(r);
    }

    public static void getCategories(Context context, CategoryListener listener) {
        final String url = String.format("%s/categories_and_latest", BASE_URL);

        CFRequest r = new CFRequest(Request.Method.GET, url, null, (result, body, error) -> {
            try {
                ArrayList<Category> categories = Category.parse(body.getJSONObject("category_list").getJSONArray("categories"), context);
                listener.onResult(true, categories);
            } catch (Exception e) {
                e.printStackTrace();
                Toast.makeText(context, e.getMessage(), Toast.LENGTH_LONG).show();
                listener.onResult(false, new ArrayList<>());
            }
        });
        requestQ.add(r);
    }

}
