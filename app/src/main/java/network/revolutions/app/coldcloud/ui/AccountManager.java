package network.revolutions.app.coldcloud.ui;

import android.content.Context;

import androidx.annotation.Nullable;

import java.util.ArrayList;

import network.revolutions.app.coldcloud.network.CFApi;
import network.revolutions.app.coldcloud.object.CFAccount;
import network.revolutions.app.coldcloud.object.Zone;

public class AccountManager {

    private ArrayList<CFAccount> accounts = new ArrayList<>();
    private int selected = -1;
    private int selectedZone = -1;

    public int getCount() {
        return accounts.size();
    }

    public ArrayList<Zone> getZones() {
        return selected == -1 ? new ArrayList<>() : accounts.get(selected).zones;
    }

    public ArrayList<CFAccount> getAccounts() {
        return accounts;
    }

    public void setSelected(Context context, int position, @Nullable RefreshListener refreshListener) {
        selected = position;
        if (refreshListener == null) return;
        if (!accounts.get(selected).zones.isEmpty()) {
            refreshListener.onRefresh();
        } else {
            accounts.get(selected).refreshZone(context, refreshListener);
        }
    }

    public CFAccount getSelected() {
        return accounts.get(selected);
    }

    public Zone getZone() {
        return getSelected().zones.get(selectedZone);
    }

    public void setSelectedZone(int i) {
        this.selectedZone = i;
    }

    public interface RefreshListener {
        void onRefresh();
        void onError(Exception e);
    }

    public void refresh(Context context, @Nullable RefreshListener listener) {
        CFApi.getAccounts(context, new CFApi.AccountListener() {
            @Override
            public void onResult(ArrayList<CFAccount> accounts) {
                AccountManager.this.accounts = accounts;
                if (!accounts.isEmpty()) {
                    selected = 0;
                    selectedZone = 0;
                    // refresh zone
                    accounts.get(selected).refreshZone(context, listener);
                    return;
                }
                if (listener != null) listener.onRefresh();
            }

            @Override
            public void onError(Exception e) {}
        });

    }

    /*private final static String TAG = "AccountManager";
    private final MainActivity activity;
    public CFAccount selected = null;

    private boolean avatarMale = true;

    public AccountManager(MainActivity activity) {
        this.activity = activity;
        this.avatarMale = User.getAvatar(activity);
        load();
    }

    private void load() {
        if (!AppParameter.getBoolean(activity, AppParameter.REMEMBER_ACCOUNT, false)) return;

        // try load account
        CFAccount last = AppParameter.getLastAccount(activity);
        if (last == null) {
            Logger.info("Enable to load remembered account, load null");
            activity.showAlert(new Alert(Alert.ERROR, R.string.unable_load_last_account));
            return;
        }

        // set zone
        selected = last;
    }

    public void buildHeader(LinearLayout container, LayoutInflater inflater) {
        // load layout and fill it
        View view = inflater.inflate(R.layout.row_account_header, container, false);
        ((TextView) view.findViewById(R.id.account_name)).setText(getName());
        ((TextView) view.findViewById(R.id.account_label)).setText(getLabel());

        // build avatar
        ((ImageView) view.findViewById(R.id.user_avatar)).setImageResource(avatarMale ? R.drawable.ic_avatar : R.drawable.ic_avatar_female);
        view.findViewById(R.id.user_avatar).setOnClickListener(v -> {
            avatarMale = !avatarMale;
            ((ImageView) v).setImageResource(avatarMale ? R.drawable.ic_avatar : R.drawable.ic_avatar_female);
            User.setAvatar(activity, avatarMale);
        });

        // listen swap
        view.findViewById(R.id.select_account).setOnClickListener(view1 -> activity.viewManager.setView(ViewManager.VIEW_ACCOUNT_SELECTOR, null));

        // add view
        container.addView(view);
    }

    private String getName() {
        return selected == null ? activity.getString(R.string.no_account_selected) : selected.name.toLowerCase(Locale.ROOT);
    }

    private String getLabel() {
        return selected == null ? "" : selected.type;
    }

    public void setAccount(CFAccount account) {
        Logger.info(TAG, "Set account: "+account.name);
        selected = account;
        AppParameter.setLastAccount(activity, account);
    }

    public boolean isAccountSelected() {
        return selected != null;
    }*/
}
