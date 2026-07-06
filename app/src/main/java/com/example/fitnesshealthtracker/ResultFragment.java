package com.example.fitnesshealthtracker;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.TextView;

import androidx.fragment.app.Fragment;

import java.util.Locale;

public class ResultFragment extends Fragment {

    public ResultFragment() {
    }

    @Override
    public View onCreateView(LayoutInflater inflater,
                             ViewGroup container,
                             Bundle savedInstanceState) {

        View view = inflater.inflate(R.layout.fragment_result, container, false);

        TextView tvResult = view.findViewById(R.id.tvResult);
        Button btnBackHome = view.findViewById(R.id.btnBackHome);

        Bundle bundle = getArguments();

        if (bundle != null) {
            String name = bundle.getString("name");
            int age = bundle.getInt("age");
            String gender = bundle.getString("gender");
            double height = bundle.getDouble("height");
            double weight = bundle.getDouble("weight");
            double bmi = bundle.getDouble("bmi");
            String status = bundle.getString("status");

            tvResult.setText(
                    "Your BMI Result\n\n" +
                            "BMI Score: " + String.format(Locale.US, "%.2f", bmi) +
                            "\nStatus: " + status +
                            "\n\nName: " + name +
                            "\nAge: " + age +
                            "\nGender: " + gender +
                            "\nHeight: " + height + " cm" +
                            "\nWeight: " + weight + " kg"
            );
        }

        btnBackHome.setOnClickListener(v ->
                requireActivity()
                        .getSupportFragmentManager()
                        .beginTransaction()
                        .replace(R.id.fragment_container, new HomeFragment())
                        .commit()
        );

        return view;
    }
}