/*
 * Ad Shield - based on personalDNSfilter by Ingo Zenz.
 * This program is licensed under the GNU General Public License version 2.
 */
package dnsfilter.android;

import android.app.Activity;
import android.content.Intent;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.provider.Settings;
import android.view.Gravity;
import android.view.View;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;

/** One-time Android settings checklist. */
public class SetupChecklistActivity extends Activity {
    @Override
    protected void onCreate(Bundle state) {
        super.onCreate(state);
        ScrollView scroll = new ScrollView(this);
        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        int pad = dp(20);
        root.setPadding(pad, pad, pad, pad);
        scroll.addView(root);
        TextView title = new TextView(this);
        title.setText(R.string.setup_checklist);
        title.setTextSize(26);
        title.setGravity(Gravity.CENTER);
        root.addView(title);
        addStep(root, R.string.setup_vpn_title, R.string.setup_vpn_text, R.string.setup_on, v -> {
            Intent intent = new Intent(this, AdShieldActivity.class);
            intent.setAction("adshield.START_BLOCKING");
            startActivity(intent);
            finish();
        });
        addStep(root, R.string.setup_always_title, R.string.setup_always_text, R.string.setup_open_vpn,
                v -> openSettings(new Intent(Settings.ACTION_VPN_SETTINGS)));
        addStep(root, R.string.setup_battery_title, R.string.setup_battery_text, R.string.setup_open_battery,
                v -> openBatterySettings());
        setContentView(scroll);
    }

    private void addStep(LinearLayout root, int heading, int explanation, int buttonText, View.OnClickListener action) {
        TextView title = new TextView(this);
        title.setText(heading);
        title.setTextSize(20);
        LinearLayout.LayoutParams titleParams = wrap();
        titleParams.topMargin = dp(26);
        root.addView(title, titleParams);
        TextView text = new TextView(this);
        text.setText(explanation);
        text.setTextSize(16);
        root.addView(text, wrap());
        Button button = new Button(this);
        button.setText(buttonText);
        root.addView(button, wrap());
        button.setOnClickListener(action);
    }

    private void openBatterySettings() {
        if (Build.VERSION.SDK_INT >= 23) {
            try {
                Intent request = new Intent(Settings.ACTION_REQUEST_IGNORE_BATTERY_OPTIMIZATIONS,
                        Uri.parse("package:" + getPackageName()));
                startActivity(request);
                return;
            } catch (Exception ignored) { }
        }
        openSettings(new Intent(Settings.ACTION_IGNORE_BATTERY_OPTIMIZATION_SETTINGS));
    }

    private void openSettings(Intent intent) {
        try {
            startActivity(intent);
        } catch (Exception e) {
            Toast.makeText(this, R.string.settings_unavailable, Toast.LENGTH_LONG).show();
        }
    }

    private LinearLayout.LayoutParams wrap() {
        return new LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT);
    }
    private int dp(int value) { return (int) (value * getResources().getDisplayMetrics().density + 0.5f); }
}
