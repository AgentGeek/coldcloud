package network.revolutions.app.coldcloud.network;

import android.content.Context;
import android.content.SharedPreferences;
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

import network.revolutions.app.coldcloud.object.Logger;
import network.revolutions.app.coldcloud.object.OriginCertificate;
import network.revolutions.app.coldcloud.object.User;
import network.revolutions.app.coldcloud.object.Certificate;
import network.revolutions.app.coldcloud.object.DNSRecord;
import network.revolutions.app.coldcloud.object.FirewallRule;
import network.revolutions.app.coldcloud.object.Mode;
import network.revolutions.app.coldcloud.object.Notification;
import network.revolutions.app.coldcloud.object.Zone;

public class CFApi {

    private static final String TAG = "CFApi";

    public static final int TYPE_MASTER_KEY = 0;
    public static final int TYPE_TOKEN = 1;

    public static final String API_URL = "https://api.cloudflare.com/client/v4";
    public static final String STATUS_URL = "https://www.cloudflarestatus.com/";
    public static final String BLOG_URL = "https://blog.cloudflare.com/page/";

    private static final RequestQueue requestQ = initRequestQueue();

    /*
        Listener
     */

    public interface TestListener { void onResult(boolean connected, @Nullable Exception error); }
    public interface ZoneListener { void onResult(boolean success, ArrayList<Zone> zones); }
    public interface DNSListener { void onResult(boolean success, ArrayList<DNSRecord> records); }
    public interface CertificateListener { void onResult(boolean success, ArrayList<Certificate> certificates); }
    public interface OriginCertificateListener { void onResult(boolean success, ArrayList<OriginCertificate> certificates); }
    public interface ModeListener { void onResult(boolean success, Mode devMode); }
    public interface RuleListener { void onResult(boolean success, ArrayList<FirewallRule> rules); }
    public interface JSONListener { void onResult(boolean success, JSONObject body); }
    public interface HTMLListener { void onResult(boolean success, String html); }
    public interface NotificationListener { void onResult(boolean success, ArrayList<Notification> notifications); }
    public interface StringListener { void onResult(boolean success, String result); }
    /*
        Core
     */

    private static RequestQueue initRequestQueue() {
        RequestQueue rq = new RequestQueue(new NoCache(), new BasicNetwork(new HurlStack()));
        rq.start();
        return rq;
    }

    public static void testAndSave(Context context, String email, String apikey, TestListener listener) {
        final String url = API_URL + "/zones";

        CFRequest r = new CFRequest(context, Request.Method.GET, url, null, (result, body, error) -> {
            if (!result) {
                if (error != null) error.printStackTrace();
                listener.onResult(false, error);
                return;
            }

            try {
                if (!body.getBoolean("success")) {
                    if (body.getJSONArray("errors").length() > 0) listener.onResult(false, new Exception(body.getJSONArray("errors").getJSONObject(0).getString("message")));
                    else listener.onResult(false, new Exception("Error reading cloudflare response"));
                } else {
                    saveCredential(context, email, apikey, CFApi.TYPE_MASTER_KEY);
                    listener.onResult(true, null);
                }
            } catch (JSONException e) {
                Logger.error(e);
                listener.onResult(false, e);
            }
        });

        r.email = email;
        r.apikey = apikey;
        requestQ.add(r);
    }

    public static void verifyToken(Context context, String token, TestListener listener) {
        final String url = API_URL + "/user/tokens/verify";

        CFRequest r = new CFRequest(context, Request.Method.GET, url, null, (result, body, error) -> {
            if (!result) {
                if (error != null) {
                    error.printStackTrace();
                    Toast.makeText(context, error.getLocalizedMessage(), Toast.LENGTH_SHORT).show();
                }
                listener.onResult(false, error);
                return;
            }

            try {
                if (!body.getBoolean("success")) {
                    if (body.getJSONArray("errors").length() > 0) Toast.makeText(context, body.getJSONArray("errors").getJSONObject(0).getString("message"), Toast.LENGTH_SHORT).show();
                    else Toast.makeText(context, "Error reading cloudflare response", Toast.LENGTH_SHORT).show();
                    listener.onResult(false, new Exception("Error reading cloudflare response"));
                } else {
                    saveCredential(context, "Token User", token, CFApi.TYPE_TOKEN);
                    listener.onResult(true, null);
                }
            } catch (JSONException e) {
                Logger.error(e);
                Toast.makeText(context, e.getLocalizedMessage(), Toast.LENGTH_SHORT).show();
                listener.onResult(false, e);
            }
        });

        r.apikey = token;
        r.mode = CFApi.TYPE_TOKEN;
        requestQ.add(r);
    }

    private static void saveCredential(Context context, String email, String apikey, int mode) {
        Logger.info(TAG, "Saving credentials ...");
        SharedPreferences.Editor editor = context.getSharedPreferences("USER", Context.MODE_PRIVATE).edit();
        editor.putString("email", email);
        editor.putString("apikey", apikey);
        editor.putInt("mode", mode);
        editor.apply();
    }

    /*
        Account
     */

    public static void getAccountId(Context context, StringListener listener) {
        final String url = API_URL + "/memberships";

        CFRequest r = new CFRequest(context, Request.Method.GET, url, null, (result, body, error) -> {
            try {
                String accountId = User.parseAccountId(body, context);
                listener.onResult(true, accountId);
            } catch (Exception e) {
                Logger.error(e);
                Toast.makeText(context, e.getMessage(), Toast.LENGTH_LONG).show();
                listener.onResult(false, "");
            }
        });

        r.load(context);
        requestQ.add(r);
    }

    /*
        Status
    */

    public static void getStatus(Context context, HTMLListener listener) {
        StringRequest r = new StringRequest(Request.Method.GET, STATUS_URL, response -> listener.onResult(true, response), error -> {
            Logger.error(error);
            listener.onResult(false, error.toString());
        });

        requestQ.add(r);
    }

    public static void getBlogPosts(int page, HTMLListener listener) {
        String url = BLOG_URL + page;

        StringRequest r = new StringRequest(Request.Method.GET, url, response -> listener.onResult(true, response), error -> {
            Logger.error(error);
            listener.onResult(false, error.toString());
        });

        requestQ.add(r);
    }

    public static void getBlogPost(String url, HTMLListener listener) {
        StringRequest r = new StringRequest(Request.Method.GET, url, response -> listener.onResult(true, response), error -> {
            Logger.error(error);
            listener.onResult(false, error.toString());
        });

        requestQ.add(r);
    }

    /*
        Zones
     */

    public static void getZones(Context context, ZoneListener listener) {
        final String url = API_URL + "/zones?per_page=200";

        CFRequest r = new CFRequest(context, Request.Method.GET, url, null, (result, body, error) -> {
            try {
                ArrayList<Zone> zones = Zone.parse(body.getJSONArray("result"));
                listener.onResult(true, zones);
            } catch (Exception e) {
                Logger.error(e);
                Toast.makeText(context, e.getMessage(), Toast.LENGTH_LONG).show();
                listener.onResult(false, new ArrayList<>());
            }
        });

        r.load(context);
        requestQ.add(r);
    }

     /*
        DNS Record
     */

    public static void getDNSRecords(Context context, String zoneId, DNSListener listener) {
        final String url = String.format("%s/zones/%s/dns_records", API_URL, zoneId);

        CFRequest r = new CFRequest(context, Request.Method.GET, url, null, (result, body, error) -> {
            try {
                if (error != null) {
                    listener.onResult(false, new ArrayList<>());
                } else {
                    ArrayList<DNSRecord> records = DNSRecord.parse(body.getJSONArray("result"));
                    listener.onResult(true, records);
                }
            } catch (Exception e) {
                Logger.error(e);
                Toast.makeText(context, e.getMessage(), Toast.LENGTH_LONG).show();
                listener.onResult(false, new ArrayList<>());
            }
        });

        r.load(context);
        requestQ.add(r);
    }

    public static void addDNSRecords(Context context, String zoneId, JSONObject record, JSONListener listener) {
        final String url = String.format("%s/zones/%s/dns_records", API_URL, zoneId);

        CFRequest r = new CFRequest(context, Request.Method.POST, url, record, (result, body, error) -> {
            try {
                if (error != null) listener.onResult(false, new JSONObject());
                else listener.onResult(body.getBoolean("success"), body);
            } catch (Exception e) {
                Logger.error(e);
                Toast.makeText(context, e.getMessage(), Toast.LENGTH_LONG).show();
                listener.onResult(false, new JSONObject());
            }
        });

        r.load(context);
        requestQ.add(r);
    }

    public static void editDNSRecord(Context context, String zoneId, JSONObject record, String recordId, JSONListener listener) {
        final String url = String.format("%s/zones/%s/dns_records/%s", API_URL, zoneId, recordId);

        CFRequest r = new CFRequest(context, Request.Method.PATCH, url, record, (result, body, error) -> {
            try {
                listener.onResult(body.getBoolean("success"), body);
            } catch (Exception e) {
                Logger.error(e);
                Toast.makeText(context, e.getMessage(), Toast.LENGTH_LONG).show();
                listener.onResult(false, new JSONObject());
            }
        });

        r.load(context);
        requestQ.add(r);
    }

    public static void deleteDNSRecord(Context context, String zoneId, DNSRecord record, JSONListener listener) {
        final String url = String.format("%s/zones/%s/dns_records/%s", API_URL, zoneId, record.recordId);

        CFRequest r = new CFRequest(context, Request.Method.DELETE, url, null, (result, body, error) -> {
            try {
                listener.onResult(body.getBoolean("success"), body);
            } catch (Exception e) {
                Logger.error(e);
                Toast.makeText(context, e.getMessage(), Toast.LENGTH_LONG).show();
                listener.onResult(false, new JSONObject());
            }
        });

        r.load(context);
        requestQ.add(r);
    }

    /*
        Notifications
     */

    public static void getNotifications(Context context, NotificationListener listener) {
        final String url = String.format("%s/accounts/%s/alerting/v3/history?page=1&per_page=30", API_URL, User.getAccountId(context));

        CFRequest r = new CFRequest(context, Request.Method.GET, url, null, (result, body, error) -> {
            try {
                if (!result) {
                    listener.onResult(false, new ArrayList<>());
                    return;
                }
                if (body.isNull("result"))
                    listener.onResult(true, new ArrayList<>());
                else
                    listener.onResult(true, Notification.parse(body.getJSONArray("result")));
            } catch (Exception e) {
                Logger.error(e);
                Toast.makeText(context, e.getMessage(), Toast.LENGTH_LONG).show();
                listener.onResult(false, new ArrayList<>());
            }
        });

        r.load(context);
        requestQ.add(r);
    }

    /*
        Graphql
     */

    public static void graphql(Context context, JSONObject data, JSONListener listener) {
        final String url = API_URL+"/graphql";

        CFRequest r = new CFRequest(context, Request.Method.POST, url, data, (result, body, error) -> {
            try {
                if (body.isNull("data")) {
                    Logger.warning(TAG, "Graphql data is null");
                    listener.onResult(false, body);
                } else if (!body.getJSONObject("data").has("viewer")) {
                    Logger.warning(TAG, "No viewer body");
                    Toast.makeText(context, "No viewer body", Toast.LENGTH_LONG).show();
                    listener.onResult(false, body);
                } else {
                    listener.onResult(true, body);
                }
            } catch (Exception e) {
                Logger.error(e);
                Toast.makeText(context, e.getMessage(), Toast.LENGTH_LONG).show();
                listener.onResult(false, body);
            }
        });

        r.load(context);
        requestQ.add(r);
    }

    /*
        Firewall
     */

    public static void getFirewallRules(Context context, String zoneId, RuleListener listener) {
        final String url = String.format("%s/zones/%s/firewall/rules?per_page=100", API_URL, zoneId);

        CFRequest r = new CFRequest(context, Request.Method.GET, url, null, (result, body, error) -> {
            try {
                if (error != null) {
                    listener.onResult(false, new ArrayList<>());
                } else {
                    ArrayList<FirewallRule> rules = FirewallRule.parse(body.getJSONArray("result"));
                    listener.onResult(true, rules);
                }
            } catch (Exception e) {
                Logger.error(e);
                Toast.makeText(context, e.getMessage(), Toast.LENGTH_LONG).show();
                listener.onResult(false, new ArrayList<>());
            }
        });

        r.load(context);
        requestQ.add(r);
    }

    public static void addFirewallRule(Context context, String zoneId, JSONObject rule, JSONListener listener) {
        final String url = String.format("%s/zones/%s/firewall/access_rules/rules", API_URL, zoneId);

        CFRequest r = new CFRequest(context, Request.Method.POST, url, rule, (result, body, error) -> {
            try {
                listener.onResult(body.getBoolean("success"), body);
            } catch (Exception e) {
                Logger.error(e);
                Toast.makeText(context, e.getMessage(), Toast.LENGTH_LONG).show();
                listener.onResult(false, new JSONObject());
            }
        });

        r.load(context);
        requestQ.add(r);
    }

    /*
        Settings
     */

    public static void getSetting(Context context, String zoneId, String key, JSONListener listener) {
        final String url = String.format("%s/zones/%s/settings/%s", API_URL, zoneId, key);

        CFRequest r = new CFRequest(context, Request.Method.GET, url, null, (result, body, error) -> {
            try {
                if (!result) {
                    listener.onResult(false, new JSONObject());
                } else {
                    listener.onResult(true, body.getJSONObject("result"));
                }
            } catch (Exception e) {
                Logger.error(e);
                Toast.makeText(context, e.getMessage(), Toast.LENGTH_LONG).show();
                listener.onResult(false, new JSONObject());
            }
        });

        r.load(context);
        requestQ.add(r);
    }

    public static void setSetting(Context context, Zone zone, String key, String value, JSONListener listener, String valueKey, String requiredPlan) {
        final String url = String.format("%s/zones/%s/settings/%s", API_URL, zone.zoneId, key);

        try {
            JSONObject data = new JSONObject();
            data.put(valueKey, value);

            sendPatchSettings(context, url, data, listener, zone, requiredPlan);
        } catch (JSONException e) {
            Logger.error(e);
            Toast.makeText(context, e.getMessage(), Toast.LENGTH_LONG).show();
            listener.onResult(false, new JSONObject());
        }
    }

    public static void setSetting(Context context, Zone zone, String key, boolean value, JSONListener listener, String valueKey, String requiredPlan) {
        final String url = String.format("%s/zones/%s/settings/%s", API_URL, zone.zoneId, key);

        try {
            JSONObject data = new JSONObject();
            data.put(valueKey, value);

            sendPatchSettings(context, url, data, listener, zone, requiredPlan);
        } catch (JSONException e) {
            Logger.error(e);
            Toast.makeText(context, e.getMessage(), Toast.LENGTH_LONG).show();
            listener.onResult(false, new JSONObject());
        }
    }

    public static void setSetting(Context context, Zone zone, String key, JSONObject value, JSONListener listener, String valueKey, String requiredPlan) {
        final String url = String.format("%s/zones/%s/settings/%s", API_URL, zone.zoneId, key);

        try {
            JSONObject data = new JSONObject();
            data.put(valueKey, value);

            sendPatchSettings(context, url, data, listener, zone, requiredPlan);
        } catch (JSONException e) {
            Logger.error(e);
            Toast.makeText(context, e.getMessage(), Toast.LENGTH_LONG).show();
            listener.onResult(false, new JSONObject());
        }
    }

    public static void setSetting(Context context, Zone zone, String key, int value, JSONListener listener, String valueKey, String requiredPlan) {
        final String url = String.format("%s/zones/%s/settings/%s", API_URL, zone.zoneId, key);

        try {
            JSONObject data = new JSONObject();
            data.put(valueKey, value);

            sendPatchSettings(context, url, data, listener, zone, requiredPlan);
        } catch (JSONException e) {
            Logger.error(e);
            Toast.makeText(context, e.getMessage(), Toast.LENGTH_LONG).show();
            listener.onResult(false, new JSONObject());
        }
    }

    private static void sendPatchSettings(Context context, String url, JSONObject data, JSONListener listener, Zone zone, String requiredPlan) {
        if (!zone.hasRequiredPlan(requiredPlan, context)) {
            listener.onResult(false, new JSONObject());
            return;
        }

        CFRequest r = new CFRequest(context, Request.Method.PATCH, url, data, (result, body, error) -> {
            try {
                listener.onResult(true, body.getJSONObject("result"));
            } catch (Exception e) {
                Logger.error(e);
                Toast.makeText(context, e.getMessage(), Toast.LENGTH_LONG).show();
                listener.onResult(false, new JSONObject());
            }
        });

        r.load(context);
        requestQ.add(r);
    }

    /*
        Cache
     */

    public static void purgeCache(Context context, String zoneId, JSONListener listener) {
        final String url = String.format("%s/zones/%s/purge_cache", API_URL, zoneId);

        try {
            JSONObject data = new JSONObject();
            data.put("purge_everything", true);

            CFRequest r = new CFRequest(context, Request.Method.POST, url, data, (result, body, error) -> {
                try {
                    listener.onResult(true, body);
                } catch (Exception e) {
                    e.printStackTrace();
                    Toast.makeText(context, e.getMessage(), Toast.LENGTH_LONG).show();
                    listener.onResult(false, new JSONObject());
                }
            });

            r.load(context);
            requestQ.add(r);
        } catch (JSONException e) {
            Logger.error(e);
            Toast.makeText(context, e.getMessage(), Toast.LENGTH_LONG).show();
            listener.onResult(false, new JSONObject());
        }
    }

    /*
        Certificates
     */

    public static void getEdgeCertificates(Context context, String zoneId, CertificateListener listener) {
        final String url = String.format("%s/zones/%s/ssl/certificate_packs", API_URL, zoneId);

        CFRequest r = new CFRequest(context, Request.Method.GET, url, null, (result, body, error) -> {
            try {
                if (error != null) {
                    listener.onResult(false, new ArrayList<>());
                } else {
                    ArrayList<Certificate> certificates = Certificate.parse(body.getJSONArray("result"));
                    listener.onResult(true, certificates);
                }
            } catch (Exception e) {
                Logger.error(e);
                Toast.makeText(context, e.getMessage(), Toast.LENGTH_LONG).show();
                listener.onResult(false, new ArrayList<>());
            }
        });

        r.load(context);
        requestQ.add(r);
    }

    public static void getOriginCertificates(Context context, String zoneId, OriginCertificateListener listener) {
        final String url = String.format("%s/certificates?zone_id=%s", API_URL, zoneId);

        CFRequest r = new CFRequest(context, Request.Method.GET, url, null, (result, body, error) -> {
            try {
                ArrayList<OriginCertificate> certificates = OriginCertificate.parse(body.getJSONArray("result"));
                listener.onResult(true, certificates);
            } catch (Exception e) {
                Logger.error(e);
                Toast.makeText(context, e.getMessage(), Toast.LENGTH_LONG).show();
                listener.onResult(false, new ArrayList<>());
            }
        });

        r.load(context);
        requestQ.add(r);
    }

}
