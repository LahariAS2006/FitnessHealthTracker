package com.example.fitnesshealthtracker;

import android.content.Context;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.fragment.app.Fragment;

import java.util.Locale;
import java.util.Random;

public class HomeFragment extends Fragment {

    public HomeFragment() {
    }

    @Override
    public View onCreateView(LayoutInflater inflater,
                             ViewGroup container,
                             Bundle savedInstanceState) {

        View view = inflater.inflate(R.layout.fragment_home, container, false);

        TextView tvBmiCard = view.findViewById(R.id.tvBmiCard);
        TextView tvSettings = view.findViewById(R.id.tvSettings);
        TextView tvStepsCard = view.findViewById(R.id.tvStepsCard);
        TextView tvWaterCard = view.findViewById(R.id.tvWaterCard);
        TextView tvCaloriesCard = view.findViewById(R.id.tvCaloriesCard);
        TextView tvDailyExerciseCard = view.findViewById(R.id.tvDailyExerciseCard);
        TextView tvWorkoutCard = view.findViewById(R.id.tvWorkoutCard);
        TextView tvDietPlanCard = view.findViewById(R.id.tvDietPlanCard);
        TextView tvHealthTipCard = view.findViewById(R.id.tvHealthTipCard);

        DailyDataHelper.checkAndResetDailyData(requireContext());

        int steps = DailyDataHelper.getSteps(requireContext());
        float water = DailyDataHelper.getWater(requireContext());
        int calories = DailyDataHelper.getCalories(requireContext());

        SharedPreferences waterPrefs =
                requireActivity().getSharedPreferences("waterPrefs", Context.MODE_PRIVATE);

        float waterGoal = waterPrefs.getFloat("waterGoal", 3.0f);

        tvStepsCard.setText("Steps\n" + steps + " / 10000");

        tvWaterCard.setText(
                "Water\n" +
                        String.format(Locale.US, "%.1f", water) + "L / " +
                        String.format(Locale.US, "%.1f", waterGoal) + "L"
        );

        tvCaloriesCard.setText("Calories\n" + calories + " kcal");

        String[] tips = {
                "💧 Drink enough water daily.",
                "🚶 Walk 30 minutes every day.",
                "🥗 Eat more fruits and vegetables.",
                "😴 Sleep at least 7-8 hours.",
                "🏋 Exercise regularly.",
                "🍔 Limit junk food intake.",
                "🧘 Reduce stress with meditation.",
                "🍎 Don't skip breakfast.",
                "🚭 Avoid smoking and alcohol.",
                "❤️ Stay active. Stay healthy."
        };

        Random random = new Random();
        tvHealthTipCard.setText("Health Tip\n" + tips[random.nextInt(tips.length)]);

        tvBmiCard.setOnClickListener(v -> openFragment(new InputFragment()));
        tvSettings.setOnClickListener(v -> openFragment(new SettingsFragment()));
        tvStepsCard.setOnClickListener(v -> openFragment(new StepHistoryFragment()));
        tvWaterCard.setOnClickListener(v -> openFragment(new WaterHistoryFragment()));
        tvCaloriesCard.setOnClickListener(v -> openFragment(new CalorieFragment()));
        tvDailyExerciseCard.setOnClickListener(v -> openFragment(new DailyExerciseFragment()));
        tvWorkoutCard.setOnClickListener(v -> openFragment(new WorkoutFragment()));
        tvDietPlanCard.setOnClickListener(v -> openFragment(new DietPlanFragment()));

        return view;
    }

    private void openFragment(Fragment fragment) {
        requireActivity()
                .getSupportFragmentManager()
                .beginTransaction()
                .replace(R.id.fragment_container, fragment)
                .addToBackStack(null)
                .commit();
    }
}