package network.revolutions.app.coldcloud.ui;

import android.view.Menu;
import android.view.MenuInflater;
import android.view.MenuItem;
import android.view.View;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.FragmentManager;

import com.google.android.material.navigation.NavigationBarView;

import network.revolutions.app.coldcloud.MainActivity;
import network.revolutions.app.coldcloud.R;
import network.revolutions.app.coldcloud.fragment.FragmentAddDNS;
import network.revolutions.app.coldcloud.fragment.FragmentCC;
import network.revolutions.app.coldcloud.fragment.FragmentCloudflareBlog;
import network.revolutions.app.coldcloud.fragment.FragmentCloudflarePost;
import network.revolutions.app.coldcloud.fragment.FragmentCloudflareStatus;
import network.revolutions.app.coldcloud.fragment.FragmentDNS;
import network.revolutions.app.coldcloud.fragment.FragmentDashboard;
import network.revolutions.app.coldcloud.fragment.FragmentFirewall;
import network.revolutions.app.coldcloud.fragment.FragmentNotifications;
import network.revolutions.app.coldcloud.fragment.FragmentSettings;
import network.revolutions.app.coldcloud.fragment.FragmentZoneSelector;
import network.revolutions.app.coldcloud.object.CFPost;

public class ViewManager implements NavigationBarView.OnItemSelectedListener {

    public static final String VIEW_DASHBOARD = "dashboard";
    public static final String VIEW_SETTINGS = "settings";
    public static final String VIEW_DNS = "dns";
    public static final String VIEW_ADD_DNS_RECORD = "add-dns-record";
    public static final String VIEW_FIREWALL = "firewall";
    public static final String VIEW_ZONE_SELECTOR = "zone-selector";
    public static final String VIEW_CLOUDFLARE_STATUS = "cloudflare-status";
    public static final String VIEW_CLOUDFLARE_BLOG = "cloudflare-blog";
    public static final String VIEW_CLOUDFLARE_POST = "cloudflare-post";
    public static final String VIEW_NOTIFICATION = "notifications";

    private final MainActivity activity;
    private final ZoneManager zoneManager;
    public String actualView = "";
    public FragmentCC actualFragment = null;

    private FragmentDNS fragmentDNS = new FragmentDNS();
    private FragmentAddDNS fragmentAddDNS = new FragmentAddDNS();
    private FragmentFirewall fragmentFirewall = new FragmentFirewall();
    private FragmentSettings fragmentSettings = new FragmentSettings();
    private FragmentDashboard fragmentDashboard = new FragmentDashboard();
    private FragmentZoneSelector zoneSelector = new FragmentZoneSelector();
    private FragmentCloudflareStatus cloudflareStatus = new FragmentCloudflareStatus();
    private FragmentCloudflareBlog cloudflareBlog = new FragmentCloudflareBlog();
    private FragmentCloudflarePost cloudflarePost = new FragmentCloudflarePost();
    private FragmentNotifications fragmentNotifications = new FragmentNotifications();

    public ViewManager(MainActivity activity, ZoneManager zoneManager) {
        this.activity = activity;
        this.activity.bottomNav.setOnItemSelectedListener(this);
        this.activity.bottomNav.setOnItemReselectedListener(this::onNavigationItemSelected);
        this.zoneManager = zoneManager;
    }

    public void setView(String view, @Nullable Object data) {
        zoneManager.updateLabel();
        FragmentManager fragmentManager = activity.getSupportFragmentManager();

        FragmentCC fragment = getFragment(view, data);

        fragmentManager.beginTransaction()
                .replace(R.id.main_frame, fragment, view)
                .commit();

        this.actualView = view;
        this.actualFragment = fragment;
        activity.invalidateOptionsMenu();
    }

    private FragmentCC getFragment(String view, @Nullable Object data) {
        activity.bottomNav.setVisibility(View.VISIBLE);

        switch (view) {

            case VIEW_DASHBOARD:
                fragmentDashboard.setZone(zoneManager.selected);
                return fragmentDashboard;

            case VIEW_DNS:
                fragmentDNS.setZone(zoneManager.selected);
                return fragmentDNS;

            case VIEW_ADD_DNS_RECORD:
                fragmentAddDNS.setZone(zoneManager.selected);
                activity.setToolbarIcon(R.drawable.ic_arrow_left, null);
                return fragmentAddDNS;

            case VIEW_FIREWALL:
                fragmentFirewall.setZone(zoneManager.selected);
                return fragmentFirewall;

            case VIEW_SETTINGS:
                fragmentSettings.setZone(zoneManager.selected);
                fragmentSettings.actualView = FragmentSettings.VIEW_MENU;
                return fragmentSettings;

            case VIEW_NOTIFICATION:
                //fragmentNotifications.setZone(zoneManager.selected);
                return fragmentNotifications;

            case VIEW_ZONE_SELECTOR:
                activity.bottomNav.setVisibility(View.GONE);
                activity.setToolbarIcon(-1, null);
                activity.setTitle(R.string.select_zone);
                return zoneSelector;

            case VIEW_CLOUDFLARE_STATUS:
                activity.bottomNav.setVisibility(View.GONE);
                activity.setToolbarIcon(R.drawable.ic_arrow_left, null);
                activity.setTitle(R.string.cloudflare_status);
                cloudflareStatus.lastView = actualView;
                return cloudflareStatus;

            case VIEW_CLOUDFLARE_BLOG:
                activity.bottomNav.setVisibility(View.GONE);
                activity.setToolbarIcon(R.drawable.ic_arrow_left, null);
                activity.setTitle(R.string.cloudflare_blog);
                if (!actualView.equals(VIEW_CLOUDFLARE_POST)) cloudflareBlog.lastView = actualView;
                return cloudflareBlog;

            case VIEW_CLOUDFLARE_POST:
                activity.bottomNav.setVisibility(View.GONE);
                activity.setToolbarIcon(R.drawable.ic_arrow_left, null);
                cloudflarePost.lastView = actualView;
                if (data instanceof CFPost) {
                    cloudflarePost.setPost((CFPost) data);
                } else if (data instanceof String) {
                    cloudflarePost.setPost(null);
                    cloudflarePost.setPostToLoad((String) data);
                }
                return  cloudflarePost;

            default:
                return new FragmentCC();
        }
    }

    @Override
    public boolean onNavigationItemSelected(@NonNull MenuItem item) {
        if (zoneManager.selected == null) {
            Toast.makeText(activity, R.string.select_zone_first, Toast.LENGTH_SHORT).show();
            return false;
        } else if (item.getItemId() == R.id.nav_dashboard) {
            setView(VIEW_DASHBOARD, null);
            return true;
        } else if (item.getItemId() == R.id.nav_dns) {
            setView(VIEW_DNS, null);
            return true;
        } else if (item.getItemId() == R.id.nav_notifications) {
            setView(VIEW_NOTIFICATION, null);
            return true;
        } else if (item.getItemId() == R.id.nav_firewall) {
            setView(VIEW_FIREWALL, null);
            return true;
        } else if (item.getItemId() == R.id.nav_settings) {
            setView(VIEW_SETTINGS, null);
            return true;
        }
        return false;
    }

    public boolean onCreateOptionsMenu(Menu menu) {
        MenuInflater inflater = activity.getMenuInflater();

        switch (actualView) {
            case VIEW_DASHBOARD:
                inflater.inflate(R.menu.dashboard, menu);
                return true;
            case VIEW_ZONE_SELECTOR:
            case VIEW_SETTINGS:
                inflater.inflate(R.menu.settings, menu);
                return true;
            case VIEW_DNS:
                inflater.inflate(R.menu.dns, menu);
                return true;
            case VIEW_CLOUDFLARE_STATUS:
                inflater.inflate(R.menu.cf_status, menu);
                return true;
            case VIEW_CLOUDFLARE_POST:
                inflater.inflate(R.menu.cf_post, menu);
                return true;
            case VIEW_CLOUDFLARE_BLOG:
                return false;
            default:
                inflater.inflate(R.menu.swap_zone, menu);
                return true;
        }
    }

    public void resetAllView() {
        fragmentDNS = new FragmentDNS();
        fragmentAddDNS = new FragmentAddDNS();
        fragmentFirewall = new FragmentFirewall();
        fragmentSettings = new FragmentSettings();
        fragmentDashboard = new FragmentDashboard();
        cloudflareBlog = new FragmentCloudflareBlog();
        cloudflarePost = new FragmentCloudflarePost();
        zoneSelector = new FragmentZoneSelector();
        cloudflareStatus = new FragmentCloudflareStatus();
        fragmentNotifications = new FragmentNotifications();
    }
}
