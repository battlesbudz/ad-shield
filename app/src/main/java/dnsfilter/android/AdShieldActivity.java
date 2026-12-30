/*
 * Ad Shield - based on personalDNSfilter by Ingo Zenz.
 * This program is licensed under the GNU General Public License version 2.
 */
package dnsfilter.android;

import android.app.Activity;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.net.VpnService;
import android.os.Build;
import android.os.Bundle;
import android.view.Gravity;
import android.view.View;
import android.widget.Button;
import android.widget.CompoundButton;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.Switch;
import android.widget.TextView;
import android.widget.Toast;

/** Small home screen for turning DNS blocking on and off. */
public class AdShieldActivity extends Activity {
    private static final int REQUEST_VPN = 41;
    private static final int REQUEST_NOTIFICATIONS = 42;
    private Switch blockingSwitch;
    private TextView statusText;
    private boolean changingSwitch;
    private boolean startAfterNotificationPermission;

    @Override
    protected void onCreate(Bundle state) {
        super.onCreate(state);
        AndroidEnvironment.initEnvironment(this);
        buildScreen();
    }

    @Override
    protected void onResume() {
        super.onResume();
        updateStatus();
    }

    private void buildScreen() {
        int pad = dp(24);
        ScrollView scroll = new ScrollView(this);
        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setGravity(Gravity.CENTER_HORIZONTAL);
        root.setPadding(pad, dp(32), pad, pad);
        scroll.addView(root);

        TextView title = new TextView(this);
        title.setText(R.string.app_name);
        title.setTextSize(30);
        title.setGravity(Gravity.CENTER);
        root.addView(title, matchWrap());

        statusText = new TextView(this);
        statusText.setTextSize(18);
        statusText.setGravity(Gravity.CENTER);
        LinearLayout.LayoutParams statusParams = matchWrap();
        statusParams.topMargin = dp(28);
        root.addView(statusText, statusParams);

        blockingSwitch = new Switch(this);
        blockingSwitch.setText(R.string.main_switch);
        blockingSwitch.setTextSize(20);
        blockingSwitch.setPadding(dp(12), dp(18), dp(12), dp(18));
        blockingSwitch.setScaleX(1.25f);
        blockingSwitch.setScaleY(1.25f);
        LinearLayout.LayoutParams switchParams = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.WRAP_CONTENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        switchParams.gravity = Gravity.CENTER;
        switchParams.topMargin = dp(20);
        switchParams.bottomMargin = dp(24);
        root.addView(blockingSwitch, switchParams);
        blockingSwitch.setOnCheckedChangeListener((button, checked) -> {
            if (changingSwitch) return;
            if (checked) requestStart();
            else {
                DNSFilterService.stop(true);
                updateStatus();
            }
        });

        addButton(root, R.string.setup_checklist, v -> startActivity(new Intent(this, SetupChecklistActivity.class)));
        addButton(root, "X-ray: where apps talk", v -> startActivity(new Intent(this, XRayActivity.class)));
        addButton(root, R.string.doctor_button, v -> startActivity(new Intent(this, DoctorActivity.class)));
        addButton(root, R.string.apps_bypass, v -> openAdvanced("bypass"));
        addButton(root, R.string.blocked_log, v -> openAdvanced("log"));
        addButton(root, R.string.advanced_settings, v -> startActivity(new Intent(this, DNSProxyActivity.class)));
        TextView credit = new TextView(this);
        credit.setText(R.string.credit);
        credit.setTextSize(12);
        credit.setGravity(Gravity.CENTER);
        LinearLayout.LayoutParams creditParams = matchWrap();
        creditParams.topMargin = dp(22);
        root.addView(credit, creditParams);
        setContentView(scroll);
        updateStatus();
        if ("adshield.START_BLOCKING".equals(getIntent().getAction())) requestStart();
    }

    private void openAdvanced(String section) {
        Intent intent = new Intent(this, DNSProxyActivity.class);
        intent.putExtra("OPEN_SECTION", section);
        startActivity(intent);
    }

    private void requestStart() {
        if (Build.VERSION.SDK_INT >= 33 && checkSelfPermission(android.Manifest.permission.POST_NOTIFICATIONS)
                != PackageManager.PERMISSION_GRANTED) {
            startAfterNotificationPermission = true;
            requestPermissions(new String[]{android.Manifest.permission.POST_NOTIFICATIONS}, REQUEST_NOTIFICATIONS);
            return;
        }
        startWithVpnConsent();
    }

    private void startWithVpnConsent() {
        try {
            boolean proxyOnly = Boolean.parseBoolean(DNSFilterActivityConfig.get("dnsProxyOnAndroid", "false"));
            boolean vpnWithProxy = Boolean.parseBoolean(DNSFilterActivityConfig.get("vpnInAdditionToProxyMode", "false"));
            Intent consent = (!proxyOnly || vpnWithProxy) ? VpnService.prepare(this) : null;
            if (consent != null) startActivityForResult(consent, REQUEST_VPN);
            else startServiceNow();
        } catch (Exception e) {
            updateStatus();
            Toast.makeText(this, R.string.settings_unavailable, Toast.LENGTH_LONG).show();
        }
    }

    private void startServiceNow() {
        Intent service = new Intent(this, DNSFilterService.class);
        if (Build.VERSION.SDK_INT >= 26) startForegroundService(service);
        else startService(service);
        updateStatus();
        blockingSwitch.postDelayed(this::updateStatus, 500);
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode == REQUEST_VPN && resultCode == Activity.RESULT_OK) startServiceNow();
        else updateStatus();
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, String[] permissions, int[] results) {
        super.onRequestPermissionsResult(requestCode, permissions, results);
        if (requestCode == REQUEST_NOTIFICATIONS && startAfterNotificationPermission) {
            startAfterNotificationPermission = false;
            if (results.length > 0 && results[0] == PackageManager.PERMISSION_GRANTED) startWithVpnConsent();
            else updateStatus();
        }
    }

    private void updateStatus() {
        boolean running = DNSFilterService.SERVICE != null;
        if (statusText != null) statusText.setText(running ? R.string.main_status_on : R.string.main_status_off);
        if (blockingSwitch != null && blockingSwitch.isChecked() != running) {
            changingSwitch = true;
            blockingSwitch.setChecked(running);
            changingSwitch = false;
        }
    }

    private void addButton(LinearLayout root, int label, View.OnClickListener listener) {
        Button button = new Button(this);
        button.setText(label);
        root.addView(button, matchWrap());
        button.setOnClickListener(listener);
    }

    private LinearLayout.LayoutParams matchWrap() {
        return new LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT);
    }

    private int dp(int value) { return (int) (value * getResources().getDisplayMetrics().density + 0.5f); }

    /** Reads the app configuration without changing saved user settings. */
    private static final class DNSFilterActivityConfig {
        static String get(String key, String fallback) {
            try {
                return DNSFilterService.DNSFILTER.getConfig().getProperty(key, fallback);
            } catch (Exception e) {
                return fallback;
            }
        }
    }
}
