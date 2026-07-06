package com.example.fitnesshealthtracker;

import android.Manifest;
import android.app.AlarmManager;
import android.app.PendingIntent;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.pm.PackageManager;
import android.os.Build;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.EditText;
import android.widget.RadioGroup;
import android.widget.Switch;
import android.widget.TextView;
import android.widget.Toast;

import androidx.core.app.ActivityCompat;
import androidx.fragment.app.Fragment;

public class WaterReminderFragment extends Fragment {

    private SharedPreferences reminderPrefs;
    private RadioGroup radioReminderInterval;
    private Switch switchWaterReminder;

    public WaterReminderFragment() {
    }

    @Override
    public View onCreateView(LayoutInflater inflater,
                             ViewGroup container,
                             Bundle savedInstanceState) {

        View view = inflater.inflate(R.layout.fragment_water_reminder, container, false);

        TextView tvBackReminder = view.findViewById(R.id.tvBackReminder);
        EditText etWaterGoal = view.findViewById(R.id.etWaterGoal);
        Button btnSaveWaterGoal = view.findViewById(R.id.btnSaveWaterGoal);
        radioReminderInterval = view.findViewById(R.id.radioReminderInterval);
        switchWaterReminder = view.findViewById(R.id.switchWaterReminder);

        SharedPreferences waterPrefs =
                requireActivity().getSharedPreferences("waterPrefs", Context.MODE_PRIVATE);

        reminderPrefs =
                requireActivity().getSharedPreferences("reminderPrefs", Context.MODE_PRIVATE);

        float savedGoal = waterPrefs.getFloat("waterGoal", 3.0f);
        etWaterGoal.setText(String.valueOf(savedGoal));

        int savedReminderId = reminderPrefs.getInt("reminderId", R.id.rb1Hour);
        boolean reminderEnabled = reminderPrefs.getBoolean("reminderEnabled", false);

        radioReminderInterval.check(savedReminderId);
        switchWaterReminder.setChecked(reminderEnabled);

        tvBackReminder.setOnClickListener(v ->
                requireActivity().getSupportFragmentManager().popBackStack()
        );

        btnSaveWaterGoal.setOnClickListener(v -> {
            String goalText = etWaterGoal.getText().toString().trim();

            if (goalText.isEmpty()) {
                Toast.makeText(requireContext(),
                        "Enter water goal",
                        Toast.LENGTH_SHORT).show();
                return;
            }

            float goal = Float.parseFloat(goalText);

            if (goal <= 0) {
                Toast.makeText(requireContext(),
                        "Water goal must be greater than 0",
                        Toast.LENGTH_SHORT).show();
                return;
            }

            waterPrefs.edit()
                    .putFloat("waterGoal", goal)
                    .apply();

            Toast.makeText(requireContext(),
                    "Water goal saved",
                    Toast.LENGTH_SHORT).show();
        });

        radioReminderInterval.setOnCheckedChangeListener((group, checkedId) -> {
            reminderPrefs.edit()
                    .putInt("reminderId", checkedId)
                    .apply();

            if (switchWaterReminder.isChecked()) {
                scheduleReminder(getIntervalMillis(checkedId));
                Toast.makeText(requireContext(),
                        "Reminder interval updated",
                        Toast.LENGTH_SHORT).show();
            }
        });

        switchWaterReminder.setOnCheckedChangeListener((buttonView, isChecked) -> {

            reminderPrefs.edit()
                    .putBoolean("reminderEnabled", isChecked)
                    .apply();

            if (isChecked) {
                if (!hasNotificationPermission()) {
                    switchWaterReminder.setChecked(false);
                    requestNotificationPermission();
                    return;
                }

                int selectedId = radioReminderInterval.getCheckedRadioButtonId();
                scheduleReminder(getIntervalMillis(selectedId));

                Toast.makeText(requireContext(),
                        "Water reminder enabled",
                        Toast.LENGTH_SHORT).show();

            } else {
                cancelReminder();

                Toast.makeText(requireContext(),
                        "Water reminder disabled",
                        Toast.LENGTH_SHORT).show();
            }
        });

        return view;
    }

    private boolean hasNotificationPermission() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            return ActivityCompat.checkSelfPermission(
                    requireContext(),
                    Manifest.permission.POST_NOTIFICATIONS
            ) == PackageManager.PERMISSION_GRANTED;
        }
        return true;
    }

    private void requestNotificationPermission() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            requestPermissions(
                    new String[]{Manifest.permission.POST_NOTIFICATIONS},
                    101
            );
        }
    }

    private long getIntervalMillis(int selectedId) {
        if (selectedId == R.id.rb30Min) {
            return 30 * 60 * 1000L;
        } else if (selectedId == R.id.rb2Hours) {
            return 2 * 60 * 60 * 1000L;
        } else if (selectedId == R.id.rb3Hours) {
            return 3 * 60 * 60 * 1000L;
        } else {
            return 60 * 60 * 1000L;
        }
    }

    private void scheduleReminder(long intervalMillis) {

        cancelReminder();

        AlarmManager alarmManager =
                (AlarmManager) requireContext().getSystemService(Context.ALARM_SERVICE);

        Intent intent = new Intent(requireContext(), WaterReminderReceiver.class);

        PendingIntent pendingIntent = PendingIntent.getBroadcast(
                requireContext(),
                100,
                intent,
                PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE
        );

        long startTime = System.currentTimeMillis() + intervalMillis;

        if (alarmManager != null) {
            alarmManager.setRepeating(
                    AlarmManager.RTC_WAKEUP,
                    startTime,
                    intervalMillis,
                    pendingIntent
            );
        }
    }

    private void cancelReminder() {

        AlarmManager alarmManager =
                (AlarmManager) requireContext().getSystemService(Context.ALARM_SERVICE);

        Intent intent = new Intent(requireContext(), WaterReminderReceiver.class);

        PendingIntent pendingIntent = PendingIntent.getBroadcast(
                requireContext(),
                100,
                intent,
                PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE
        );

        if (alarmManager != null) {
            alarmManager.cancel(pendingIntent);
        }
    }
}