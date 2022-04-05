package network.revolutions.app.coldcloud.object;

import android.util.Log;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.util.ArrayList;

public class CountryStat {

    public ArrayList<Country> countries = new ArrayList<Country>();

    public static CountryStat parse(JSONArray list) throws JSONException {
        CountryStat done = new CountryStat();
        for (int i = 0; i < list.length(); i++) {
            done = parse(done, list.getJSONObject(i).getJSONObject("sum").getJSONArray("countryMap"));
            //if (i > 0) return done;
        }

        for (Country c : done.countries) {
            Log.d("COUNTRY", "parse: "+String.format("%s %d %d", c.key, c.requests, c.threats));
        }

        return done;
    }

    public static CountryStat parse(CountryStat stat, JSONArray list) throws JSONException {
        for (int i = 0; i < list.length(); i++) {
            JSONObject actual = list.getJSONObject(i);
            boolean found = false;
            for (int j = 0; j < stat.countries.size(); j++) {
                if (stat.countries.get(j).key.equals(actual.getString("key"))) {
                    found = true;
                    stat.countries.get(j).requests += actual.getInt("requests");
                    stat.countries.get(j).threats += actual.getInt("threats");
                    break;
                }
            }

            if (!found) {
                Country country = new Country();
                country.key = actual.getString("key");
                country.requests = actual.getInt("requests");
                country.threats = actual.getInt("threats");
                stat.countries.add(country);
            }
        }
        return stat;
    }

    public static class Country {
        public String key;
        public int requests;
        public int threats;
    }

}
