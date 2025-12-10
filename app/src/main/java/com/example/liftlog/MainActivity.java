package com.example.liftlog;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;

public class MainActivity extends AppCompatActivity {

    public static final String PREFS_NAME = "LiftLogPrefs";
    public static final String KEY_NAME = "userName";
    public static final String KEY_UNIT = "unit";
    public static final String KEY_THEME = "theme";
    public static final String KEY_WORKOUT_HISTORY = "workoutHistory";

    private LinearLayout rootLayoutMain;
    private TextView txtGreeting, txtLastWorkout;
    private Button btnLogWorkout, btnHistory, btnProfile;

    private SharedPreferences prefs;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        rootLayoutMain = findViewById(R.id.rootLayoutMain);
        txtGreeting = findViewById(R.id.txtGreeting);
        txtLastWorkout = findViewById(R.id.txtLastWorkout);
        btnLogWorkout = findViewById(R.id.btnLogWorkout);
        btnHistory = findViewById(R.id.btnHistory);
        btnProfile = findViewById(R.id.btnProfile);

        prefs = getSharedPreferences(PREFS_NAME, MODE_PRIVATE);

        btnLogWorkout.setOnClickListener(v ->
                startActivity(new Intent(MainActivity.this, LogWorkoutActivity.class)));

        btnHistory.setOnClickListener(v ->
                startActivity(new Intent(MainActivity.this, HistoryActivity.class)));

        btnProfile.setOnClickListener(v ->
                startActivity(new Intent(MainActivity.this, ProfileActivity.class)));
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadProfile();
        loadLastWorkout();
    }

    private void loadProfile() {
        String name = prefs.getString(KEY_NAME, "");
        String theme = prefs.getString(KEY_THEME, "");

        if (!name.isEmpty()) {
            txtGreeting.setText(getString(R.string.welcome_format, name));
        } else {
            txtGreeting.setText(getString(R.string.welcome_default));
        }

        applyTheme(theme);
    }

    private void loadLastWorkout() {
        String history = prefs.getString(KEY_WORKOUT_HISTORY, "");
        if (history.isEmpty()) {
            txtLastWorkout.setText(getString(R.string.last_workout_default));
        } else {
            // history stored as "entry1§entry2§entry3"
            String[] entries = history.split("§");
            String last = entries[entries.length - 1];
            txtLastWorkout.setText("Last workout: " + last);
        }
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
        rootLayoutMain.setBackgroundColor(ContextCompat.getColor(this, colorRes));
    }
}
