package network.revolutions.app.coldcloud.module;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.CompoundButton;
import android.widget.ImageView;
import android.widget.ProgressBar;

import com.google.android.material.switchmaterial.SwitchMaterial;

import org.json.JSONException;

import network.revolutions.app.coldcloud.R;
import network.revolutions.app.coldcloud.fragment.FragmentDashboard;
import network.revolutions.app.coldcloud.network.CFApi;
import network.revolutions.app.coldcloud.object.AppParameter;
import network.revolutions.app.coldcloud.object.Zone;
import network.revolutions.app.coldcloud.ui.Alert;
import network.revolutions.app.coldcloud.ui.LayoutManager;

public class AttackMode extends Module implements CompoundButton.OnCheckedChangeListener {

    private static final String KEY = "security_level";

    private String actualStatus = "medium";
    private ProgressBar progress;
    private ImageView errorImage;
    private SwitchMaterial attackMode;

    public AttackMode(FragmentDashboard parent) {
        super(parent);
    }

    @Override
    public void onDraw(LayoutInflater inflater, ViewGroup container) {
        if (!verifyLayout(false)) return;
        View view = inflater.inflate(R.layout.module_attack_mode, container, false);

        this.progress = view.findViewById(R.id.attack_mode_loading);
        this.attackMode = view.findViewById(R.id.attack_mode_switch);
        this.errorImage = view.findViewById(R.id.attack_mode_error);

        container.addView(view);
    }

    public boolean verifyLayout(boolean edit) {
        return LayoutManager.get(edit ? LayoutManager.ZONE_CONFIG_EDIT : LayoutManager.ZONE_CONFIG);
    }

    public void refresh(FragmentDashboard parent) {
        if (!verifyLayout(false)) return;
        this.parent = parent;
        this.refresh();
    }

    @Override
    public void refresh() {
        final Context context = parent.getContext();
        progress.setVisibility(View.VISIBLE);

        CFApi.getSetting(parent.getMain(), parent.zone.zoneId, KEY, (success, body) -> {
            progress.setVisibility(View.INVISIBLE);
            if (!success) {
                //Toast.makeText(context, "Error getting attack mode", Toast.LENGTH_SHORT).show();
                attackMode.setEnabled(false);
                errorImage.setVisibility(View.VISIBLE);
                return;
            }

            try {
                attackMode.setEnabled(verifyLayout(true));
                attackMode.setOnCheckedChangeListener(null);

                actualStatus = body.getString("value");
                // save last security status
                if (!actualStatus.equals("under_attack")) AppParameter.saveLastZoneSecurity(context, parent.zone, actualStatus);

                boolean enable = body.getString("value").equals("under_attack");
                attackMode.setChecked(enable);
                attackMode.setOnCheckedChangeListener(this);
                errorImage.setVisibility(View.INVISIBLE);
            } catch (JSONException e) {
                e.printStackTrace();
                parent.alert(new Alert(Alert.ERROR, e.getMessage()));
                errorImage.setVisibility(View.VISIBLE);
            }
        });
    }

    @Override
    public void onCheckedChanged(CompoundButton compoundButton, boolean isChecked) {
        // avoid user being able to spam it
        attackMode.setOnCheckedChangeListener(null);
        progress.setVisibility(View.VISIBLE);

        String savedStatus = AppParameter.getLastZoneSecurity(parent.getContext(), parent.zone);
        if (savedStatus.equals("null")) savedStatus = "medium";
        String newStatus = actualStatus.equals("under_attack") ? savedStatus : "under_attack";


        CFApi.setSetting(parent.getMain(), parent.zone, KEY, newStatus, (success, body) -> {
            progress.setVisibility(View.INVISIBLE);
            if (!success) {
                parent.alert(new Alert(Alert.ERROR, "Error change under attack mode"));
                return;
            }

            // save new status
            if (!newStatus.equals("under_attack")) AppParameter.saveLastZoneSecurity(parent.getContext(), parent.zone, newStatus);
            actualStatus = newStatus;

            attackMode.setChecked(isChecked);
            attackMode.setOnCheckedChangeListener(this);
        }, "value", Zone.PLAN_FREE);
    }
}
