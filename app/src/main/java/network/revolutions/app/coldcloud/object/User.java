package network.revolutions.app.coldcloud.object;

import android.content.Context;
import android.content.SharedPreferences;

import org.json.JSONException;
import org.json.JSONObject;

public class User {

    private static String EMAIL = "";
    private static String KEY = "";
    private static String ACCOUNT_ID = "";

    private static final String SP_NAME = "USER";
    private static final String TAG = "User";

    public static boolean isConnected(Context context) {
        SharedPreferences sharedP = context.getSharedPreferences(SP_NAME, Context.MODE_PRIVATE);

        String email = sharedP.getString("email", "");
        String apikey = sharedP.getString("apikey", "");

        return !email.isEmpty() && !apikey.isEmpty();
    }

    public static String getEmail(Context context) {
        if (!EMAIL.isEmpty()) return EMAIL;
        String email = context.getSharedPreferences(SP_NAME, Context.MODE_PRIVATE).getString("email", "");
        if (!email.isEmpty()) EMAIL = email;
        return email;
    }

    public static String getKey(Context context) {
        if (!KEY.isEmpty()) return KEY;
        String key = context.getSharedPreferences(SP_NAME, Context.MODE_PRIVATE).getString("apikey", "");
        if (!key.isEmpty()) KEY = key;
        return key;
    }

    public static String getAccountId(Context context) {
        if (!ACCOUNT_ID.isEmpty()) return ACCOUNT_ID;
        String id = context.getSharedPreferences(SP_NAME, Context.MODE_PRIVATE).getString("accountId", "");
        if (!id.isEmpty()) ACCOUNT_ID = id;
        return id;
    }

    public static void logout(Context context) {
        Logger.info(TAG, "Logout ...");
        SharedPreferences.Editor editor = context.getSharedPreferences(SP_NAME, Context.MODE_PRIVATE).edit();
        editor.putString("email", "");
        editor.putString("apikey", "");
        editor.putString("accountId", "");
        editor.apply();
    }

    public static void setAvatar(Context context, boolean male) {
        SharedPreferences.Editor editor = context.getSharedPreferences(SP_NAME, Context.MODE_PRIVATE).edit();
        editor.putBoolean("male", male);
        editor.apply();
    }

    public static boolean getAvatar(Context context) {
        SharedPreferences sharedP = context.getSharedPreferences(SP_NAME, Context.MODE_PRIVATE);
        return sharedP.getBoolean("male", true);
    }

    public static String parseAccountId(JSONObject body, Context context) throws JSONException {
        if (!body.getBoolean("success")) throw new JSONException("Error parsing account ID");
        if (body.getJSONArray("result").length() == 0) throw new JSONException("Error parsing account ID");

        JSONObject account = body.getJSONArray("result").getJSONObject(0);
        String id = account.getJSONObject("account").getString("id");

        // save
        context.getSharedPreferences(SP_NAME, Context.MODE_PRIVATE).edit().putString("accountId", id).apply();
        ACCOUNT_ID = id;

        return id;
    }
}
