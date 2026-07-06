package com.example.fitnesshealthtracker;

import android.database.Cursor;
import android.graphics.Typeface;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.fragment.app.Fragment;

import java.util.Locale;

public class SearchFragment extends Fragment {

    public SearchFragment() {
    }

    @Override
    public View onCreateView(LayoutInflater inflater,
                             ViewGroup container,
                             Bundle savedInstanceState) {

        View view = inflater.inflate(
                R.layout.fragment_search,
                container,
                false
        );

        TextView tvBackSearch = view.findViewById(R.id.tvBackSearch);
        EditText etSearch = view.findViewById(R.id.etSearch);
        Button btnSearch = view.findViewById(R.id.btnSearch);
        LinearLayout resultContainer = view.findViewById(R.id.resultContainer);

        DBHelper dbHelper = new DBHelper(requireContext());

        tvBackSearch.setOnClickListener(v ->
                requireActivity()
                        .getSupportFragmentManager()
                        .popBackStack()
        );

        btnSearch.setOnClickListener(v -> {
            String keyword = etSearch.getText().toString().trim();

            resultContainer.removeAllViews();

            if (keyword.isEmpty()) {
                showMessage(resultContainer, "Please enter something to search.");
                return;
            }

            Cursor cursor = dbHelper.searchBMIRecords(keyword);

            if (cursor.getCount() == 0) {
                showMessage(resultContainer, "No matching records found.");
            } else {
                while (cursor.moveToNext()) {

                    String name = cursor.getString(0);
                    int age = cursor.getInt(1);
                    String gender = cursor.getString(2);
                    double height = cursor.getDouble(3);
                    double weight = cursor.getDouble(4);
                    double bmi = cursor.getDouble(5);
                    String status = cursor.getString(6);

                    TextView record = new TextView(requireContext());

                    record.setText(
                            "Name: " + name +
                                    "\nAge: " + age +
                                    "\nGender: " + gender +
                                    "\nHeight: " + height + " cm" +
                                    "\nWeight: " + weight + " kg" +
                                    "\nBMI: " + String.format(Locale.US, "%.2f", bmi) +
                                    "\nStatus: " + status
                    );

                    record.setTextSize(16);
                    record.setTypeface(null, Typeface.BOLD);
                    record.setTextColor(getResources().getColor(R.color.text_main));
                    record.setBackgroundResource(R.drawable.dashboard_card_bg);
                    record.setPadding(24, 24, 24, 24);

                    LinearLayout.LayoutParams params =
                            new LinearLayout.LayoutParams(
                                    LinearLayout.LayoutParams.MATCH_PARENT,
                                    LinearLayout.LayoutParams.WRAP_CONTENT
                            );

                    params.setMargins(0, 0, 0, 20);
                    record.setLayoutParams(params);

                    resultContainer.addView(record);
                }
            }

            cursor.close();
        });

        return view;
    }

    private void showMessage(LinearLayout container, String message) {
        TextView textView = new TextView(requireContext());
        textView.setText(message);
        textView.setTextSize(18);
        textView.setTextColor(getResources().getColor(R.color.text_main));
        textView.setPadding(8, 16, 8, 16);
        container.addView(textView);
    }
}