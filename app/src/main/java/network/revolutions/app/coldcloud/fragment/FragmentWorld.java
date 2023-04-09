package network.revolutions.app.coldcloud.fragment;

import android.graphics.Color;
import android.os.Bundle;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.FrameLayout;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.graphics.ColorUtils;
import androidx.fragment.app.FragmentManager;

import com.google.android.gms.maps.GoogleMap;
import com.google.android.gms.maps.OnMapReadyCallback;
import com.google.android.gms.maps.SupportMapFragment;
import com.google.android.gms.maps.model.MapStyleOptions;
import com.google.android.material.tabs.TabLayout;
import com.google.maps.android.data.geojson.GeoJsonFeature;
import com.google.maps.android.data.geojson.GeoJsonLayer;
import com.google.maps.android.data.geojson.GeoJsonPolygonStyle;

import network.revolutions.app.coldcloud.R;
import network.revolutions.app.coldcloud.object.CountryStat;

public class FragmentWorld extends FragmentCC implements OnMapReadyCallback {

    private TabLayout tabs;
    private FrameLayout frame;
    private CountryStat stat = null;
    private SupportMapFragment mapFragment = null;
    private FragmentManager manager = null;
    private WorldTableFragment tableFragment = null;

    static private final int endColor = Color.rgb(255, 0, 0);
    static private final int startColor = Color.rgb(255, 255, 0);

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        root = (ViewGroup)  inflater.inflate(R.layout.fragment_world, container, false);
        tabs = root.findViewById(R.id.tabs_world);
        frame = root.findViewById(R.id.frame_world);
        manager = requireActivity().getSupportFragmentManager();
        tableFragment = new WorldTableFragment();
        mapFragment = SupportMapFragment.newInstance();

        tabs.addOnTabSelectedListener(new TabLayout.OnTabSelectedListener() {
            @Override
            public void onTabSelected(TabLayout.Tab tab) {
                setLoading(true);
                if (tab.getPosition() == 0) showTable();
                else if (tab.getPosition() == 1) showMap();
                else Toast.makeText(getContext(), "No Tab position:"+tab.getPosition(), Toast.LENGTH_LONG).show();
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

        if (!tableFragment.hasStat()) tableFragment.setStat(stat);
        manager.beginTransaction().replace(R.id.frame_world, tableFragment).commit();
        setLoading(false);
    }

    private void showMap() {
        if (!isVisible()) return;
        if (stat == null) {
            Toast.makeText(requireContext(), R.string.no_data, Toast.LENGTH_SHORT).show();
            return;
        }

        manager.beginTransaction().replace(R.id.frame_world, mapFragment).commit();
        mapFragment.getMapAsync(this);
    }

    public void setStat(CountryStat stat) {
        this.stat = stat;
    }

    @Override
    public void onMapReady(@NonNull GoogleMap map) {
        try {
            map.setMapStyle(MapStyleOptions.loadRawResourceStyle(requireContext(), R.raw.map_style));
            GeoJsonLayer layer = new GeoJsonLayer(map, R.raw.countries, requireContext());
            for (GeoJsonFeature feature : layer.getFeatures()) {
                // get country
                String iso = feature.getProperty("iso");
                String type = feature.getGeometry().getGeometryType();
                CountryStat.Country country = stat.getByISO(iso);
                // style feature
                styleFeature(feature, country, type);
            }

            layer.addLayerToMap();
            setLoading(false);
        } catch (Exception e) {
            setLoading(false);
            e.printStackTrace();
            //Sentry.captureException(e);
            Toast.makeText(requireContext(), "Error loading GeoJSON", Toast.LENGTH_SHORT).show();
        }
    }

    private void styleFeature(GeoJsonFeature feature, CountryStat.Country country, String type) {
        // create style
        GeoJsonPolygonStyle style = new GeoJsonPolygonStyle();
        style.setStrokeWidth(0);

        // if country null continue
        if (country == null) {
            feature.setPolygonStyle(style);
            return;
        }

        // color country
        style.setPolygonFillColor(getColor(country.requests));
        feature.setPolygonStyle(style);
    }

    private int getColor(int requests) {
        float percentage = Math.round( (requests / stat.total) * 100);
        int p = Math.round( ((100-percentage) / 100) * 200);
        return Color.rgb(255, p, 0);
    }

}