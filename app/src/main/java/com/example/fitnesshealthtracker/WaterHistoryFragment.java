package com.example.fitnesshealthtracker;

import android.content.Context;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.TextView;

import androidx.fragment.app.Fragment;

import java.util.Locale;

public class WaterHistoryFragment extends Fragment {

    private TextView tvWaterCount;
    private float waterGoal;

    public WaterHistoryFragment() {
    }

    @Override
    public View onCreateView(LayoutInflater inflater,
                             ViewGroup container,
                             Bundle savedInstanceState) {

        View view = inflater.inflate(R.layout.fragment_water_history, container, false);

        TextView tvBack = view.findViewById(R.id.tvBackWater);
        tvWaterCount = view.findViewById(R.id.tvWaterCount);

        Button btnAdd250 = view.findViewById(R.id.btnAdd250);
        Button btnAdd500 = view.findViewById(R.id.btnAdd500);
        Button btnResetWater = view.findViewById(R.id.btnResetWater);

        SharedPreferences waterPrefs =
                requireActivity().getSharedPreferences("waterPrefs", Context.MODE_PRIVATE);

        waterGoal = waterPrefs.getFloat("waterGoal", 3.0f);

        DailyDataHelper.checkAndResetDailyData(requireContext());
        updateWaterUI();

        tvBack.setOnClickListener(v ->
                requireActivity().getSupportFragmentManager().popBackStack()
        );

        btnAdd250.setOnClickListener(v -> {
            float current = DailyDataHelper.getWater(requireContext());
            DailyDataHelper.setWater(requireContext(), current + 0.25f);
            updateWaterUI();
        });

        btnAdd500.setOnClickListener(v -> {
            float current = DailyDataHelper.getWater(requireContext());
            DailyDataHelper.setWater(requireContext(), current + 0.5f);
            updateWaterUI();
        });

        btnResetWater.setOnClickListener(v -> {
            DailyDataHelper.setWater(requireContext(), 0f);
            updateWaterUI();
        });

        return view;
    }

    private void updateWaterUI() {
        float water = DailyDataHelper.getWater(requireContext());

        tvWaterCount.setText(
                String.format(Locale.US, "%.1fL / %.1fL", water, waterGoal)
        );
    }
}