package network.revolutions.app.coldcloud.module;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.CompoundButton;
import android.widget.ImageView;
import android.widget.ProgressBar;
import android.widget.Toast;

import com.google.android.material.switchmaterial.SwitchMaterial;

import org.json.JSONException;

import network.revolutions.app.coldcloud.R;
import network.revolutions.app.coldcloud.fragment.FragmentDashboard;
import network.revolutions.app.coldcloud.network.CFApi;
import network.revolutions.app.coldcloud.object.Parser;
import network.revolutions.app.coldcloud.object.Zone;
import network.revolutions.app.coldcloud.ui.Alert;
import network.revolutions.app.coldcloud.ui.LayoutManager;

public class DevMode extends Module implements CompoundButton.OnCheckedChangeListener {

    public static final String KEY = "development_mode";

    private ProgressBar progress;
    private ImageView errorImage;
    private SwitchMaterial devMode;

    public DevMode(FragmentDashboard parent) {
        super(parent);
    }

    @Override
    public void onDraw(LayoutInflater inflater, ViewGroup container) {
        if (!verifyLayout(false)) return;
        View view = inflater.inflate(R.layout.module_dev_mode, container, false);

        this.progress = view.findViewById(R.id.dev_mode_loading);
        this.devMode = view.findViewById(R.id.dev_mode_switch);
        this.errorImage = view.findViewById(R.id.dev_mode_error);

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
        progress.setVisibility(View.VISIBLE);

        CFApi.getSetting(parent.getMain(), parent.zone.zoneId, KEY, (success, body) -> {
            progress.setVisibility(View.INVISIBLE);
            if (!success) {
                //setError(true);
                devMode.setEnabled(false);
                errorImage.setVisibility(View.VISIBLE);
                return;
            }

            try {
                devMode.setEnabled(verifyLayout(true));

                devMode.setOnCheckedChangeListener(null);
                boolean enable = Parser.parseBoolean(body.getString("value"));
                devMode.setChecked(enable);
                devMode.setOnCheckedChangeListener(this);
                errorImage.setVisibility(View.INVISIBLE);
            } catch (JSONException e) {
                e.printStackTrace();
                Toast.makeText(parent.getContext(), e.getMessage(), Toast.LENGTH_SHORT).show();
                errorImage.setVisibility(View.INVISIBLE);
            }
        });
    }

    @Override
    public void onCheckedChanged(CompoundButton buttonView, boolean isChecked) {
        // avoid user being able to spam it
        devMode.setOnCheckedChangeListener(null);
        progress.setVisibility(View.VISIBLE);

        CFApi.setSetting(parent.getMain(), parent.zone, KEY, Parser.convertBoolean(isChecked), (success, body) -> {
            progress.setVisibility(View.INVISIBLE);
            if (!success) {
                //setError(true);
                parent.alert(new Alert(Alert.ERROR, "Error change dev mode"));
                return;
            }

            devMode.setChecked(isChecked);
            devMode.setOnCheckedChangeListener(DevMode.this);
        }, "value", Zone.PLAN_FREE);
    }
}
