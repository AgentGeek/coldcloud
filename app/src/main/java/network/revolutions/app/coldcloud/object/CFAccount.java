package network.revolutions.app.coldcloud.object;

import android.content.Context;

import androidx.annotation.Nullable;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.util.ArrayList;

import network.revolutions.app.coldcloud.network.CFApi;
import network.revolutions.app.coldcloud.ui.AccountManager;

public class CFAccount {

    public String id;
    public String name;
    public String type;
    public String creation;
    public String email;

    public int selectedZone = -1;
    public ArrayList<Zone> zones = new ArrayList<>();

    public static ArrayList<CFAccount> parse(JSONArray list) throws JSONException {
        ArrayList<CFAccount> done = new ArrayList<>();
        for (int i = 0; i < list.length(); i++) {
            done.add(parse(list.getJSONObject(i)));
        }
        return done;
    }

    public static CFAccount parse(JSONObject data) throws JSONException {
        CFAccount account = new CFAccount();

        account.id = data.getString("id");
        account.name = data.getString("name");
        account.email = account.name.replace("'s Account", "").toLowerCase();
        account.type = data.getString("type");
        account.creation = data.getString("created_on");

        return account;
    }

    public void refreshZone(Context context, @Nullable AccountManager.RefreshListener listener) {
        CFApi.getZones(context, id, new CFApi.ZoneListener() {
            @Override
            public void onResult(ArrayList<Zone> zones) {
                CFAccount.this.zones = zones;
                if (!zones.isEmpty()) selectedZone = 0;
                if (listener != null) listener.onRefresh();
            }

            @Override
            public void onError(Exception e) {
            }
        });
    }
}
