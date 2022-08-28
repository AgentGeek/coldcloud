package network.revolutions.app.coldcloud.activity;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.app.AppCompatDelegate;

import android.content.ClipboardManager;
import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.ProgressBar;
import android.widget.Toast;

import com.google.android.material.chip.ChipGroup;
import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;

import network.revolutions.app.coldcloud.MainActivity;
import network.revolutions.app.coldcloud.R;
import network.revolutions.app.coldcloud.dialog.DialogHelper;
import network.revolutions.app.coldcloud.network.CFApi;
import network.revolutions.app.coldcloud.object.Logger;

public class LoginActivity extends AppCompatActivity {

    private ProgressBar progress;
    private TextInputEditText emailInput;
    private TextInputEditText keyInput;
    private TextInputLayout emailLayout;
    private TextInputLayout keyLayout;
    private ChipGroup connectionMode;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(null);
        AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_YES);
        setContentView(R.layout.activity_login);

        progress = findViewById(R.id.progress);
        emailInput = findViewById(R.id.email);
        emailLayout = findViewById(R.id.email_layout);
        keyInput = findViewById(R.id.apikey);
        keyLayout = findViewById(R.id.apikey_layout);
        keyLayout.setEndIconOnClickListener(v -> pastKey());
        connectionMode = findViewById(R.id.connection_mode);

        connectionMode.setOnCheckedStateChangeListener((group, checkedIds) -> {
            if (checkedIds.get(0) == R.id.login_master_key) {
                emailLayout.setVisibility(View.VISIBLE);
                keyLayout.setHint(R.string.apikey);
            } else if (checkedIds.get(0) == R.id.login_token) {
                emailLayout.setVisibility(View.GONE);
                keyLayout.setHint(R.string.api_token);
            }
        });

        findViewById(R.id.login_btn).setOnClickListener(v -> testAndLogin());
        findViewById(R.id.help_btn).setOnClickListener(view -> {
            DialogHelper helper = new DialogHelper();
            helper.show(getSupportFragmentManager(), DialogHelper.TAG);
        });

        setLoading(false);
    }

    private void pastKey() {
        try {
            ClipboardManager clipboard = (ClipboardManager) getSystemService(CLIPBOARD_SERVICE);
            if (clipboard.getPrimaryClip() == null) return;
            CharSequence key = clipboard.getPrimaryClip().getItemAt(0).getText();
            keyInput.setText(key);
        } catch (Exception e) {
            Logger.error(e);
            Toast.makeText(this, e.getLocalizedMessage(), Toast.LENGTH_SHORT).show();
        }
    }

    private void setLoading(boolean b) {
        progress.setVisibility(b ? View.VISIBLE : View.INVISIBLE);
    }

    private void testAndLogin() {
        if (!verify()) return;
        setLoading(true);

        if (connectionMode.getCheckedChipId() == R.id.login_token) {
            testAndLoginToken();
            return;
        }

        String email = emailInput.getText().toString();
        String apikey = keyInput.getText().toString();

        CFApi.testAndSave(this, email, apikey, (connected, error) -> {
            if (!connected) {
                setLoading(false);
                if (error != null) showError(error);
                return;
            }

            Intent intent = new Intent(LoginActivity.this, MainActivity.class);
            startActivity(intent);
        });
    }

    private void testAndLoginToken() {
        String token = keyInput.getText().toString();

        CFApi.verifyToken(this, token, (result, exception) -> {
            if (!result) {
                setLoading(false);
                return;
            }

            Intent intent = new Intent(LoginActivity.this, MainActivity.class);
            startActivity(intent);
        });
    }

    private void showError(Exception error) {
        Logger.error(error);
        String msg = error.getMessage().startsWith("400") ? getString(R.string.invalid_credential) : error.getMessage();
        Toast.makeText(this, msg, Toast.LENGTH_LONG).show();
    }

    private boolean verify() {
        boolean exit = true;

        if (keyInput.getText().toString().isEmpty()) {
            keyLayout.setError(getString(R.string.cant_be_empty));
            keyLayout.setErrorEnabled(true);
            exit = false;
        } else {
            keyLayout.setErrorEnabled(false);
        }

        // if token mode don't check email
        if (connectionMode.getCheckedChipId() == R.id.login_token) return exit;

        if (emailInput.getText().toString().isEmpty()) {
            emailLayout.setErrorEnabled(true);
            emailLayout.setError(getString(R.string.cant_be_empty));
            exit = false;
        } else {
            emailLayout.setErrorEnabled(false);
        }

        return exit;
    }


}