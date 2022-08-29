package network.revolutions.app.coldcloud.tester;

import android.content.Context;

import network.revolutions.app.coldcloud.adapter.TokenTestAdapter;
import network.revolutions.app.coldcloud.network.CFApi;

public class ZoneTester extends Tester {

    public ZoneTester(Context context) {
        super(context);
        this.name = "Zone";
        this.permission = "";
    }

    @Override
    public void runTest(int position, TokenTestAdapter adapter, String zone, TestListener listener) {
        super.runTest(position, adapter, zone, listener);
        setLoading(true);

        CFApi.getZones(context, (success, zones) -> {
            String zoneId = "";
            if (!success || zones.size() <= 0) {
                this.icon = ERROR;
                this.result = "Error loading your zone";
            } else {
                this.icon = SUCCESS;
                this.result = "At least one zone was seen";
                zoneId = zones.get(0).zoneId;
            }

            setLoading(false);
            listener.onFinish(zoneId);
        });
    }
}
