package com.example.miniproject4;

import android.content.SharedPreferences;
import android.os.Bundle;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

public class HistoryActivity extends AppCompatActivity {
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_history);

        TextView historyView = findViewById(R.id.history_text);
        SharedPreferences prefs = getSharedPreferences("history", MODE_PRIVATE);
        String events = prefs.getString("temp_history", "");

        StringBuilder display = new StringBuilder();
        if (!events.isEmpty()) {
            String[] entries = events.split(",");
            SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault());
            for (String e : entries) {
                String[] parts = e.split(":");
                long timestamp = Long.parseLong(parts[0]);
                double temp = Double.parseDouble(parts[1]);
                String dateStr = sdf.format(new Date(timestamp));
                display.append(dateStr).append(" - Temperature: ").append(temp).append("°C\n");
            }
        } else {
            display.append("No high temperature events recorded.");
        }
        historyView.setText(display.toString());
    }
}
