package com.example.fitnesshealthtracker;

import android.database.Cursor;
import android.graphics.Color;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.fragment.app.Fragment;

import com.github.mikephil.charting.charts.BarChart;
import com.github.mikephil.charting.components.Description;
import com.github.mikephil.charting.data.BarData;
import com.github.mikephil.charting.data.BarDataSet;
import com.github.mikephil.charting.data.BarEntry;

import java.util.ArrayList;

public class BmiGraphFragment extends Fragment {

    public BmiGraphFragment() {
    }

    @Override
    public View onCreateView(LayoutInflater inflater,
                             ViewGroup container,
                             Bundle savedInstanceState) {

        View view = inflater.inflate(
                R.layout.fragment_bmi_graph,
                container,
                false
        );

        TextView tvBackBmiGraph = view.findViewById(R.id.tvBackBmiGraph);
        BarChart bmiBarChart = view.findViewById(R.id.bmiBarChart);
        Button btnExportBmiPdf = view.findViewById(R.id.btnExportBmiPdf);

        DBHelper dbHelper = new DBHelper(requireContext());

        tvBackBmiGraph.setOnClickListener(v ->
                requireActivity()
                        .getSupportFragmentManager()
                        .popBackStack()
        );

        btnExportBmiPdf.setOnClickListener(v -> {
            Cursor exportCursor = dbHelper.getBMIHistory();
            PdfExportHelper.exportBMIReport(requireContext(), exportCursor);
        });

        Cursor cursor = dbHelper.getBMIHistory();

        ArrayList<BarEntry> entries = new ArrayList<>();

        int index = 1;

        while (cursor.moveToNext()) {
            double bmi = cursor.getDouble(5);
            entries.add(new BarEntry(index, (float) bmi));
            index++;
        }

        cursor.close();

        if (entries.isEmpty()) {
            Toast.makeText(
                    requireContext(),
                    "No BMI data available",
                    Toast.LENGTH_SHORT
            ).show();
            return view;
        }

        BarDataSet dataSet = new BarDataSet(entries, "BMI Score");
        dataSet.setColor(Color.rgb(95, 122, 120));
        dataSet.setValueTextColor(Color.WHITE);
        dataSet.setValueTextSize(12f);

        BarData barData = new BarData(dataSet);
        barData.setBarWidth(0.5f);

        bmiBarChart.setData(barData);

        Description description = new Description();
        description.setText("BMI History");
        description.setTextColor(Color.WHITE);
        bmiBarChart.setDescription(description);

        bmiBarChart.getXAxis().setTextColor(Color.WHITE);
        bmiBarChart.getAxisLeft().setTextColor(Color.WHITE);
        bmiBarChart.getAxisRight().setTextColor(Color.WHITE);
        bmiBarChart.getLegend().setTextColor(Color.WHITE);

        bmiBarChart.setFitBars(true);
        bmiBarChart.animateY(1000);
        bmiBarChart.invalidate();

        return view;
    }
}