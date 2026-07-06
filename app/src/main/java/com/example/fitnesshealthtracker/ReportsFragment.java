package com.example.fitnesshealthtracker;

import android.database.Cursor;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.TextView;

import androidx.fragment.app.Fragment;

public class ReportsFragment extends Fragment {

    public ReportsFragment() {
    }

    @Override
    public View onCreateView(LayoutInflater inflater,
                             ViewGroup container,
                             Bundle savedInstanceState) {

        View view = inflater.inflate(
                R.layout.fragment_reports,
                container,
                false);

        TextView tvBack = view.findViewById(R.id.tvBackReports);

        Button btnGraph = view.findViewById(R.id.btnGraph);
        Button btnHistory = view.findViewById(R.id.btnHistory);
        Button btnExportPdf = view.findViewById(R.id.btnExportPdf);

        DBHelper dbHelper = new DBHelper(requireContext());

        tvBack.setOnClickListener(v ->
                requireActivity()
                        .getSupportFragmentManager()
                        .popBackStack()
        );

        btnGraph.setOnClickListener(v ->
                requireActivity()
                        .getSupportFragmentManager()
                        .beginTransaction()
                        .replace(
                                R.id.fragment_container,
                                new BmiGraphFragment()
                        )
                        .addToBackStack(null)
                        .commit()
        );

        btnHistory.setOnClickListener(v ->
                requireActivity()
                        .getSupportFragmentManager()
                        .beginTransaction()
                        .replace(
                                R.id.fragment_container,
                                new HistoryFragment()
                        )
                        .addToBackStack(null)
                        .commit()
        );

        btnExportPdf.setOnClickListener(v -> {

            Cursor cursor = dbHelper.getBMIHistory();

            PdfExportHelper.exportBMIReport(
                    requireContext(),
                    cursor
            );
        });

        return view;
    }
}