package network.revolutions.app.coldcloud;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.app.AppCompatDelegate;
import androidx.appcompat.widget.PopupMenu;
import androidx.appcompat.widget.Toolbar;

import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.view.ContextMenu;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import java.util.Objects;

import network.revolutions.app.coldcloud.activity.LoginActivity;
import network.revolutions.app.coldcloud.fragment.FragmentCC;
import network.revolutions.app.coldcloud.fragment.FragmentCloudflarePost;
import network.revolutions.app.coldcloud.fragment.FragmentCloudflareStatus;
import network.revolutions.app.coldcloud.fragment.FragmentCommunity;
import network.revolutions.app.coldcloud.fragment.FragmentFirewall;
import network.revolutions.app.coldcloud.fragment.FragmentPanic;
import network.revolutions.app.coldcloud.fragment.FragmentTopic;
import network.revolutions.app.coldcloud.object.AppParameter;
import network.revolutions.app.coldcloud.object.Logger;
import network.revolutions.app.coldcloud.object.NotificationManager;
import network.revolutions.app.coldcloud.object.User;
import network.revolutions.app.coldcloud.object.Zone;
import network.revolutions.app.coldcloud.params.AppParamTheme;
import network.revolutions.app.coldcloud.ui.AccountManager;
import network.revolutions.app.coldcloud.ui.Alert;
import network.revolutions.app.coldcloud.ui.LayoutManager;
import network.revolutions.app.coldcloud.ui.UIHandler;
import network.revolutions.app.coldcloud.ui.ViewManager;
import network.revolutions.app.coldcloud.ui.ZoneManager;
import network.revolutions.app.coldcloud.work.WorkerManager;

public class MainActivity extends AppCompatActivity implements PopupMenu.OnMenuItemClickListener, AdapterView.OnItemSelectedListener {

    public Toolbar toolbar;
    private TextView toolbarTitle;
    public ImageView toolbarIcon;
    private ProgressBar progress;
    private LinearLayout alertContainer;

    public ZoneManager zoneManager;
    public ViewManager viewManager;
    public boolean unlocked = false;


    public boolean ready = false;
    public AccountManager accountManager;
    UIHandler ui;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(null);

        // define theme
        int theme = AppParameter.getInt(this, AppParameter.THEME, 0);
        AppCompatDelegate.setDefaultNightMode(AppParamTheme.getNightMode(theme));
        setTheme(AppParamTheme.getTheme(theme));
        setContentView(R.layout.activity_main2);

        ui = new UIHandler(this);
        accountManager = new AccountManager();
        viewManager = new ViewManager(this);

        refreshAccount(true);

        /*NotificationManager.verifyChannel(this);
        start();

        WorkerManager.init(this);*/
    }

    private void refreshAccount(boolean firstRun) {
        ready = false;
        setLoading(true);
        accountManager.refresh(this, new AccountManager.RefreshListener() {
            @Override
            public void onRefresh() {
                ui.updateZones(MainActivity.this, accountManager.getZones());
                ui.setLoading(false);
                Log.d("HERE", "onRefresh: Accounts: "+accountManager.getCount());
                if (firstRun) start2(); else refreshActualView();
            }

            @Override
            public void onError(Exception e) {
                panic(e);
            }
        });
    }

    private void refreshActualView() {
        Toast.makeText(this, "REFRESH", Toast.LENGTH_LONG).show();
    }

    private void panic(Exception e) {
        viewManager.setView(ViewManager.VIEW_PANIC, fragment -> ((FragmentPanic) fragment).setError(e.getMessage()));
    }

    public Zone getZone() {
        return accountManager.getZone();
    }

    @Override
    public void onCreateContextMenu(ContextMenu menu, View v, ContextMenu.ContextMenuInfo menuInfo) {
        super.onCreateContextMenu(menu, v, menuInfo);
        ui.onCreateContextMenu(v, this, accountManager);
    }

    @Override
    public boolean onMenuItemClick(MenuItem item) {
        int size = accountManager.getCount();
        if (item.getItemId() < size) {
            Log.d("HERE", "onMenuItemClick: CHANGE ACCOUNT -> "+item.getItemId());
            changeAccount(item.getItemId());
        } else if (item.getItemId() == size+1) {
            Log.d("HERE", "onMenuItemClick: SETTINGS");
        } else if (item.getItemId() == size+2) {
            Log.d("HERE", "onMenuItemClick: LOGOUT");
        }


        return false;
    }

    private void changeAccount(int position) {
        // update avatar letter
        ui.updateAvatarLetter(accountManager.getAccounts().get(position).email);
        // change account, auto refresh zone if needed
        ui.setLoading(true);
        accountManager.setSelected(this, position, new AccountManager.RefreshListener() {
            @Override
            public void onRefresh() {
                // update zone spinner
                ui.updateZones(MainActivity.this, accountManager.getZones());
                ui.setLoading(false);
            }

            @Override
            public void onError(Exception e) {

            }
        });
    }

    public void setLoading(boolean show) {
        ui.setLoading(show);
    }

    private void start2() {
        viewManager.setView(ViewManager.VIEW_DASHBOARD);
    }

    /* OLD */

    private void start() {
        if (!User.isConnected(this)) {
            Logger.info("User not connected, show LoginActivity");
            Intent login = new Intent(this, LoginActivity.class);
            startActivity(login);
            return;
        }

        toolbar = findViewById(R.id.toolbar);
        toolbarTitle = findViewById(R.id.toolbar_title);
        toolbarIcon = findViewById(R.id.toolbar_icon);
        progress = findViewById(R.id.progress);
        alertContainer = findViewById(R.id.alert_container);
        setSupportActionBar(toolbar);
        setLoading(false);

        zoneManager = new ZoneManager(this);
        //accountManager = new AccountManager(this);
        viewManager = new ViewManager(this);

        runView();
    }

    private void runView() {
        // reset
        if (viewManager != null) viewManager.resetAllView();

        // build bottom nav
        buildBottomNav();

        // load home view
        String viewHome = zoneManager.selected == null ? ViewManager.VIEW_ZONE_SELECTOR : getHomeView();

        // check for required view
        if (shouldDoSpecificView(viewHome)) return;

        // check if biometric is enable
        if (AppParameter.getBoolean(this, AppParameter.ENABLE_FINGERPRINT, false) && !unlocked) viewHome = ViewManager.VIEW_LOCK;

        // run home
        viewManager.setView(viewHome, null);
        if (Objects.equals(viewHome, ViewManager.VIEW_ZONE_SELECTOR)) setLoading(true);
    }

    private String getHomeView() {
        /*int home = bottomNav.getMenu().getItem(0).getItemId();
        if (home == R.id.nav_dashboard) return ViewManager.VIEW_DASHBOARD;
        if (home == R.id.nav_dns) return ViewManager.VIEW_DNS;
        if (home == R.id.nav_apps) return ViewManager.VIEW_APPS;
        if (home == R.id.nav_community) return ViewManager.VIEW_COMMUNITY;
        if (home == R.id.nav_settings) return ViewManager.VIEW_SETTINGS;

        showAlert(new Alert(Alert.ERROR, "Internal Error loading home view"));*/
        return ViewManager.VIEW_SETTINGS;
    }

    private void buildBottomNav() {
        try {
            /*bottomNav.getMenu().clear();
            Menu menu = bottomNav.getMenu();

            if (LayoutManager.hasDashboard()) menu.add(Menu.NONE, R.id.nav_dashboard, Menu.NONE, getString(R.string.dashboard)).setIcon(R.drawable.ic_dashboard);
            if (LayoutManager.get(LayoutManager.DNS)) menu.add(Menu.NONE, R.id.nav_dns, Menu.NONE, getString(R.string.dns)).setIcon(R.drawable.ic_dns);

            menu.add(Menu.NONE, R.id.nav_apps, Menu.NONE, getString(R.string.apps)).setIcon(R.drawable.ic_apps);
            menu.add(Menu.NONE, R.id.nav_community, Menu.NONE, getString(R.string.community)).setIcon(R.drawable.ic_community);
            menu.add(Menu.NONE, R.id.nav_settings, Menu.NONE, getString(R.string.settings)).setIcon(R.drawable.ic_settings);*/
        } catch (Exception e) {
            Log.d("UI", "Error configuring menu");
            e.printStackTrace();
        }
    }

    private boolean shouldDoSpecificView(String homeView) {
        Bundle extras = getIntent().getExtras();
        if (extras == null) return false;

        String view = extras.getString("view");
        if (view == null || view.isEmpty()) return false;

        if (view.equals(ViewManager.VIEW_CLOUDFLARE_POST)) {
            Logger.info("Load Cloudflare post: "+extras.getString("post-url"));
            viewManager.actualView = homeView;
            //viewManager.setView(ViewManager.VIEW_CLOUDFLARE_POST, extras.getString("post-url"));
            return true;
        }

        return false;
    }

    private void onToolbarIconClick() {
        if (viewManager.actualView.equals(ViewManager.VIEW_FIREWALL)) {
            ((FragmentFirewall) viewManager.actualFragment).onBack();
            return;
        }
        if (!viewManager.actualFragment.enableBackView) return;

        if (viewManager.actualView.equals(ViewManager.VIEW_CLOUDFLARE_STATUS)) {
            String lastView = viewManager.actualFragment.lastView;
            viewManager.setView(lastView, null);
        } else {
            viewManager.setView(viewManager.actualFragment.lastView, null);
        }
    }

    //public void setLoading(boolean loading) { progress.setVisibility(loading ? View.VISIBLE : View.GONE); }

    public void setTitle(String title) { toolbarTitle.setText(title); }
    public void setTitle(int resId) { toolbarTitle.setText(resId); }

    public void setToolbarIcon(int icon, @Nullable View.OnClickListener listener) {
        if (icon == -1) {
            toolbarIcon.setVisibility(View.GONE);
        } else {
            toolbarIcon.setVisibility(View.VISIBLE);
            toolbarIcon.setImageResource(icon);
            toolbarIcon.setOnClickListener(listener == null ? (view -> onToolbarIconClick()) : listener);
        }
    }

    @Override
    public boolean onCreateOptionsMenu(Menu menu) { return viewManager.onCreateOptionsMenu(this, menu); }

    @Override
    protected void onResume() {
        super.onResume();
        //runView();
    }

    @Override
    protected void onPause() {
        super.onPause();
        this.unlocked = false;
    }

    @Override
    public void onBackPressed() {
        if (viewManager == null) super.onBackPressed();
        else viewManager.onBackPressed(this);
    }

    @Override
    public boolean onOptionsItemSelected(@NonNull MenuItem item) {
        if (item.getItemId() == R.id.swap_zone) {
            viewManager.setView(ViewManager.VIEW_ZONE_SELECTOR, null);
            return true;
        } else if (item.getItemId() == R.id.nav_add_dns_record) {
            viewManager.setView(ViewManager.VIEW_ADD_DNS_RECORD, null);
            return true;
        }/* else if (item.getItemId() == R.id.nav_add_firewall_rule) {
            viewManager.setView(ViewManager.VIEW_ADD_FIREWALL, null);
            return true;
        } */else if (item.getItemId() == R.id.nav_cloudflare_status) {
            viewManager.setView(ViewManager.VIEW_CLOUDFLARE_STATUS, null);
            return true;
        } else if (item.getItemId() == R.id.nav_blog) {
            viewManager.setView(ViewManager.VIEW_CLOUDFLARE_BLOG, null);
            return true;
        } else if (item.getItemId() == R.id.actualise_status && viewManager.actualView.equals(ViewManager.VIEW_CLOUDFLARE_STATUS)) {
            ((FragmentCloudflareStatus) viewManager.actualFragment).updateList();
            return true;
        } else if (item.getItemId() == R.id.nav_logout) {
            logout();
            return true;
        } else if (item.getItemId() == R.id.show_on_web) {
            if (viewManager.actualView.equals(ViewManager.VIEW_CLOUDFLARE_POST)) ((FragmentCloudflarePost) viewManager.actualFragment).showOnWeb();
            if (viewManager.actualView.equals(ViewManager.VIEW_COMMUNITY_TOPIC)) ((FragmentTopic) viewManager.actualFragment).showOnWeb();
            return true;
        } else if (item.getItemId() == R.id.search_topic) {
            if (viewManager.actualView.equals(ViewManager.VIEW_COMMUNITY)) ((FragmentCommunity) viewManager.actualFragment).openSearch();
            return true;
        }
        return false;
    }

    private void logout() {
        setLoading(true);
        User.logout(this);
        viewManager.resetAllView();

        // run login
        Intent intent = new Intent(this, LoginActivity.class);
        startActivity(intent);
    }

    public void showAlert(Alert alert) {
        alert.setActivity(this);
        alert.show(alertContainer);
    }

    public void unlock() {
        this.unlocked = true;
        this.runView();
        showAlert(new Alert(Alert.SUCCESS, R.string.authenticated));
    }

    @Override
    public void onItemSelected(AdapterView<?> adapterView, View view, int i, long l) {
        Log.d("HERE", "onItemSelected: SELECT ZONE: "+i);
        accountManager.setSelectedZone(i);
    }

    @Override
    public void onNothingSelected(AdapterView<?> adapterView) {

    }
}