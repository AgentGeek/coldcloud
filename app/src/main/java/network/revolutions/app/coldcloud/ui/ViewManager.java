package network.revolutions.app.coldcloud.ui;

import android.content.Context;
import android.view.Menu;
import android.view.MenuInflater;
import android.view.MenuItem;
import android.view.View;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentManager;

import com.google.android.material.chip.Chip;
import com.google.android.material.navigation.NavigationBarView;

import network.revolutions.app.coldcloud.MainActivity;
import network.revolutions.app.coldcloud.R;
import network.revolutions.app.coldcloud.fragment.FragmentAccountSelector;
import network.revolutions.app.coldcloud.fragment.FragmentAddDNS;
import network.revolutions.app.coldcloud.fragment.FragmentApps;
import network.revolutions.app.coldcloud.fragment.FragmentCC;
import network.revolutions.app.coldcloud.fragment.FragmentCloudflareBlog;
import network.revolutions.app.coldcloud.fragment.FragmentCloudflarePost;
import network.revolutions.app.coldcloud.fragment.FragmentCloudflareStatus;
import network.revolutions.app.coldcloud.fragment.FragmentCommunity;
import network.revolutions.app.coldcloud.fragment.FragmentDNS;
import network.revolutions.app.coldcloud.fragment.FragmentDashboard;
import network.revolutions.app.coldcloud.fragment.FragmentFirewall;
import network.revolutions.app.coldcloud.fragment.FragmentHistory;
import network.revolutions.app.coldcloud.fragment.FragmentIPS;
import network.revolutions.app.coldcloud.fragment.FragmentIntelligence;
import network.revolutions.app.coldcloud.fragment.FragmentLock;
import network.revolutions.app.coldcloud.fragment.FragmentNotifications;
import network.revolutions.app.coldcloud.fragment.FragmentPanic;
import network.revolutions.app.coldcloud.fragment.FragmentSettings;
import network.revolutions.app.coldcloud.fragment.FragmentTopic;
import network.revolutions.app.coldcloud.fragment.FragmentWhois;
import network.revolutions.app.coldcloud.fragment.FragmentWorld;
import network.revolutions.app.coldcloud.fragment.FragmentZoneSelector;
import network.revolutions.app.coldcloud.object.CFPost;
import network.revolutions.app.coldcloud.object.CountryStat;
import network.revolutions.app.coldcloud.object.DNSRecord;
import network.revolutions.app.coldcloud.object.Logger;
import network.revolutions.app.coldcloud.object.Topic;

public class ViewManager implements NavigationBarView.OnItemSelectedListener {

    /*
        View TAG
     */

    private static final String TAG = "ViewManager";
    public static final String VIEW_LOCK = "lock";
    public static final String VIEW_DASHBOARD = "dashboard";
    public static final String VIEW_SETTINGS = "settings";
    public static final String VIEW_APPS = "apps";
    public static final String VIEW_WHOIS = "whois";
    public static final String VIEW_HISTORY = "history";
    public static final String VIEW_IPS = "ips";
    public static final String VIEW_INTELLIGENCE = "intelligence";
    public static final String VIEW_DNS = "dns";
    public static final String VIEW_ADD_DNS_RECORD = "add-dns-record";
    public static final String VIEW_FIREWALL = "firewall";
    public static final String VIEW_COMMUNITY = "community";
    public static final String VIEW_COMMUNITY_TOPIC = "community-topic";
    public static final String VIEW_ZONE_SELECTOR = "zone-selector";
    public static final String VIEW_ACCOUNT_SELECTOR = "account-selector";
    public static final String VIEW_CLOUDFLARE_STATUS = "cloudflare-status";
    public static final String VIEW_CLOUDFLARE_BLOG = "cloudflare-blog";
    public static final String VIEW_CLOUDFLARE_POST = "cloudflare-post";
    public static final String VIEW_NOTIFICATION = "notifications";
    public static final String VIEW_WORLD = "world";
    public static final String VIEW_PANIC = "panic";

    /*
        Fragment List
     */

    private final FragmentLock fragmentLock = new FragmentLock();
    private final FragmentApps fragmentApps = new FragmentApps();
    private final FragmentWhois fragmentWhois = new FragmentWhois();
    private final FragmentHistory fragmentHistory = new FragmentHistory();
    private final FragmentIPS fragmentIPS = new FragmentIPS();
    private final FragmentIntelligence fragmentIntel = new FragmentIntelligence();
    private FragmentDNS fragmentDNS = new FragmentDNS();
    private FragmentAddDNS fragmentAddDNS = new FragmentAddDNS();
    private FragmentWorld fragmentWorld = new FragmentWorld();
    private FragmentFirewall fragmentFirewall = new FragmentFirewall();
    private FragmentCommunity fragmentCommunity = new FragmentCommunity();
    private FragmentTopic fragmentTopic = new FragmentTopic();
    private FragmentSettings fragmentSettings = new FragmentSettings();
    private FragmentDashboard fragmentDashboard = new FragmentDashboard();
    private FragmentZoneSelector zoneSelector = new FragmentZoneSelector();
    private final FragmentAccountSelector accountSelector = new FragmentAccountSelector();
    private FragmentCloudflareStatus cloudflareStatus = new FragmentCloudflareStatus();
    private FragmentCloudflareBlog cloudflareBlog = new FragmentCloudflareBlog();
    private FragmentCloudflarePost cloudflarePost = new FragmentCloudflarePost();
    private FragmentNotifications fragmentNotifications = new FragmentNotifications();

    /*
        Local Variables
     */

    private final HistoryManager historyManager;
    public String actualView = "";
    private final Object actualData = null;
    public FragmentCC actualFragment = null;
    // New
    private final MainActivity activity;


    public interface FragmentSwapListener {
        void preFragmentChange(FragmentCC fragment);
    }

    public ViewManager(MainActivity activity) {
        this.activity = activity;
        //this.activity.bottomNav.setOnItemSelectedListener(this);
        //this.activity.bottomNav.setOnItemReselectedListener(this::onNavigationItemSelected);
        //this.chipBeta = activity.findViewById(R.id.toolbar_chip_beta);
        //this.zoneManager = zoneManager;
        this.historyManager = new HistoryManager(this);
    }

    public void setView(String view) {
        setView(view, true, null);
    }

    public void setView(String view, boolean addToHistory) {
        setView(view, addToHistory, null);
    }

    public void setView(String view, @Nullable FragmentSwapListener listener) {
        setView(view, true, listener);
    }

    public void setView(String view, boolean addToHistory, @Nullable FragmentSwapListener listener) {
        Logger.info(TAG, "Change view: "+view);
        //zoneManager.updateLabel();

        FragmentCC fragment = getFragment(view);
        if (listener != null) listener.preFragmentChange(fragment);

        activity.getSupportFragmentManager().beginTransaction()
                .replace(R.id.main_frame, fragment, view)
                .addToBackStack(view)
                .commit();

        if (!actualView.isEmpty() && addToHistory) historyManager.push(new HistoryManager.History(actualView, actualData));

        this.actualView = view;
        this.actualFragment = fragment;
    }

    private FragmentCC getFragment(String view) {
        switch (view) {

            case VIEW_LOCK:
                //activity.toolbar.setVisibility(View.GONE);
                return fragmentLock;

            case VIEW_DASHBOARD:
                return fragmentDashboard;

            case VIEW_WORLD:
                //if (data != null) fragmentWorld.setStat((CountryStat) data);
                return fragmentWorld;

            case VIEW_DNS:
                //fragmentDNS.setZone(zoneManager.selected);
                return fragmentDNS;

            case VIEW_ADD_DNS_RECORD:
                //fragmentAddDNS.setZone(zoneManager.selected);
                //fragmentAddDNS.record = (DNSRecord) data;
                return fragmentAddDNS;

            case VIEW_APPS:
                return fragmentApps;

            case VIEW_WHOIS:
                return fragmentWhois;

            case VIEW_HISTORY:
                return fragmentHistory;

            case VIEW_FIREWALL:
                //fragmentFirewall.setZone(zoneManager.selected);
                return fragmentFirewall;

            case VIEW_IPS:
                return fragmentIPS;

            case VIEW_INTELLIGENCE:
                return fragmentIntel;

            case VIEW_COMMUNITY:
                return fragmentCommunity;

            case VIEW_COMMUNITY_TOPIC:
                //fragmentTopic.topic = (Topic) data;
                //if (data != null) activity.setTitle(((Topic) data).title);
                return fragmentTopic;

            case VIEW_SETTINGS:
                //fragmentSettings.setZone(zoneManager.selected);
                fragmentSettings.actualView = FragmentSettings.VIEW_MENU;
                return fragmentSettings;

            case VIEW_NOTIFICATION:
                //fragmentNotifications.setZone(zoneManager.selected);
                return fragmentNotifications;

            case VIEW_ZONE_SELECTOR:
                return zoneSelector;

            case VIEW_ACCOUNT_SELECTOR:
                return accountSelector;

            case VIEW_CLOUDFLARE_STATUS:
                cloudflareStatus.lastView = actualView;
                return cloudflareStatus;

            case VIEW_CLOUDFLARE_BLOG:
                if (!actualView.equals(VIEW_CLOUDFLARE_POST)) cloudflareBlog.lastView = actualView;
                return cloudflareBlog;

            case VIEW_CLOUDFLARE_POST:
                cloudflarePost.lastView = actualView;
                /*if (data instanceof CFPost) {
                    cloudflarePost.setPost((CFPost) data);
                } else if (data instanceof String) {
                    cloudflarePost.setPost(null);
                    cloudflarePost.setPostToLoad((String) data);
                }*/
                return  cloudflarePost;

            case VIEW_PANIC:
                //if (data instanceof Exception) fragmentPanic.setError(((Exception) data).getMessage());
                return new FragmentPanic();

            default:
                return new FragmentCC();
        }
    }

    @Override
    public boolean onNavigationItemSelected(@NonNull MenuItem item) {
        /*if (zoneManager.selected == null) {
            activity.showAlert(new Alert(Alert.INFO, R.string.select_zone_first));
            return false;
        } else*/ if (item.getItemId() == R.id.nav_dashboard) {
            setView(VIEW_DASHBOARD, null);
            return true;
        } else if (item.getItemId() == R.id.nav_dns) {
            setView(VIEW_DNS, null);
            return true;
        }/* else if (item.getItemId() == R.id.nav_community) {
            setView(VIEW_COMMUNITY, null);
            return true;
        } else if (item.getItemId() == R.id.nav_apps) {
            setView(VIEW_APPS, null);
            return true;
        } else if (item.getItemId() == R.id.nav_settings) {
            setView(VIEW_SETTINGS, null);
            return true;
        }*/
        return false;
    }

    public boolean onCreateOptionsMenu(MainActivity activity, Menu menu) {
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
            case VIEW_COMMUNITY_TOPIC:
                inflater.inflate(R.menu.cf_post, menu);
                return true;
            case VIEW_COMMUNITY:
                inflater.inflate(R.menu.community, menu);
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
        fragmentWorld = new FragmentWorld();
        fragmentFirewall = new FragmentFirewall();
        fragmentCommunity = new FragmentCommunity();
        fragmentTopic = new FragmentTopic();
        fragmentSettings = new FragmentSettings();
        fragmentDashboard = new FragmentDashboard();
        zoneSelector = new FragmentZoneSelector();
        cloudflareStatus = new FragmentCloudflareStatus();
        cloudflareBlog = new FragmentCloudflareBlog();
        cloudflarePost = new FragmentCloudflarePost();
        fragmentNotifications = new FragmentNotifications();
    }

    public void onBackPressed(MainActivity activity) {
        historyManager.back(activity);
    }
}
