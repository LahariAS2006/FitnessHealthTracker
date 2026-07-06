package com.example.fitnesshealthtracker;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.EditText;
import android.widget.RadioButton;
import android.widget.RadioGroup;
import android.widget.Toast;

import androidx.fragment.app.Fragment;

public class InputFragment extends Fragment {

    public InputFragment() {
    }

    @Override
    public View onCreateView(LayoutInflater inflater,
                             ViewGroup container,
                             Bundle savedInstanceState) {

        View view = inflater.inflate(R.layout.fragment_input, container, false);

        EditText etName = view.findViewById(R.id.etName);
        EditText etAge = view.findViewById(R.id.etAge);
        EditText etHeight = view.findViewById(R.id.etHeight);
        EditText etWeight = view.findViewById(R.id.etWeight);
        RadioGroup rgGender = view.findViewById(R.id.radioGender);
        Button btnNext = view.findViewById(R.id.btnNext);

        DBHelper dbHelper = new DBHelper(requireContext());

        btnNext.setOnClickListener(v -> {

            String name = etName.getText().toString().trim();
            String ageText = etAge.getText().toString().trim();
            String heightText = etHeight.getText().toString().trim();
            String weightText = etWeight.getText().toString().trim();

            int selectedGenderId = rgGender.getCheckedRadioButtonId();

            if (name.isEmpty() || ageText.isEmpty() ||
                    heightText.isEmpty() || weightText.isEmpty() ||
                    selectedGenderId == -1) {

                Toast.makeText(requireContext(),
                        "Please fill all details",
                        Toast.LENGTH_SHORT).show();
                return;
            }

            int age = Integer.parseInt(ageText);
            double height = Double.parseDouble(heightText);
            double weight = Double.parseDouble(weightText);

            RadioButton selectedGender =
                    view.findViewById(selectedGenderId);

            String gender = selectedGender.getText().toString();

            double heightInMeter = height / 100;
            double bmi = weight / (heightInMeter * heightInMeter);

            String status;

            if (bmi < 18.5) {
                status = "Underweight";
            } else if (bmi < 25) {
                status = "Normal";
            } else if (bmi < 30) {
                status = "Overweight";
            } else {
                status = "Obese";
            }

            boolean inserted = dbHelper.insertUser(
                    name,
                    age,
                    gender,
                    height,
                    weight,
                    bmi,
                    status
            );

            if (!inserted) {
                Toast.makeText(requireContext(),
                        "Failed to save BMI record",
                        Toast.LENGTH_SHORT).show();
                return;
            }

            Bundle bundle = new Bundle();
            bundle.putString("name", name);
            bundle.putInt("age", age);
            bundle.putString("gender", gender);
            bundle.putDouble("height", height);
            bundle.putDouble("weight", weight);
            bundle.putDouble("bmi", bmi);
            bundle.putString("status", status);

            ResultFragment resultFragment = new ResultFragment();
            resultFragment.setArguments(bundle);

            requireActivity()
                    .getSupportFragmentManager()
                    .beginTransaction()
                    .replace(R.id.fragment_container, resultFragment)
                    .addToBackStack(null)
                    .commit();
        });

        return view;
    }
}