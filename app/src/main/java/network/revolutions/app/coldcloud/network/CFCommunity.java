package network.revolutions.app.coldcloud.network;

import android.annotation.SuppressLint;
import android.content.Context;
import android.content.SharedPreferences;
import android.os.Looper;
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
import network.revolutions.app.coldcloud.object.Logger;
import network.revolutions.app.coldcloud.object.Mode;
import network.revolutions.app.coldcloud.object.Notification;
import network.revolutions.app.coldcloud.object.OriginCertificate;
import network.revolutions.app.coldcloud.object.Parser;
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
    public interface ResultListener { void onResult(boolean success); }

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
                ArrayList<Topic> topics = Topic.parse(body.getJSONObject("topic_list").getJSONArray("topics"), body.getJSONArray("users"), context);
                listener.onResult(true, topics);
            } catch (Exception e) {
                Logger.error(e);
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
                ArrayList<Topic> topics = Topic.parse(body.getJSONObject("topic_list").getJSONArray("topics"), body.getJSONArray("users"), context);
                listener.onResult(true, topics);
            } catch (Exception e) {
                Logger.error(e);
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
                Logger.error(e);
                Toast.makeText(context, e.getMessage(), Toast.LENGTH_LONG).show();
                listener.onResult(false, new ArrayList<>());
            }
        });
        requestQ.add(r);
    }

    @SuppressLint("DefaultLocale")
    public static void getContent(Context context, Topic topic, ResultListener listener) {
        final String url = String.format("%s/t/%d.json?track_visit=false", BASE_URL, topic.id);

        CFRequest r = new CFRequest(Request.Method.GET, url, null, (result, body, error) -> {
            try {
                topic.streams = Parser.parseIntList(body.getJSONObject("post_stream").getJSONArray("stream"));
                topic.posts = Topic.Post.parse(body.getJSONObject("post_stream").getJSONArray("posts"));
                if (body.has("accepted_answer") && !body.isNull("accepted_answer")) topic.solution = body.getJSONObject("accepted_answer").getInt("post_number");
                listener.onResult(true);
            } catch (Exception e) {
                Logger.error(e);
                Toast.makeText(context, e.getMessage(), Toast.LENGTH_LONG).show();
                listener.onResult(false);
            }
        });
        requestQ.add(r);
    }

    @SuppressLint("DefaultLocale")
    public static void getNextContent(Context context, Topic topic, ResultListener listener) {
        final String url = String.format("%s/t/%d/posts.json?%s", BASE_URL, topic.id, createUrlArgument(topic));
        Log.d("HERE", "getNextContent: "+url);

        CFRequest r = new CFRequest(Request.Method.GET, url, null, (result, body, error) -> {
            try {
                topic.posts.addAll(Topic.Post.parse(body.getJSONObject("post_stream").getJSONArray("posts")));
                listener.onResult(true);
            } catch (Exception e) {
                Logger.error(e);
                Toast.makeText(context, e.getMessage(), Toast.LENGTH_LONG).show();
                listener.onResult(false);
            }
        });
        requestQ.add(r);
    }

    private static String createUrlArgument(Topic topic) {
        StringBuilder arg = new StringBuilder();
        int step = topic.posts.size();
        while (step < topic.streams.size()) {
            arg.append("post_ids[]=").append(topic.streams.get(step));
            arg.append("&");
            step++;
            if (step > topic.posts.size()+10) break;
        }
        arg.delete(arg.length()-1, arg.length());
        return arg.toString();
    }

    /*
        Search

    public static void search(Context context, String search, TopicListener listener) {
        @SuppressLint("DefaultLocale") final String url = String.format("%s/search?q=%s&page=1", BASE_URL, search);

        CFRequest r = new CFRequest(Request.Method.GET, url, null, (result, body, error) -> {
            try {
                ArrayList<Topic> topics = Topic.parse(body.getJSONArray("topics"), body.getJSONArray("users"), context);
                listener.onResult(true, topics);
            } catch (Exception e) {
                e.printStackTrace();
                Toast.makeText(context, e.getMessage(), Toast.LENGTH_LONG).show();
                listener.onResult(false, new ArrayList<>());
            }
        });
        r.addedHeader.put("Accept", "application/json");
        requestQ.add(r);
    }
     */
}
