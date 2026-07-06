package com.example.fitnesshealthtracker;

import android.content.Context;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.TextView;
import android.widget.Toast;

import androidx.fragment.app.Fragment;

public class DailyExerciseFragment extends Fragment {

    public DailyExerciseFragment() {
    }

    @Override
    public View onCreateView(LayoutInflater inflater,
                             ViewGroup container,
                             Bundle savedInstanceState) {

        View view = inflater.inflate(R.layout.fragment_daily_exercise, container, false);

        TextView tvBackExercise = view.findViewById(R.id.tvBackExercise);

        CheckBox cbStretching = view.findViewById(R.id.cbStretching);
        CheckBox cbPushups = view.findViewById(R.id.cbPushups);
        CheckBox cbSquats = view.findViewById(R.id.cbSquats);
        CheckBox cbPlank = view.findViewById(R.id.cbPlank);
        CheckBox cbJumpingJacks = view.findViewById(R.id.cbJumpingJacks);
        CheckBox cbWalking = view.findViewById(R.id.cbWalking);
        CheckBox cbYoga = view.findViewById(R.id.cbYoga);

        Button btnSaveExercise = view.findViewById(R.id.btnSaveExercise);

        SharedPreferences prefs =
                requireActivity().getSharedPreferences("exercisePrefs", Context.MODE_PRIVATE);

        cbStretching.setChecked(prefs.getBoolean("stretching", false));
        cbPushups.setChecked(prefs.getBoolean("pushups", false));
        cbSquats.setChecked(prefs.getBoolean("squats", false));
        cbPlank.setChecked(prefs.getBoolean("plank", false));
        cbJumpingJacks.setChecked(prefs.getBoolean("jumping", false));
        cbWalking.setChecked(prefs.getBoolean("walking", false));
        cbYoga.setChecked(prefs.getBoolean("yoga", false));

        tvBackExercise.setOnClickListener(v ->
                requireActivity().getSupportFragmentManager().popBackStack()
        );

        btnSaveExercise.setOnClickListener(v -> {
            prefs.edit()
                    .putBoolean("stretching", cbStretching.isChecked())
                    .putBoolean("pushups", cbPushups.isChecked())
                    .putBoolean("squats", cbSquats.isChecked())
                    .putBoolean("plank", cbPlank.isChecked())
                    .putBoolean("jumping", cbJumpingJacks.isChecked())
                    .putBoolean("walking", cbWalking.isChecked())
                    .putBoolean("yoga", cbYoga.isChecked())
                    .apply();

            Toast.makeText(requireContext(),
                    "Daily exercises saved",
                    Toast.LENGTH_SHORT).show();
        });

        return view;
    }
}