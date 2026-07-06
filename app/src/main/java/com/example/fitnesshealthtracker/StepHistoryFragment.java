package com.example.fitnesshealthtracker;

import android.Manifest;
import android.content.Context;
import android.content.pm.PackageManager;
import android.hardware.Sensor;
import android.hardware.SensorEvent;
import android.hardware.SensorEventListener;
import android.hardware.SensorManager;
import android.os.Build;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.core.app.ActivityCompat;
import androidx.fragment.app.Fragment;

public class StepHistoryFragment extends Fragment implements SensorEventListener {

    private TextView tvStepCount;
    private TextView tvStepStatus;

    private SensorManager sensorManager;
    private Sensor stepSensor;

    public StepHistoryFragment() {
    }

    @Override
    public View onCreateView(LayoutInflater inflater,
                             ViewGroup container,
                             Bundle savedInstanceState) {

        View view = inflater.inflate(R.layout.fragment_step_history, container, false);

        TextView tvBack = view.findViewById(R.id.tvBackStep);
        tvStepCount = view.findViewById(R.id.tvStepCount);
        tvStepStatus = view.findViewById(R.id.tvStepStatus);
        Button btnResetSteps = view.findViewById(R.id.btnResetSteps);

        DailyDataHelper.checkAndResetDailyData(requireContext());
        updateStepUI();

        sensorManager =
                (SensorManager) requireContext().getSystemService(Context.SENSOR_SERVICE);

        if (sensorManager != null) {
            stepSensor = sensorManager.getDefaultSensor(Sensor.TYPE_STEP_COUNTER);
        }

        if (stepSensor == null) {
            tvStepStatus.setText("Step sensor not available on this device.");
        } else {
            tvStepStatus.setText("Walk with your phone to count steps.");
        }

        tvBack.setOnClickListener(v ->
                requireActivity().getSupportFragmentManager().popBackStack()
        );

        btnResetSteps.setOnClickListener(v -> {
            DailyDataHelper.setSteps(requireContext(), 0);
            DailyDataHelper.setStepBase(requireContext(), -1);
            updateStepUI();

            Toast.makeText(requireContext(),
                    "Steps reset",
                    Toast.LENGTH_SHORT).show();
        });

        requestActivityPermissionIfNeeded();

        return view;
    }

    private void requestActivityPermissionIfNeeded() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            if (ActivityCompat.checkSelfPermission(
                    requireContext(),
                    Manifest.permission.ACTIVITY_RECOGNITION
            ) != PackageManager.PERMISSION_GRANTED) {

                requestPermissions(
                        new String[]{Manifest.permission.ACTIVITY_RECOGNITION},
                        200
                );
            }
        }
    }

    @Override
    public void onResume() {
        super.onResume();

        if (stepSensor != null) {
            sensorManager.registerListener(
                    this,
                    stepSensor,
                    SensorManager.SENSOR_DELAY_UI
            );
        }
    }

    @Override
    public void onPause() {
        super.onPause();

        if (sensorManager != null) {
            sensorManager.unregisterListener(this);
        }
    }

    @Override
    public void onSensorChanged(SensorEvent event) {

        if (event.sensor.getType() == Sensor.TYPE_STEP_COUNTER) {

            int totalStepsSinceReboot = (int) event.values[0];

            int baseSteps = DailyDataHelper.getStepBase(requireContext());

            if (baseSteps == -1) {
                DailyDataHelper.setStepBase(requireContext(), totalStepsSinceReboot);
                baseSteps = totalStepsSinceReboot;
            }

            int todaySteps = totalStepsSinceReboot - baseSteps;

            if (todaySteps < 0) {
                todaySteps = 0;
            }

            DailyDataHelper.setSteps(requireContext(), todaySteps);
            updateStepUI();
        }
    }

    private void updateStepUI() {
        int steps = DailyDataHelper.getSteps(requireContext());
        tvStepCount.setText(steps + "\nSteps Today");
    }

    @Override
    public void onAccuracyChanged(Sensor sensor, int accuracy) {
    }
}