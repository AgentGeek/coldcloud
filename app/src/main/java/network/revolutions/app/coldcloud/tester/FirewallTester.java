package network.revolutions.app.coldcloud.tester;

import android.content.Context;

import org.json.JSONException;
import org.json.JSONObject;

import network.revolutions.app.coldcloud.adapter.TokenTestAdapter;
import network.revolutions.app.coldcloud.fragment.FragmentFirewall;
import network.revolutions.app.coldcloud.network.CFApi;
import network.revolutions.app.coldcloud.object.DNSRecord;

public class FirewallTester extends Tester {

    public FirewallTester(Context context) {
        super(context);
        this.name = "Firewall";
        this.permission = "Zone.Zone - Zone.Firewall Services";
    }

    @Override
    public void runTest(int position, TokenTestAdapter adapter, String zone, TestListener listener) {
        super.runTest(position, adapter, zone, listener);
        setLoading(true);

        CFApi.getFirewallRules(context, zone, (success, rules) -> {
            if (!success) {
                this.icon = WARNING;
                this.result = "Can't read firewall rules";
            } else {
                this.icon = SUCCESS;
                this.result = "Can read firewall rules";
            }

            setLoading(false);
            listener.onFinish(zone);
        });
    }

}
