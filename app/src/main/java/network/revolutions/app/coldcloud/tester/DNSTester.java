package network.revolutions.app.coldcloud.tester;

import android.content.Context;
import android.util.Log;

import org.json.JSONException;
import org.json.JSONObject;

import network.revolutions.app.coldcloud.adapter.TokenTestAdapter;
import network.revolutions.app.coldcloud.network.CFApi;
import network.revolutions.app.coldcloud.object.DNSRecord;

public class DNSTester extends Tester {

    public DNSTester(Context context) {
        super(context);
        this.name = "DNS";
        this.permission = "Zone.DNS";
    }

    @Override
    public void runTest(int position, TokenTestAdapter adapter, String zone, TestListener listener) {
        super.runTest(position, adapter, zone, listener);
        setLoading(true);

        CFApi.getDNSRecords(context, zone, (success, records) -> {
            if (!success) {
                this.icon = ERROR;
                this.result = "Error reading dns records";
                setLoading(false);
                listener.onFinish(zone);
                return;
            } else if (records.size() <= 0) {
                this.icon = WARNING;
                this.result = "Can read dns records";
                setLoading(false);
                listener.onFinish(zone);
                return;
            }

            tryEdit(zone, listener);
        });
    }

    private void tryEdit(String zone, TestListener listener) {
        try {
            CFApi.addDNSRecords(context, zone, getData(), (success, body) -> {
                if (!success) {
                    this.icon = WARNING;
                    this.result = "Can read dns records, no edit permission";
                    setLoading(false);
                    listener.onFinish(zone);
                    return;
                }

                try {
                    removeRecord(zone, listener, body.getJSONObject("result").getString("id"));
                } catch (JSONException e) {
                    e.printStackTrace();
                    this.icon = ERROR;
                    this.result = "Can read dns records, error removing test cname";
                    setLoading(false);
                    listener.onFinish(zone);
                }
            });
        } catch (JSONException e) {
            e.printStackTrace();
            this.icon = WARNING;
            this.result = "Can read dns records";
            setLoading(false);
            listener.onFinish(zone);
        }

    }

    private void removeRecord(String zone, TestListener listener, String recordId) {
        DNSRecord record = new DNSRecord();
        record.recordId = recordId;

        CFApi.deleteDNSRecord(context, zone, record, (success, body) -> {
            setLoading(false);
            if (!success) {
                this.icon = ERROR;
                this.result = "Can read dns records, error removing test cname";
            } else {
                this.icon = SUCCESS;
                this.result = "Can read and edit dns records";
            }

            setLoading(false);
            listener.onFinish(zone);
        });
    }

    private JSONObject getData() throws JSONException {
        JSONObject record = new JSONObject();
        record.put("type", "cname");
        record.put("content", "@");
        record.put("name", "__coldcloud__");
        record.put("ttl", 1800);
        record.put("proxied", true);
        return record;
    }

}
