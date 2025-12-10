package com.example.liftlog;

import androidx.appcompat.app.AppCompatActivity;

import android.content.SharedPreferences;
import android.os.Bundle;
import android.text.TextUtils;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

public class LogWorkoutActivity extends AppCompatActivity {

    private EditText edtExercise, edtSets, edtReps, edtWeight;
    private Button btnSaveWorkout;

    private SharedPreferences prefs;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_log_workout);

        edtExercise = findViewById(R.id.edtExercise);
        edtSets = findViewById(R.id.edtSets);
        edtReps = findViewById(R.id.edtReps);
        edtWeight = findViewById(R.id.edtWeight);
        btnSaveWorkout = findViewById(R.id.btnSaveWorkout);

        prefs = getSharedPreferences(MainActivity.PREFS_NAME, MODE_PRIVATE);

        btnSaveWorkout.setOnClickListener(v -> saveWorkout());
    }

    private void saveWorkout() {
        String exercise = edtExercise.getText().toString().trim();
        String sets = edtSets.getText().toString().trim();
        String reps = edtReps.getText().toString().trim();
        String weight = edtWeight.getText().toString().trim();

        if (TextUtils.isEmpty(exercise)) {
            edtExercise.setError(getString(R.string.error_exercise_required));
            return;
        }
        if (TextUtils.isEmpty(sets)) {
            edtSets.setError(getString(R.string.error_sets_required));
            return;
        }
        if (TextUtils.isEmpty(reps)) {
            edtReps.setError(getString(R.string.error_reps_required));
            return;
        }
        if (TextUtils.isEmpty(weight)) {
            edtWeight.setError(getString(R.string.error_weight_required));
            return;
        }

        String unitLabel = prefs.getString(MainActivity.KEY_UNIT, "Pounds (lb)");

        String date = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
                .format(new Date());

        String entry = date + " – " + exercise + " " + sets + "x" + reps + " @ " + weight + " " + unitLabel;

        String history = prefs.getString(MainActivity.KEY_WORKOUT_HISTORY, "");
        if (history.isEmpty()) {
            history = entry;
        } else {
            history = history + "§" + entry;
        }

        prefs.edit().putString(MainActivity.KEY_WORKOUT_HISTORY, history).apply();

        Toast.makeText(this, getString(R.string.toast_workout_saved), Toast.LENGTH_SHORT).show();
        finish();
    }
}
