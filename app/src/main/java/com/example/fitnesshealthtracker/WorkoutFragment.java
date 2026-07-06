package com.example.fitnesshealthtracker;

import android.os.Bundle;
import android.text.TextUtils;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.EditText;
import android.widget.RadioButton;
import android.widget.RadioGroup;
import android.widget.TextView;
import android.widget.Toast;

import androidx.fragment.app.Fragment;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

public class WorkoutFragment extends Fragment {

    public WorkoutFragment() {
    }

    @Override
    public View onCreateView(LayoutInflater inflater,
                             ViewGroup container,
                             Bundle savedInstanceState) {

        View view = inflater.inflate(R.layout.fragment_workout, container, false);

        TextView tvBackWorkout = view.findViewById(R.id.tvBackWorkout);
        RadioGroup radioWorkout = view.findViewById(R.id.radioWorkout);
        EditText etWorkoutDuration = view.findViewById(R.id.etWorkoutDuration);
        Button btnSaveWorkout = view.findViewById(R.id.btnSaveWorkout);

        DBHelper dbHelper = new DBHelper(requireContext());


        tvBackWorkout.setOnClickListener(v ->
                requireActivity().getSupportFragmentManager().popBackStack()
        );

        btnSaveWorkout.setOnClickListener(v -> {

            int selectedId = radioWorkout.getCheckedRadioButtonId();

            if (selectedId == -1) {
                Toast.makeText(requireContext(),
                        "Select workout type",
                        Toast.LENGTH_SHORT).show();
                return;
            }

            String durationText = etWorkoutDuration.getText().toString().trim();

            if (TextUtils.isEmpty(durationText)) {
                Toast.makeText(requireContext(),
                        "Enter duration",
                        Toast.LENGTH_SHORT).show();
                return;
            }

            RadioButton selectedWorkout = view.findViewById(selectedId);
            String workoutType = selectedWorkout.getText().toString();
            int duration = Integer.parseInt(durationText);

            String dateTime = new SimpleDateFormat(
                    "dd MMM yyyy, hh:mm a",
                    Locale.getDefault()
            ).format(new Date());

            boolean saved = dbHelper.insertWorkout(workoutType, duration, dateTime);

            if (saved) {

                // Save data for graph
                String dateKey = new SimpleDateFormat(
                        "dd MMM",
                        Locale.getDefault()
                ).format(new Date());

                String monthKey = new SimpleDateFormat(
                        "MMM",
                        Locale.getDefault()
                ).format(new Date());

                dbHelper.insertWorkoutHistory(
                        workoutType,
                        duration,
                        dateKey,
                        monthKey
                );

                Toast.makeText(requireContext(),
                        "Workout saved successfully",
                        Toast.LENGTH_SHORT).show();

                etWorkoutDuration.setText("");
                radioWorkout.clearCheck();

            } else {
                Toast.makeText(requireContext(),
                        "Workout save failed",
                        Toast.LENGTH_SHORT).show();
            }
        });

        return view;
    }
}