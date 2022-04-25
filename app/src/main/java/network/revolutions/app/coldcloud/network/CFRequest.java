package network.revolutions.app.coldcloud.network;

import android.content.Context;
import android.util.Log;

import androidx.annotation.Nullable;

import com.android.volley.NetworkResponse;
import com.android.volley.Response;
import com.android.volley.VolleyError;
import com.android.volley.toolbox.HttpHeaderParser;
import com.android.volley.toolbox.JsonObjectRequest;

import org.json.JSONObject;

import java.util.HashMap;
import java.util.Map;

import network.revolutions.app.coldcloud.object.User;

public class CFRequest extends JsonObjectRequest {

    private static final String TAG = "CFRequest";

    private final Listener listener;
    public String apikey = "";
    public String email = "";
    public HashMap<String, String> addedHeader = new HashMap<>();

    public interface Listener {
        void onResult(boolean result, JSONObject body, @Nullable Exception error);
    }
    public CFRequest(int method, String url, @Nullable JSONObject data, Listener listener) {
        super(method, url, data, response -> {
            Log.d(TAG, "CFRequest: We got a response");
            Log.d(TAG, "CFRequest: "+response.toString());
            listener.onResult(true, response, null);
        }, (error) -> {
            Log.d(TAG, "CFRequest: error !!");
            error.printStackTrace();
            listener.onResult(false, new JSONObject(), error);
        });
        this.listener = listener;
    }

    @Override
    protected VolleyError parseNetworkError(VolleyError volleyError) {
        NetworkResponse response = volleyError.networkResponse;

        if (volleyError.networkResponse == null) {
            Log.d(TAG, "parseNetworkError: status code null");
            volleyError.printStackTrace();
            return volleyError;
        }

        switch (response.statusCode) {
            case 400:
                return new VolleyError("400: Bad Request");
            case 401:
                return new VolleyError("401: Unauthorized");
            case 403:
                return new VolleyError("403: Forbidden");
            case 429:
                return new VolleyError("429: Too many request, please wait a few");
            case 405:
                return new VolleyError("405: Method not allowed, this is a core application error");
            case 415:
                return new VolleyError("415: Invalid JSON, this is a core application error");
            default:
                return volleyError;
        }
    }

    @Override
    protected Response<JSONObject> parseNetworkResponse(NetworkResponse response) {
        Log.d(TAG, "parseNetworkResponse: parse body : "+ response.statusCode);


        try {
            // just parse the body response
            String json = new String(response.data, HttpHeaderParser.parseCharset(response.headers));
            return Response.success(new JSONObject(json), HttpHeaderParser.parseCacheHeaders(response));
        } catch (Exception e) {
            // handle parsing error
            e.printStackTrace();
            return Response.error(new VolleyError(e.getMessage()));
        }
    }

    @Override
    protected void deliverResponse(JSONObject response) {
        Log.d(TAG, "deliverResponse: send parsed body");
        Log.d(TAG, "deliverResponse: body: "+response.toString());
        listener.onResult(true, response, null);
    }

    @Override
    public Map<String, String> getHeaders() {
        Log.d(TAG, "getHeaders: generating headers ...");

        Map<String, String>  headers = new HashMap<>();
        headers.put("User-Agent", "ColdCloud/O.1.1-beta1");
        headers.put("Content-Type", "application/json");
        headers.putAll(addedHeader);

        if (!apikey.isEmpty()) headers.put("X-Auth-Key", apikey);
        if (!email.isEmpty()) headers.put("X-Auth-Email", email);

        return headers;
    }

    public void load(Context context) {
        email = User.getEmail(context);
        apikey = User.getKey(context);
    }
}
