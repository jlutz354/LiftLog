package com.example.liftlog;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;
import androidx.core.app.NotificationChannelCompat;
import androidx.core.app.NotificationCompat;
import androidx.core.app.NotificationManagerCompat;
import androidx.core.content.ContextCompat;

import android.Manifest;
import android.content.SharedPreferences;
import android.content.pm.PackageManager;
import android.os.Build;
import android.os.Bundle;
import android.text.TextUtils;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.Spinner;
import android.widget.Toast;

public class ProfileActivity extends AppCompatActivity {

    private static final String CHANNEL_ID = "liftlog_channel";
    private static final int REQUEST_NOTIFICATION_PERMISSION = 1001;

    private LinearLayout rootLayoutProfile;
    private EditText edtName;
    private Spinner spinnerUnits, spinnerTheme;
    private Button btnSaveProfile, btnTestNotification;

    private SharedPreferences prefs;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_profile);

        rootLayoutProfile = findViewById(R.id.rootLayoutProfile);
        edtName = findViewById(R.id.edtName);
        spinnerUnits = findViewById(R.id.spinnerUnits);
        spinnerTheme = findViewById(R.id.spinnerTheme);
        btnSaveProfile = findViewById(R.id.btnSaveProfile);
        btnTestNotification = findViewById(R.id.btnTestNotification);

        prefs = getSharedPreferences(MainActivity.PREFS_NAME, MODE_PRIVATE);

        setupSpinners();
        loadProfile();
        createNotificationChannel();

        btnSaveProfile.setOnClickListener(v -> saveProfile());
        btnTestNotification.setOnClickListener(v -> sendTestNotification());
    }

    private void setupSpinners() {
        ArrayAdapter<CharSequence> unitsAdapter = ArrayAdapter.createFromResource(
                this,
                R.array.unit_options,
                android.R.layout.simple_spinner_item
        );
        unitsAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerUnits.setAdapter(unitsAdapter);

        ArrayAdapter<CharSequence> themeAdapter = ArrayAdapter.createFromResource(
                this,
                R.array.theme_options,
                android.R.layout.simple_spinner_item
        );
        themeAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerTheme.setAdapter(themeAdapter);
    }

    private void loadProfile() {
        String name = prefs.getString(MainActivity.KEY_NAME, "");
        String unit = prefs.getString(MainActivity.KEY_UNIT, "Pounds (lb)");
        String theme = prefs.getString(MainActivity.KEY_THEME, "Blue");

        if (!name.isEmpty()) {
            edtName.setText(name);
        }

        for (int i = 0; i < spinnerUnits.getCount(); i++) {
            if (spinnerUnits.getItemAtPosition(i).toString().equals(unit)) {
                spinnerUnits.setSelection(i);
                break;
            }
        }

        for (int i = 0; i < spinnerTheme.getCount(); i++) {
            if (spinnerTheme.getItemAtPosition(i).toString().equals(theme)) {
                spinnerTheme.setSelection(i);
                break;
            }
        }

        applyTheme(theme);
    }

    private void saveProfile() {
        String name = edtName.getText().toString().trim();
        String unit = spinnerUnits.getSelectedItem().toString();
        String theme = spinnerTheme.getSelectedItem().toString();

        if (TextUtils.isEmpty(name)) {
            edtName.setError(getString(R.string.error_name_required));
            return;
        }

        prefs.edit()
                .putString(MainActivity.KEY_NAME, name)
                .putString(MainActivity.KEY_UNIT, unit)
                .putString(MainActivity.KEY_THEME, theme)
                .apply();

        applyTheme(theme);

        Toast.makeText(this, getString(R.string.toast_profile_saved), Toast.LENGTH_SHORT).show();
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
        rootLayoutProfile.setBackgroundColor(ContextCompat.getColor(this, colorRes));
    }

    private void createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            NotificationChannelCompat channel = new NotificationChannelCompat.Builder(
                    CHANNEL_ID,
                    NotificationManagerCompat.IMPORTANCE_DEFAULT
            )
                    .setName("LiftLog Reminders")
                    .setDescription("Reminders to train and log workouts")
                    .build();

            NotificationManagerCompat manager = NotificationManagerCompat.from(this);
            manager.createNotificationChannel(channel);
        }
    }

    private void sendTestNotification() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            if (ActivityCompat.checkSelfPermission(this, Manifest.permission.POST_NOTIFICATIONS)
                    != PackageManager.PERMISSION_GRANTED) {
                ActivityCompat.requestPermissions(
                        this,
                        new String[]{Manifest.permission.POST_NOTIFICATIONS},
                        REQUEST_NOTIFICATION_PERMISSION
                );
                return;
            }
        }

        String title = getString(R.string.notification_title);
        String text = getString(R.string.notification_text);

        NotificationCompat.Builder builder = new NotificationCompat.Builder(this, CHANNEL_ID)
                .setSmallIcon(android.R.drawable.ic_dialog_info)
                .setContentTitle(title)
                .setContentText(text)
                .setPriority(NotificationCompat.PRIORITY_DEFAULT);

        NotificationManagerCompat manager = NotificationManagerCompat.from(this);
        manager.notify(1, builder.build());
    }

    @Override
    public void onRequestPermissionsResult(
            int requestCode,
            String[] permissions,
            int[] grantResults
    ) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        if (requestCode == REQUEST_NOTIFICATION_PERMISSION) {
            // If granted, try sending again
            sendTestNotification();
        }
    }
}
