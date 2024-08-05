package network.revolutions.app.coldcloud.fragment;

import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.fragment.app.Fragment;

import network.revolutions.app.coldcloud.MainActivity;
import network.revolutions.app.coldcloud.R;
import network.revolutions.app.coldcloud.object.CFAccount;
import network.revolutions.app.coldcloud.object.Zone;
import network.revolutions.app.coldcloud.ui.AccountManager;
import network.revolutions.app.coldcloud.ui.Alert;
import network.revolutions.app.coldcloud.ui.ViewManager;
import network.revolutions.app.coldcloud.ui.ZoneManager;

public class FragmentCC extends Fragment {

    public ViewGroup root = null;
    public Zone zone = null;
    public CFAccount account = null;

    public boolean enableBackView = false;
    public String lastView = "";

    public void setLoading(boolean loading) {
        if (!isVisible()) return;
        ((MainActivity) requireActivity()).setLoading(loading);
    }

    public Zone getZone() { return ((MainActivity) requireActivity()).getZone(); }
    public String getZoneId() { return getZone().zoneId; }

    /*public void setZone(Zone zone) {
        this.zone = zone;
    }*/

    /* View Related */
    public void setView(String view) { ((MainActivity) requireActivity()).viewManager.setView(view); }
    public void setView(String view, ViewManager.FragmentSwapListener listener) { ((MainActivity) requireActivity()).viewManager.setView(view, listener); }

    public void setTitle(String title) { ((MainActivity) requireActivity()).setTitle(title); }

    public void setTitle(int title) { ((MainActivity) requireActivity()).setTitle(title); }

    public void changeZone(Zone zone) {
        getZoneManager().setZone(zone);
        this.zone = zone;
    }

    public void changeAccount(CFAccount account) {
        //getAccountManager().setAccount(account);
        this.account = account;
    }

    public void drawError(int img, int str) {
        drawError(img, getString(str));
    }

    public void drawError(int img, String str) {
        if (root == null) return;

        View error = getLayoutInflater().inflate(R.layout.fragment_error, root, false);

        ((ImageView) error.findViewById(R.id.error_img)).setImageResource(img);
        ((TextView) error.findViewById(R.id.error_text)).setText(str);

        root.removeAllViews();
        root.addView(error);
        setLoading(false);
    }

    public MainActivity getMain() {
        return ((MainActivity) requireActivity());
    }

    public AccountManager getAccountManager() { return ((MainActivity) requireActivity()).accountManager; }

    public String getAccountId() {
        return "";
        //return getAccountManager().selected == null ? "" : getAccountManager().selected.id;
    }

    public ZoneManager getZoneManager() { return ((MainActivity) requireActivity()).zoneManager; }

    public void alert(Alert alert) {
        getMain().showAlert(alert);
    }
}
