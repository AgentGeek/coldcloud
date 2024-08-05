package network.revolutions.app.coldcloud.ui;

import android.content.Context;
import android.util.Log;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.ImageView;
import android.widget.ProgressBar;
import android.widget.Spinner;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.appcompat.widget.PopupMenu;
import androidx.drawerlayout.widget.DrawerLayout;

import com.google.android.material.navigation.NavigationView;

import java.util.ArrayList;

import network.revolutions.app.coldcloud.MainActivity;
import network.revolutions.app.coldcloud.R;
import network.revolutions.app.coldcloud.object.Zone;

public class UIHandler implements PopupMenu.OnMenuItemClickListener {

    private final DrawerLayout drawerLayout;
    private final ProgressBar progressBar;
    private final NavigationView navigationView;
    private final Spinner zoneSpinner;
    private final TextView avatar;

    public UIHandler(MainActivity activity) {
        avatar = activity.findViewById(R.id.navbar_avatar);
        drawerLayout = activity.findViewById(R.id.drawer_layout);
        progressBar = activity.findViewById(R.id.navbar_progress);
        navigationView = activity.findViewById(R.id.navigation_view);
        zoneSpinner = activity.findViewById(R.id.navbar_spinner_zone);
        zoneSpinner.setOnItemSelectedListener(activity);

        // Menu
        activity.findViewById(R.id.navbar_menu).setOnClickListener(view -> openDrawer());
        // Avatar
        activity.registerForContextMenu(avatar);
        avatar.setOnClickListener(View::showContextMenu);


        // Navigation view
        navigationView.setNavigationItemSelectedListener(new NavigationView.OnNavigationItemSelectedListener() {
            @Override
            public boolean onNavigationItemSelected(@NonNull MenuItem item) {
                Log.d("HERE", "onNavigationItemSelected: "+item.getTitle());
                navigationView.setCheckedItem(item.getItemId());
                return true;
            }
        });
    }

    private void openDrawer() {
        Log.d("HERE", "onClick: OPEN MENU");
        // if not ready don't open
        drawerLayout.open();
    }

    public void onCreateContextMenu(View v, MainActivity activity, AccountManager accountManager) {
        PopupMenu popupmenu = new PopupMenu(activity, v);
        Menu menu = popupmenu.getMenu();
        // build accounts
        for (int i = 0; i < accountManager.getAccounts().size(); i++) {
            menu.add(0, i, i, accountManager.getAccounts().get(i).email);
        }
        // settings
        int size = accountManager.getCount();
        menu.add(1, size+1, size+1, activity.getString(R.string.settings));
        menu.add(1, size+2, size+2, activity.getString(R.string.logout));
        // options
        menu.setGroupDividerEnabled(true);
        popupmenu.setOnMenuItemClickListener(activity);
        // show
        popupmenu.show();
    }

    @Override
    public boolean onMenuItemClick(MenuItem item) {

        return false;
    }

    public void setLoading(boolean b) {
        progressBar.setVisibility(b ? View.VISIBLE : View.GONE);
    }

    public void updateZones(Context context, ArrayList<Zone> zones) {
        ArrayAdapter<Zone> adapter = new ArrayAdapter<>(context, android.R.layout.simple_spinner_item, zones);
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        zoneSpinner.setAdapter(adapter);
    }

    public void updateAvatarLetter(String str) {
        avatar.setText(Character.toString(Character.toUpperCase(str.charAt(0))));
    }
}
