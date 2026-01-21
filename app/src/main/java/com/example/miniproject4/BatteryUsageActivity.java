package com.example.miniproject4;

import android.app.AppOpsManager;
import android.app.usage.UsageStats;
import android.app.usage.UsageStatsManager;
import android.content.Context;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.graphics.Color;
import android.os.Bundle;
import android.provider.Settings;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import com.github.mikephil.charting.charts.BarChart;
import com.github.mikephil.charting.components.XAxis;
import com.github.mikephil.charting.data.BarData;
import com.github.mikephil.charting.data.BarDataSet;
import com.github.mikephil.charting.data.BarEntry;
import com.github.mikephil.charting.formatter.IndexAxisValueFormatter;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.concurrent.TimeUnit;

public class BatteryUsageActivity extends AppCompatActivity {

    private BarChart barChart;
    private TextView permissionText;
    private Button grantPermissionButton;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_battery_usage);

        barChart = findViewById(R.id.barChart);
        permissionText = findViewById(R.id.permissionText);
        grantPermissionButton = findViewById(R.id.grantPermissionButton);

        if (!hasUsageStatsPermission()) {
            showPermissionUI();
        } else {
            loadUsageStats();
        }
    }

    private boolean hasUsageStatsPermission() {
        AppOpsManager appOps = (AppOpsManager) getSystemService(Context.APP_OPS_SERVICE);
        int mode = appOps.checkOpNoThrow(AppOpsManager.OPSTR_GET_USAGE_STATS, android.os.Process.myUid(), getPackageName());
        return mode == AppOpsManager.MODE_ALLOWED;
    }

    private void showPermissionUI() {
        barChart.setVisibility(View.GONE);
        permissionText.setVisibility(View.VISIBLE);
        grantPermissionButton.setVisibility(View.VISIBLE);
        grantPermissionButton.setOnClickListener(v -> {
            Intent intent = new Intent(Settings.ACTION_USAGE_ACCESS_SETTINGS);
            startActivity(intent);
        });
    }

    @Override
    protected void onResume() {
        super.onResume();
        // When returning from settings, check permission again
        if (hasUsageStatsPermission()) {
            barChart.setVisibility(View.VISIBLE);
            permissionText.setVisibility(View.GONE);
            grantPermissionButton.setVisibility(View.GONE);
            loadUsageStats();
        } else {
            showPermissionUI();
        }
    }

    private void loadUsageStats() {
        UsageStatsManager usageStatsManager = (UsageStatsManager) getSystemService(Context.USAGE_STATS_SERVICE);
        long endTime = System.currentTimeMillis();
        long startTime = endTime - TimeUnit.DAYS.toMillis(1); // Last 24 hours

        List<UsageStats> stats = usageStatsManager.queryUsageStats(UsageStatsManager.INTERVAL_DAILY, startTime, endTime);
        if (stats == null || stats.isEmpty()) {
            return;
        }

        // Sort by usage time
        Collections.sort(stats, (a, b) -> Long.compare(b.getTotalTimeInForeground(), a.getTotalTimeInForeground()));

        ArrayList<BarEntry> entries = new ArrayList<>();
        ArrayList<String> labels = new ArrayList<>();
        int count = 0;
        for (UsageStats usageStats : stats) {
            if (usageStats.getTotalTimeInForeground() > 0) {
                if (count >= 10) break; // Limit to top 10

                entries.add(new BarEntry(count, usageStats.getTotalTimeInForeground() / (1000f * 60))); // Time in minutes
                labels.add(getAppName(usageStats.getPackageName()));
                count++;
            }
        }

        BarDataSet dataSet = new BarDataSet(entries, "App Usage (minutes in last 24h)");
        dataSet.setColor(Color.parseColor("#4285F4"));

        BarData barData = new BarData(dataSet);
        barChart.setData(barData);

        // Customize X-axis
        XAxis xAxis = barChart.getXAxis();
        xAxis.setValueFormatter(new IndexAxisValueFormatter(labels));
        xAxis.setPosition(XAxis.XAxisPosition.BOTTOM);
        xAxis.setGranularity(1f);
        xAxis.setLabelRotationAngle(-45);

        barChart.getDescription().setEnabled(false);
        barChart.setFitBars(true);
        barChart.animateY(1000);
        barChart.invalidate(); // Refresh the chart
    }

    private String getAppName(String packageName) {
        PackageManager pm = getPackageManager();
        try {
            return pm.getApplicationLabel(pm.getApplicationInfo(packageName, 0)).toString();
        } catch (PackageManager.NameNotFoundException e) {
            return packageName; // Fallback to package name
        }
    }
}
