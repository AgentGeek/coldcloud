package network.revolutions.app.coldcloud.tester;

import android.content.Context;

import network.revolutions.app.coldcloud.adapter.TokenTestAdapter;
import network.revolutions.app.coldcloud.network.CFApi;
import network.revolutions.app.coldcloud.ui.LayoutManager;

public class NotificationTester extends Tester {

    private static final String key = LayoutManager.NOTIFICATIONS;

    public NotificationTester(Context context) {
        super(context);
        this.name = "Notifications";
        this.permission = "";
    }

    @Override
    public void runTest(int position, TokenTestAdapter adapter, String zone, TestListener listener) {
        super.runTest(position, adapter, zone, listener);

        this.icon = WARNING;
        this.result = "Notifications not available with token";
        setLayout(key, false);
        setLoading(false);
        listener.onFinish(zone);


        /*String accountId = User.getAccountId(context);
        if (accountId.isEmpty()) {
            CFApi.getAccountId(context, (success, result) -> {
                if (!success) {
                    this.icon = WARNING;
                    this.result = "Can't read account id";
                    setLoading(false);
                    listener.onFinish(zone);
                    return;
                }

                getNotifications(zone, listener);
            });
            return;
        }

        getNotifications(zone, listener);*/
    }

    private void getNotifications(String zone, TestListener listener) {
        CFApi.getNotifications(context, (success, notifications) -> {
            if (!success) {
                this.icon = WARNING;
                this.result = "Can't read notifications";
            } else {
                this.icon = SUCCESS;
                this.result = "Can read notifications";
            }

            setLoading(false);
            listener.onFinish(zone);
        });
    }
}
