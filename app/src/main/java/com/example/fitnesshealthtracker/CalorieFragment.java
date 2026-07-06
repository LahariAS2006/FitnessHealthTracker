package com.example.fitnesshealthtracker;

import android.database.Cursor;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import androidx.fragment.app.Fragment;

public class CalorieFragment extends Fragment {

    public CalorieFragment() {
    }

    @Override
    public View onCreateView(LayoutInflater inflater,
                             ViewGroup container,
                             Bundle savedInstanceState) {

        View view = inflater.inflate(R.layout.fragment_calorie, container, false);

        TextView tvBackCalories = view.findViewById(R.id.tvBackCalories);
        TextView tvCaloriesTotal = view.findViewById(R.id.tvCaloriesTotal);
        TextView tvCalorieDetails = view.findViewById(R.id.tvCalorieDetails);

        tvBackCalories.setOnClickListener(v ->
                requireActivity().getSupportFragmentManager().popBackStack()
        );

        DBHelper dbHelper = new DBHelper(requireContext());
        Cursor cursor = dbHelper.getLatestBMIRecord();

        int steps = DailyDataHelper.getSteps(requireContext());
        int stepCalories = Math.round(steps * 0.04f);

        if (cursor.moveToFirst()) {

            int age = cursor.getInt(1);
            String gender = cursor.getString(2);
            double height = cursor.getDouble(3);
            double weight = cursor.getDouble(4);

            double bmr;

            if (gender.equalsIgnoreCase("Male")) {
                bmr = 10 * weight + 6.25 * height - 5 * age + 5;
            } else {
                bmr = 10 * weight + 6.25 * height - 5 * age - 161;
            }

            int totalCalories = (int) Math.round(bmr + stepCalories);

            DailyDataHelper.setCalories(requireContext(), totalCalories);

            tvCaloriesTotal.setText(totalCalories + "\nkcal");

            tvCalorieDetails.setText(
                    "BMR: " + Math.round(bmr) + " kcal\n" +
                            "Steps: " + steps + "\n" +
                            "Step Calories: " + stepCalories + " kcal\n\n" +
                            "Total Calories: " + totalCalories + " kcal"
            );

        } else {
            tvCaloriesTotal.setText("0\nkcal");
            tvCalorieDetails.setText("Calculate BMI first to estimate calories.");
        }

        cursor.close();

        return view;
    }
}