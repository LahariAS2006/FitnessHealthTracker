package com.example.fitnesshealthtracker;

import android.app.AlertDialog;
import android.content.Context;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatDelegate;
import androidx.fragment.app.Fragment;

public class SettingsFragment extends Fragment {

    public SettingsFragment() {
    }

    @Override
    public View onCreateView(LayoutInflater inflater,
                             ViewGroup container,
                             Bundle savedInstanceState) {

        View view = inflater.inflate(
                R.layout.fragment_settings,
                container,
                false
        );

        TextView tvBackSettings = view.findViewById(R.id.tvBackSettings);
        TextView tvProfile = view.findViewById(R.id.tvProfile);
        TextView tvTheme = view.findViewById(R.id.tvTheme);
        TextView tvWaterReminder = view.findViewById(R.id.tvWaterReminder);
        TextView tvSearchRecords = view.findViewById(R.id.tvSearchRecords);
        TextView tvReports = view.findViewById(R.id.tvReports);
        TextView tvAboutApp = view.findViewById(R.id.tvAboutApp);
        TextView tvResetBmi = view.findViewById(R.id.tvResetBmi);
        TextView tvLogout = view.findViewById(R.id.tvLogout);

        DBHelper dbHelper = new DBHelper(requireContext());

        SharedPreferences themePrefs =
                requireActivity().getSharedPreferences(
                        "themePrefs",
                        Context.MODE_PRIVATE
                );

        boolean isDarkMode =
                themePrefs.getBoolean("darkMode", false);

        if (isDarkMode) {
            tvTheme.setText("☀️  Switch to Light Mode");
        } else {
            tvTheme.setText("🌙  Switch to Dark Mode");
        }

        tvBackSettings.setOnClickListener(v ->
                requireActivity()
                        .getSupportFragmentManager()
                        .popBackStack()
        );

        tvProfile.setOnClickListener(v ->
                requireActivity()
                        .getSupportFragmentManager()
                        .beginTransaction()
                        .replace(R.id.fragment_container, new ProfileFragment())
                        .addToBackStack(null)
                        .commit()
        );

        tvTheme.setOnClickListener(v -> {

            boolean currentMode =
                    themePrefs.getBoolean("darkMode", false);

            if (currentMode) {
                AppCompatDelegate.setDefaultNightMode(
                        AppCompatDelegate.MODE_NIGHT_NO
                );

                themePrefs.edit()
                        .putBoolean("darkMode", false)
                        .apply();

                Toast.makeText(requireContext(),
                        "Light Mode Enabled",
                        Toast.LENGTH_SHORT).show();

            } else {
                AppCompatDelegate.setDefaultNightMode(
                        AppCompatDelegate.MODE_NIGHT_YES
                );

                themePrefs.edit()
                        .putBoolean("darkMode", true)
                        .apply();

                Toast.makeText(requireContext(),
                        "Dark Mode Enabled",
                        Toast.LENGTH_SHORT).show();
            }
        });

        tvWaterReminder.setOnClickListener(v ->
                requireActivity()
                        .getSupportFragmentManager()
                        .beginTransaction()
                        .replace(R.id.fragment_container, new WaterReminderFragment())
                        .addToBackStack(null)
                        .commit()
        );



        tvSearchRecords.setOnClickListener(v ->
                requireActivity()
                        .getSupportFragmentManager()
                        .beginTransaction()
                        .replace(R.id.fragment_container, new SearchFragment())
                        .addToBackStack(null)
                        .commit()
        );

        tvReports.setOnClickListener(v ->
                requireActivity()
                        .getSupportFragmentManager()
                        .beginTransaction()
                        .replace(R.id.fragment_container, new ReportsFragment())
                        .addToBackStack(null)
                        .commit()
        );

        tvAboutApp.setOnClickListener(v ->
                requireActivity()
                        .getSupportFragmentManager()
                        .beginTransaction()
                        .replace(R.id.fragment_container, new AboutFragment())
                        .addToBackStack(null)
                        .commit()
        );

        tvResetBmi.setOnClickListener(v -> {
            new AlertDialog.Builder(requireContext())
                    .setTitle("Reset BMI History")
                    .setMessage("This will delete all BMI records. Continue?")
                    .setPositiveButton("Reset", (dialog, which) -> {
                        boolean deleted = dbHelper.deleteAllBMIRecords();

                        if (deleted) {
                            Toast.makeText(requireContext(),
                                    "BMI history reset",
                                    Toast.LENGTH_SHORT).show();
                        } else {
                            Toast.makeText(requireContext(),
                                    "No BMI records found",
                                    Toast.LENGTH_SHORT).show();
                        }
                    })
                    .setNegativeButton("Cancel", null)
                    .show();
        });

        tvLogout.setOnClickListener(v -> {

            SharedPreferences prefs =
                    requireActivity().getSharedPreferences(
                            "loginPrefs",
                            Context.MODE_PRIVATE
                    );

            prefs.edit().clear().apply();

            Toast.makeText(requireContext(),
                    "Logged out",
                    Toast.LENGTH_SHORT).show();

            requireActivity()
                    .getSupportFragmentManager()
                    .beginTransaction()
                    .replace(R.id.fragment_container, new LoginFragment())
                    .commit();
        });

        return view;
    }
}