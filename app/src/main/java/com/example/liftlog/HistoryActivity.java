package com.example.liftlog;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;

import android.content.SharedPreferences;
import android.os.Bundle;
import android.widget.ArrayAdapter;
import android.widget.LinearLayout;
import android.widget.ListView;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

public class HistoryActivity extends AppCompatActivity {

    private LinearLayout rootLayoutHistory;
    private ListView listHistory;
    private SharedPreferences prefs;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_history);

        rootLayoutHistory = findViewById(R.id.rootLayoutHistory);
        listHistory = findViewById(R.id.listHistory);

        prefs = getSharedPreferences(MainActivity.PREFS_NAME, MODE_PRIVATE);

        String theme = prefs.getString(MainActivity.KEY_THEME, "");
        applyTheme(theme);

        loadHistory();
    }

    private void loadHistory() {
        String history = prefs.getString(MainActivity.KEY_WORKOUT_HISTORY, "");
        List<String> items = new ArrayList<>();

        if (!history.isEmpty()) {
            items.addAll(Arrays.asList(history.split("§")));
        } else {
            items.add("No workouts logged yet.");
        }

        ArrayAdapter<String> adapter = new ArrayAdapter<>(
                this,
                android.R.layout.simple_list_item_1,
                items
        );
        listHistory.setAdapter(adapter);
    }

    private void applyTheme(String theme) {
        int colorRes;
        if ("Blue".equalsIgnoreCase(theme)) {
            colorRes = R.color.theme_blue;
        } else if ("Green".equalsIgnoreCase(theme)) {
            colorRes = R.color.theme_green;
        } else if ("Orange".equalsIgnoreCase(theme)) {
            colorRes = R.color.theme_orange;
        } else {
            colorRes = android.R.color.white;
        }
        rootLayoutHistory.setBackgroundColor(ContextCompat.getColor(this, colorRes));
    }
}
