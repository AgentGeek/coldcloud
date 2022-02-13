package network.revolutions.app.coldcloud.fragment;

import android.os.Bundle;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.ImageView;
import android.widget.Spinner;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import com.google.android.material.button.MaterialButton;
import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;

import org.json.JSONObject;

import network.revolutions.app.coldcloud.R;
import network.revolutions.app.coldcloud.network.CFApi;
import network.revolutions.app.coldcloud.ui.ViewManager;

public class FragmentAddDNS extends FragmentCC implements AdapterView.OnItemSelectedListener {

    private static final int A = 0;
    private static final int AAAA = 1;
    private static final int CAA = 2;
    private static final int CERT = 3;
    private static final int CNAME = 4;
    private static final int DS = 0;
    private static final int HTTPS = 0;
    private static final int LOC = 0;
    private static final int MX = 0;
    private static final int NAPTR = 0;
    private static final int NS = 0;
    private static final int PTR = 0;
    private static final int SMIMEA = 0;
    private static final int SPF = 0;
    private static final int SRV = 0;
    private static final int SSHFP = 0;
    private static final int SVCB = 0;
    private static final int TLSA = 0;
    private static final int TXT = 0;
    private static final int URI = 0;

    private Spinner ttl;
    private Spinner type;
    private Spinner tag;
    private ImageView proxy;
    private TextInputEditText content;
    private TextInputLayout contentLayout;
    private TextInputEditText name;
    private TextInputLayout nameLayout;
    private TextInputEditText caDomain;
    private TextInputLayout caDomainLayout;
    private TextInputEditText certType;
    private TextInputLayout certTypeLayout;
    private TextInputEditText keyTag;
    private TextInputLayout keyTagLayout;
    private TextInputEditText algorithm;
    private TextInputLayout algorithmLayout;
    private MaterialButton addBtn;

    private boolean proxied = true;

    @Override
    public void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        this.enableBackView = true;
        this.lastView = ViewManager.VIEW_DNS;
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View root = inflater.inflate(R.layout.fragment_add_dns, container, false);

        // spinner type
        ArrayAdapter<CharSequence> adapterType = ArrayAdapter.createFromResource(getContext(), R.array.dns_records, android.R.layout.simple_spinner_item);
        adapterType.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        type = root.findViewById(R.id.record_type);
        type.setAdapter(adapterType);
        type.setOnItemSelectedListener(this);

        // spinner ttl
        ArrayAdapter<CharSequence> adapterTTL = ArrayAdapter.createFromResource(getContext(), R.array.ttl, android.R.layout.simple_spinner_item);
        adapterTTL.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        ttl = root.findViewById(R.id.record_ttl);
        ttl.setAdapter(adapterTTL);

        proxy = root.findViewById(R.id.record_proxy);
        proxy.setOnClickListener(v -> {
            proxied = !proxied;
            proxy.setImageResource(proxied ? R.drawable.ic_proxied : R.drawable.ic_no_proxy);
        });
        content = root.findViewById(R.id.record_content);
        contentLayout = root.findViewById(R.id.record_content_layout);
        name = root.findViewById(R.id.record_name);
        nameLayout = root.findViewById(R.id.record_name_layout);
        addBtn = root.findViewById(R.id.record_add);
        addBtn.setOnClickListener(v -> createDNSRecord());

        /* Other
        ArrayAdapter<CharSequence> adapterTag = ArrayAdapter.createFromResource(getContext(), R.array.caa_tag, android.R.layout.simple_spinner_item);
        adapterTTL.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        tag = root.findViewById(R.id.record_tag_spinner);
        tag.setAdapter(adapterTag);

        caDomain = root.findViewById(R.id.record_ca_domain);
        caDomainLayout = root.findViewById(R.id.record_ca_domain_layout);
        certType = root.findViewById(R.id.record_cert_type);
        certTypeLayout = root.findViewById(R.id.record_cert_type_layout);
        keyTag = root.findViewById(R.id.record_key_tag);
        keyTagLayout = root.findViewById(R.id.record_key_tag_layout);
        algorithm = root.findViewById(R.id.record_algorithm);
        algorithmLayout = root.findViewById(R.id.record_algorithm_layout);*/

        return root;
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) { }

    @Override
    public void onItemSelected(AdapterView<?> parent, View view, int position, long id) { updateView(position); }

    @Override
    public void onNothingSelected(AdapterView<?> parent) {}

    private void createDNSRecord() {
        if (!verify()) return;

        try {
            JSONObject record = new JSONObject();
            record.put("type", type.getSelectedItem().toString());
            record.put("content", content.getText().toString());
            record.put("name", name.getText().toString());
            record.put("ttl", getTTLValue());
            record.put("proxied", proxied);

            setLoading(true);
            send(record);
        } catch (Exception e) {
            e.printStackTrace();
            Toast.makeText(getContext(), R.string.error_json, Toast.LENGTH_SHORT).show();
            setLoading(false);
        }
    }

    private void send(JSONObject record) {
        CFApi.addDNSRecords(getContext(), zone.zoneId, record, (success, body) -> {
            Log.d("HERE", "onResult: "+ body.toString());
            setLoading(false);
            if (success) {
                Toast.makeText(getContext(), R.string.dns_record_added, Toast.LENGTH_LONG).show();
            } else {
                Toast.makeText(getContext(), "Error", Toast.LENGTH_LONG).show();
                Log.d("HERE", "onResult: error: "+body.toString());
            }
        });
    }

    private int getTTLValue() {
        //Log.d("HERE", "getTTLValue: "+ ttl.getSelectedItem().toString());
        String value = ttl.getSelectedItem().toString().toLowerCase();
        if (value.equals("auto")) return 1;

        String[] split = value.split(" ");
        int base = Integer.parseInt(split[0]);

        if (split[1].contains("minute")) {
            base *= 60;
        } else if (split[1].contains("hour")) {
            base *= 60 * 60;
        } else if (split[1].contains("day")) {
            base *= 60 * 60 * 24;
        }

        return base;
    }

    private boolean verify() {
        boolean exit = true;

        if (name.getText().length() == 0) {
            nameLayout.setErrorEnabled(true);
            nameLayout.setError(getString(R.string.cant_be_empty));
            exit = false;
        } else if (name.getText().length() > 255) {
            nameLayout.setErrorEnabled(true);
            nameLayout.setError(getString(R.string.too_long));
            exit = false;
        } else {
            nameLayout.setErrorEnabled(false);
        }

        if (content.getText().length() == 0) {
            contentLayout.setErrorEnabled(true);
            contentLayout.setError(getString(R.string.cant_be_empty));
            exit = false;
        } else {
            contentLayout.setErrorEnabled(false);
        }

        return exit;
    }


    private void updateView(int position) {
        // reset the view first
        resetView();

        /*switch (position) {
            case A:
            case AAAA:
            case CNAME:
                ttl.setVisibility(View.VISIBLE);
                proxy.setVisibility(View.VISIBLE);
                contentLayout.setVisibility(View.VISIBLE);
                return;

            case CAA:
                ttl.setVisibility(View.VISIBLE);
                tag.setVisibility(View.VISIBLE);
                caDomainLayout.setVisibility(View.VISIBLE);
                return;

            case CERT:
                ttl.setVisibility(View.VISIBLE);
                certTypeLayout.setVisibility(View.VISIBLE);
                keyTagLayout.setVisibility(View.VISIBLE);
                algorithmLayout.setVisibility(View.VISIBLE);
                contentLayout.setVisibility(View.VISIBLE);
                contentLayout.setHint(getString(R.string.certificate));
                return;


            default:
                addBtn.setVisibility(View.GONE);
                return;
        }*/
    }

    private void resetView() {
        // name + type are always visible
        ttl.setVisibility(View.VISIBLE);
        proxy.setVisibility(View.VISIBLE);
        contentLayout.setVisibility(View.VISIBLE);
        contentLayout.setHint(getString(R.string.content));

        addBtn.setVisibility(View.VISIBLE);
    }
}
