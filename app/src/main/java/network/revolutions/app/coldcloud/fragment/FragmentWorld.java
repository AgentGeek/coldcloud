package network.revolutions.app.coldcloud.fragment;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import com.google.android.material.tabs.TabLayout;

import network.revolutions.app.coldcloud.R;
import network.revolutions.app.coldcloud.module.WorldMap;
import network.revolutions.app.coldcloud.object.CountryStat;

public class FragmentWorld extends FragmentCC {

    private TabLayout tabs;
    private FrameLayout frame;
    private CountryStat stat = null;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        root = (ViewGroup)  inflater.inflate(R.layout.fragment_world, container, false);
        tabs = root.findViewById(R.id.tabs_world);
        frame = root.findViewById(R.id.frame_world);

        tabs.addOnTabSelectedListener(new TabLayout.OnTabSelectedListener() {
            @Override
            public void onTabSelected(TabLayout.Tab tab) {
                if (tab.getPosition() == 0)
                    showTable();
                else if (tab.getPosition() == 1)
                    Toast.makeText(requireContext(), R.string.under_construction, Toast.LENGTH_LONG).show();
                    //showMap();
                else
                    Toast.makeText(getContext(), "No Tab position:"+tab.getPosition(), Toast.LENGTH_LONG).show();
            }

            @Override public void onTabUnselected(TabLayout.Tab tab) {}
            @Override public void onTabReselected(TabLayout.Tab tab) {}
        });

        return root;
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        showTable();
    }

    private void showTable() {
        if (!isVisible()) return;
        if (stat == null) {
            Toast.makeText(requireContext(), R.string.no_data, Toast.LENGTH_SHORT).show();
            return;
        }

        frame.removeAllViews();
        View base = getLayoutInflater().inflate(R.layout.scrollview, frame, false);
        LinearLayout container = base.findViewById(R.id.scrollView_content);

        if (WorldMap.countryList == null) WorldMap.loadCountryList(requireContext());
        WorldMap.drawTable(stat, container, getLayoutInflater(), true);
        frame.addView(base);
    }

    private void showMap() {
        if (!isVisible()) return;
        if (stat == null) {
            Toast.makeText(requireContext(), R.string.no_data, Toast.LENGTH_SHORT).show();
            return;
        }

        frame.removeAllViews();
        View map = getLayoutInflater().inflate(R.layout.map, frame, false);
        frame.addView(map);
    }

    public void setStat(CountryStat stat) {
        this.stat = stat;
    }
}
