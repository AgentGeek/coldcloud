package network.revolutions.app.coldcloud.fragment;

import android.os.Bundle;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.recyclerview.widget.ItemTouchHelper;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;

import network.revolutions.app.coldcloud.R;
import network.revolutions.app.coldcloud.adapter.DNSRecordAdapter;
import network.revolutions.app.coldcloud.network.CFApi;
import network.revolutions.app.coldcloud.object.DNSRecord;

public class FragmentDNS extends FragmentCC {

    private RecyclerView recycler;
    private DNSRecordAdapter adapter;
    private ArrayList<DNSRecord> records = new ArrayList<>();

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View root = inflater.inflate(R.layout.fragment_dns, container, false);
        recycler = root.findViewById(R.id.recycler);

        ItemTouchHelper.SimpleCallback simpleCallback = new ItemTouchHelper.SimpleCallback(0, ItemTouchHelper.LEFT) {
            @Override
            public boolean onMove(@NonNull RecyclerView recyclerView, @NonNull RecyclerView.ViewHolder viewHolder, @NonNull RecyclerView.ViewHolder target) {
                return false;
            }

            @Override
            public void onSwiped(@NonNull RecyclerView.ViewHolder viewHolder, int direction) {
                setLoading(true);
                int position = viewHolder.getAdapterPosition();

                Log.d("HERE", "onSwiped: direction " + direction);
                Log.d("HERE", "onSwiped: position " + position);
                deleteDNSRecord(position);
            }
        };

        ItemTouchHelper itemTouchHelper = new ItemTouchHelper(simpleCallback);
        itemTouchHelper.attachToRecyclerView(recycler);

        return root;
    }

    private void deleteDNSRecord(int position) {
        DNSRecord record = records.get(position);

        CFApi.deleteDNSRecord(getContext(), zone.zoneId, record, (success, body) -> {
            setLoading(false);
            if (!success) {
                Toast.makeText(getContext(), "Cannot remove Record", Toast.LENGTH_LONG).show();
                adapter.notifyItemChanged(position);
            } else {
                adapter.remove(position);
            }
        });
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        updateList();
    }

    private void updateList() {
        setLoading(true);
        CFApi.getDNSRecords(getContext(), zone.zoneId, (success, records) -> {
            if (!success) {
                Log.d("HERE", "updateList: failed");
                setLoading(false);
                return;
            }

            FragmentDNS.this.records = records;
            displayList();
        });
    }

    private void displayList() {
        if (!isVisible()) return;
        recycler.setLayoutManager(new LinearLayoutManager(getContext()));
        adapter = new DNSRecordAdapter(getContext(), records, zone);
        recycler.setAdapter(adapter);
        setLoading(false);
    }


}
