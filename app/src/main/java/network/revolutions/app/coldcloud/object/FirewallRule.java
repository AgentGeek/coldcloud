package network.revolutions.app.coldcloud.object;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.util.ArrayList;

public class FirewallRule {

    public String id;
    public String action;
    public int priority = 0;
    public boolean paused;
    public String description;
    public String ref = "";
    public Filter filter;

    public static ArrayList<FirewallRule> parse(JSONArray list) throws JSONException {
        ArrayList<FirewallRule> done = new ArrayList<>();
        for (int i = 0; i < list.length(); i++) {
            done.add(parse(list.getJSONObject(i)));
        }
        return done;
    }

    public static FirewallRule parse(JSONObject data) throws JSONException {
        FirewallRule r = new FirewallRule();

        r.id = data.getString("id");
        r.action = data.getString("action");
        if (data.has("priority")) r.priority = data.getInt("priority");
        r.paused = data.getBoolean("paused");
        r.description = data.getString("description");
        if (data.has("ref")) r.ref = data.getString("ref");

        r.filter = Filter.parse(data.getJSONObject("filter"));

        return r;
    }

    /*
        Filter
     */

    private static class Filter {

        public String id;
        public String expression;
        public boolean paused;
        public String description = "";
        public String ref = "";

        public static Filter parse(JSONObject data) throws JSONException {
            Filter f = new Filter();

            f.id = data.getString("id");
            f.expression = data.getString("expression");
            f.paused = data.getBoolean("paused");
            if (data.has("description")) f.description = data.getString("description");
            if (data.has("ref")) f.ref = data.getString("ref");

            return f;
        }

    }
}