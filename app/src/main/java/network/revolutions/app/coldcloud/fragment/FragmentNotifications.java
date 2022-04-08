package network.revolutions.app.coldcloud.fragment;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;

import network.revolutions.app.coldcloud.R;
import network.revolutions.app.coldcloud.object.User;
import network.revolutions.app.coldcloud.adapter.DNSRecordAdapter;
import network.revolutions.app.coldcloud.network.CFApi;
import network.revolutions.app.coldcloud.object.Notification;
import network.revolutions.app.coldcloud.ui.ViewManager;

public class FragmentNotifications extends FragmentCC {

    private RecyclerView recycler;
    private LinearLayout emptyContainer;
    private DNSRecordAdapter adapter;

    @Override
    public void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        this.enableBackView = true;
        this.lastView = ViewManager.VIEW_SETTINGS;
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View root = inflater.inflate(R.layout.fragment_notifications, container, false);
        recycler = root.findViewById(R.id.recycler);
        emptyContainer = root.findViewById(R.id.no_notifications_container);

        return root;
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        updateList();
    }

    private void updateList() {
        setLoading(true);

        String accountId = User.getAccountId(getContext());
        if (accountId.isEmpty()) {
            CFApi.getAccountId(getContext(), (success, result) -> {
                setLoading(false);
                if (!success) return;

                updateList();
            });
            return;
        }

        CFApi.getNotifications(getContext(), (success, notifications) -> {
            setLoading(false);
            if (!success) return;

            //Log.d("HERE", "onResult: size notifications list: "+notifications.size());
            displayList(notifications);
        });
    }

    private void displayList(ArrayList<Notification> notifications) {
        if (!isVisible()) return;
        if (notifications.size() == 0) {
            showEmpty(true);
            return;
        }

        showEmpty(false);
        recycler.setLayoutManager(new LinearLayoutManager(getContext()));
        //adapter = new DNSRecordAdapter(getContext(), records, zone);
        recycler.setAdapter(adapter);
        setLoading(false);
    }

    private void showEmpty(boolean b) {
        emptyContainer.setVisibility(b ? View.VISIBLE : View.GONE);
        recycler.setVisibility(b ? View.GONE : View.VISIBLE);
    }


}
