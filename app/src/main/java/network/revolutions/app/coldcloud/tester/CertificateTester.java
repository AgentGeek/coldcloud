package network.revolutions.app.coldcloud.tester;

import android.content.Context;

import network.revolutions.app.coldcloud.adapter.TokenTestAdapter;
import network.revolutions.app.coldcloud.network.CFApi;

public class CertificateTester extends Tester {

    public CertificateTester(Context context) {
        super(context);
        this.name = "Certificates";
        this.permission = "Zone.SSL and Certificates";
    }

    @Override
    public void runTest(int position, TokenTestAdapter adapter, String zone, TestListener listener) {
        super.runTest(position, adapter, zone, listener);
        setLoading(true);

        CFApi.getEdgeCertificates(context, zone, (success, certificates) -> {
            setLoading(false);
            if (!success) {
                this.icon = WARNING;
                this.result = "Can't read certificates";
            } else {
                this.icon = SUCCESS;
                this.result = "Can read certificates";
            }

            setLoading(false);
            listener.onFinish(zone);
        });
    }
}
