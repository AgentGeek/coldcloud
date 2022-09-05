package network.revolutions.app.coldcloud.fragment;


import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;


import java.util.ArrayList;
import java.util.Locale;

import network.revolutions.app.coldcloud.MainActivity;
import network.revolutions.app.coldcloud.R;
import network.revolutions.app.coldcloud.activity.LoginActivity;
import network.revolutions.app.coldcloud.network.CFApi;
import network.revolutions.app.coldcloud.object.User;
import network.revolutions.app.coldcloud.object.Param;
import network.revolutions.app.coldcloud.object.Parameter;
import network.revolutions.app.coldcloud.ui.ViewManager;

public class FragmentSettings extends FragmentCC  {

    public static final int VIEW_MENU = 0;
    public static final int VIEW_CATEGORY = 1;

    private LinearLayout container;
    public int actualView = VIEW_MENU;
    private int actualCategory = -1;
    private ArrayList<Integer> categories;
    private boolean avatarMale = true;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View root = inflater.inflate(R.layout.fragment_settings, container, false);
        this.container = root.findViewById(R.id.settings_container);
        this.avatarMale = User.getAvatar(requireActivity());

        categories = Parameter.getCategories();
        buildView();

        return root;
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        setLoading(false);
        buildMenu();
    }

    private void buildView() {
        if (actualView == VIEW_MENU) buildMenu();
        else if (actualView == VIEW_CATEGORY) buildCategory();
    }

    private void buildMenu() {
        // redraw zone icon
        ((MainActivity) requireActivity()).zoneManager.updateLabel();

        container.removeAllViews();
        buildHeader();
        for (int cat : categories) {
            View view = getLayoutInflater().inflate(R.layout.row_setting_category, container, false);
            ((TextView) view.findViewById(R.id.category_name)).setText(Parameter.getName(cat));
            ((ImageView) view.findViewById(R.id.category_icon)).setImageResource(Parameter.getIcon(cat));

            view.setOnClickListener(v -> {
                if (cat == Parameter.NOTIFICATIONS) {
                    setView(ViewManager.VIEW_NOTIFICATION, null);
                    return;
                }

                actualCategory = cat;
                actualView = VIEW_CATEGORY;
                buildView();
            });

            container.addView(view);
        }
        buildTokenRefresh();
        buildSwapZone();
    }

    private void buildHeader() {
        View view = getLayoutInflater().inflate(R.layout.row_user, container, false);

        ((TextView) view.findViewById(R.id.user_email)).setText(User.getEmail(getContext()).toLowerCase(Locale.ROOT));
        ((TextView) view.findViewById(R.id.user_plan)).setText(zone.plan);
        ((ImageView) view.findViewById(R.id.user_avatar)).setImageResource(avatarMale ? R.drawable.ic_avatar : R.drawable.ic_avatar_female);
        view.findViewById(R.id.user_avatar).setOnClickListener(v -> {
            avatarMale = !avatarMale;
            ((ImageView) v).setImageResource(avatarMale ? R.drawable.ic_avatar : R.drawable.ic_avatar_female);
            User.setAvatar(requireActivity(), avatarMale);
        });


        container.addView(view);
    }

    private void buildSwapZone() {
        View view = getLayoutInflater().inflate(R.layout.row_setting_category, container, false);
        ((TextView) view.findViewById(R.id.category_name)).setText(getString(R.string.swap_zone));
        ((ImageView) view.findViewById(R.id.category_icon)).setImageResource(R.drawable.ic_swap);

        view.setOnClickListener(v ->  ((MainActivity) requireActivity()).viewManager.setView(ViewManager.VIEW_ZONE_SELECTOR, null));

        container.addView(view);
    }

    private void buildTokenRefresh() {
        if (User.getMode(requireContext()) != CFApi.TYPE_TOKEN) return;
        View view = getLayoutInflater().inflate(R.layout.row_setting_category, container, false);
        ((TextView) view.findViewById(R.id.category_name)).setText(getString(R.string.refresh_token));
        ((ImageView) view.findViewById(R.id.category_icon)).setImageResource(R.drawable.ic_key);

        view.setOnClickListener(v ->  {
            Intent intent = new Intent(requireContext(), LoginActivity.class);
            intent.putExtra("ACTION", "REFRESH_TOKEN");
            intent.putExtra("TOKEN", User.getKey(requireContext()));
            requireActivity().startActivity(intent);
        });

        container.addView(view);
    }

    private void buildCategory() {
        // set back icon
        ((MainActivity) requireActivity()).setToolbarIcon(R.drawable.ic_arrow_left, v -> {
            actualView = VIEW_MENU;
            buildView();
        });

        container.removeAllViews();
        ArrayList<Param> params = Parameter.getParams(actualCategory, getMain());

        for (Param p : params) {
            p.onDraw(getLayoutInflater(), container, zone);
            p.refresh();
        }
    }
}
