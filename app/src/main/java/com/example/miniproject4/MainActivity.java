package com.example.miniproject4;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.content.SharedPreferences;
import android.os.BatteryManager;
import android.os.Bundle;
import android.view.Menu;
import android.view.MenuInflater;
import android.view.MenuItem;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;

public class MainActivity extends AppCompatActivity {

    private TextView batteryPercentage, batteryTemperature, voltage, timeRemaining, chargingStatus, chargingSource, batteryTechnology;
    private Button batteryUsageButton;
    private boolean notificationsOn = true;

    // ---- Temperature history feature ----
    private static final double HIGH_TEMP_THRESHOLD = 45.0; // degrees Celsius

    // BroadcastReceiver for battery info
    private BroadcastReceiver batteryInfoReceiver = new BroadcastReceiver() {
        @Override
        public void onReceive(Context context, Intent intent) {
            int status = intent.getIntExtra(BatteryManager.EXTRA_STATUS, -1);
            int level = intent.getIntExtra(BatteryManager.EXTRA_LEVEL, -1);
            int temperature = intent.getIntExtra(BatteryManager.EXTRA_TEMPERATURE, -1); // tenths of a degree Celsius
            int voltageValue = intent.getIntExtra(BatteryManager.EXTRA_VOLTAGE, -1);
            String tech = intent.getStringExtra(BatteryManager.EXTRA_TECHNOLOGY);
            int chargePlug = intent.getIntExtra(BatteryManager.EXTRA_PLUGGED, -1);

            // Charging status
            chargingStatus.setText(getChargingStatusString(status));
            batteryPercentage.setText(level != -1 ? level + "%" : "N/A");

            double tempC = temperature / 10.0;
            batteryTemperature.setText(temperature != -1
                    ? String.format("%.1f°C", tempC)
                    : "N/A");

            voltage.setText(voltageValue != -1
                    ? voltageValue + " mV"
                    : "N/A");
            batteryTechnology.setText(tech != null && !tech.isEmpty()
                    ? tech
                    : "N/A");
            chargingSource.setText(getChargingSourceString(chargePlug));

            // Estimate time remaining (stubbed)
            timeRemaining.setText("-"); // You can put your previous estimation logic here

            // ---- Store high temperature event ----
            if (tempC > HIGH_TEMP_THRESHOLD) {
                saveHighTemperatureEvent(tempC);
            }
        }
    };

    // Save a high temperature event in SharedPreferences (timestamp + temperature)
    private void saveHighTemperatureEvent(double tempC) {
        SharedPreferences prefs = getSharedPreferences("history", MODE_PRIVATE);
        String old = prefs.getString("temp_history", "");
        String entry = System.currentTimeMillis() + ":" + tempC;
        String updated = old.isEmpty() ? entry : old + "," + entry;
        prefs.edit().putString("temp_history", updated).apply();
    }

    private void saveNotificationsState(boolean enabled) {
        getSharedPreferences("settings", MODE_PRIVATE)
                .edit()
                .putBoolean("notif_on", enabled)
                .apply();
    }

    private boolean loadNotificationsState() {
        return getSharedPreferences("settings", MODE_PRIVATE)
                .getBoolean("notif_on", true);
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main_working); // Match to your actual layout file

        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);

        chargingStatus = findViewById(R.id.chargingStatus);
        batteryPercentage = findViewById(R.id.batteryPercentage);
        batteryTemperature = findViewById(R.id.batteryTemperature);
        chargingSource = findViewById(R.id.chargingSource);
        batteryTechnology = findViewById(R.id.batteryTechnology);
        voltage = findViewById(R.id.voltage);
        timeRemaining = findViewById(R.id.timeRemaining);
        batteryUsageButton = findViewById(R.id.batteryUsageButton);

        registerReceiver(batteryInfoReceiver, new IntentFilter(Intent.ACTION_BATTERY_CHANGED));

        if (batteryUsageButton != null) {
            batteryUsageButton.setOnClickListener(v -> {
                try {
                    Intent intent = new Intent(MainActivity.this, BatteryUsageActivity.class);
                    startActivity(intent);
                } catch (Exception e) {
                    Toast.makeText(MainActivity.this, "BatteryUsageActivity not found", Toast.LENGTH_SHORT).show();
                }
            });
        }
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        unregisterReceiver(batteryInfoReceiver);
    }

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        MenuInflater inflater = getMenuInflater();
        inflater.inflate(R.menu.main_menu, menu);
        MenuItem notifItem = menu.findItem(R.id.action_notifications);
        notifItem.setChecked(loadNotificationsState());
        return true;
    }

    @Override
    public boolean onOptionsItemSelected(@NonNull MenuItem item) {
        int itemId = item.getItemId();
        if (itemId == R.id.action_history) {
            startActivity(new Intent(this, HistoryActivity.class));
            return true;
        } else if (itemId == R.id.action_settings) {
            startActivity(new Intent(this, SettingsActivity.class));
            return true;
        } else if (itemId == R.id.action_notifications) {
            notificationsOn = !item.isChecked();
            item.setChecked(notificationsOn);
            saveNotificationsState(notificationsOn);

            Toast.makeText(this,
                    notificationsOn ? "Notifications ON" : "Notifications OFF",
                    Toast.LENGTH_SHORT).show();
            return true;
        } else if (itemId == R.id.action_about) {
            Toast.makeText(this, "Battery Monitor by YOUR NAME", Toast.LENGTH_LONG).show();
            return true;
        }
        return super.onOptionsItemSelected(item);
    }

    private String getChargingStatusString(int status) {
        switch (status) {
            case BatteryManager.BATTERY_STATUS_CHARGING:
                return "Charging";
            case BatteryManager.BATTERY_STATUS_DISCHARGING:
                return "Discharging";
            case BatteryManager.BATTERY_STATUS_FULL:
                return "Full";
            case BatteryManager.BATTERY_STATUS_NOT_CHARGING:
                return "Not Charging";
            case BatteryManager.BATTERY_STATUS_UNKNOWN:
            default:
                return "Unknown";
        }
    }

    private String getChargingSourceString(int plugType) {
        switch (plugType) {
            case BatteryManager.BATTERY_PLUGGED_USB:
                return "USB";
            case BatteryManager.BATTERY_PLUGGED_AC:
                return "AC Adapter";
            case BatteryManager.BATTERY_PLUGGED_WIRELESS:
                return "Wireless";
            case 0:
                return "Not Plugged In";
            default:
                return "Unknown";
        }
    }
}
