package com.example.fitnesshealthtracker;

import android.app.AlertDialog;
import android.database.Cursor;
import android.graphics.Typeface;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.fragment.app.Fragment;

import java.util.Locale;

public class HistoryFragment extends Fragment {

    private LinearLayout historyContainer;
    private DBHelper dbHelper;

    public HistoryFragment() {
    }

    @Override
    public View onCreateView(LayoutInflater inflater,
                             ViewGroup container,
                             Bundle savedInstanceState) {

        View view = inflater.inflate(
                R.layout.fragment_history,
                container,
                false
        );

        TextView tvBackHistory = view.findViewById(R.id.tvBackHistory);
        Button btnExportHistory = view.findViewById(R.id.btnExportHistory);
        historyContainer = view.findViewById(R.id.historyContainer);

        dbHelper = new DBHelper(requireContext());

        tvBackHistory.setOnClickListener(v ->
                requireActivity()
                        .getSupportFragmentManager()
                        .popBackStack()
        );

        btnExportHistory.setOnClickListener(v -> {
            Cursor exportCursor = dbHelper.getBMIHistory();
            PdfExportHelper.exportBMIReport(requireContext(), exportCursor);
        });

        loadHistory();

        return view;
    }

    private void loadHistory() {

        while (historyContainer.getChildCount() > 3) {
            historyContainer.removeViewAt(3);
        }

        Cursor cursor = dbHelper.getBMIHistoryWithId();

        if (cursor.getCount() == 0) {
            TextView emptyText = new TextView(requireContext());
            emptyText.setText("No BMI records found.");
            emptyText.setTextSize(18);
            emptyText.setTextColor(getResources().getColor(R.color.text_main));
            historyContainer.addView(emptyText);
        } else {
            while (cursor.moveToNext()) {

                int id = cursor.getInt(0);
                String name = cursor.getString(1);
                int age = cursor.getInt(2);
                String gender = cursor.getString(3);
                double height = cursor.getDouble(4);
                double weight = cursor.getDouble(5);
                double bmi = cursor.getDouble(6);
                String status = cursor.getString(7);

                LinearLayout card = new LinearLayout(requireContext());
                card.setOrientation(LinearLayout.VERTICAL);
                card.setBackgroundResource(R.drawable.dashboard_card_bg);
                card.setPadding(24, 24, 24, 24);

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

                Button btnDelete = new Button(requireContext());
                btnDelete.setText("Delete Record");
                btnDelete.setTypeface(null, Typeface.BOLD);

                btnDelete.setOnClickListener(v -> {
                    new AlertDialog.Builder(requireContext())
                            .setTitle("Delete Record")
                            .setMessage("Are you sure you want to delete this BMI record?")
                            .setPositiveButton("Delete", (dialog, which) -> {
                                boolean deleted = dbHelper.deleteBMIRecord(id);

                                if (deleted) {
                                    Toast.makeText(requireContext(),
                                            "Record deleted",
                                            Toast.LENGTH_SHORT).show();
                                    loadHistory();
                                } else {
                                    Toast.makeText(requireContext(),
                                            "Delete failed",
                                            Toast.LENGTH_SHORT).show();
                                }
                            })
                            .setNegativeButton("Cancel", null)
                            .show();
                });

                card.addView(record);
                card.addView(btnDelete);

                LinearLayout.LayoutParams params =
                        new LinearLayout.LayoutParams(
                                LinearLayout.LayoutParams.MATCH_PARENT,
                                LinearLayout.LayoutParams.WRAP_CONTENT
                        );

                params.setMargins(0, 0, 0, 20);
                card.setLayoutParams(params);

                historyContainer.addView(card);
            }
        }

        cursor.close();
    }
}