package com.example.fitnesshealthtracker;

import android.content.Context;
import android.content.SharedPreferences;
import android.database.Cursor;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.fragment.app.Fragment;

public class ProfileFragment extends Fragment {

    public ProfileFragment() {
    }

    @Override
    public View onCreateView(LayoutInflater inflater,
                             ViewGroup container,
                             Bundle savedInstanceState) {

        View view = inflater.inflate(R.layout.fragment_profile, container, false);

        TextView tvBackProfile = view.findViewById(R.id.tvBackProfile);
        TextView tvFullName = view.findViewById(R.id.tvFullName);
        TextView tvFirstName = view.findViewById(R.id.tvFirstName);
        TextView tvLastName = view.findViewById(R.id.tvLastName);
        TextView tvPhone = view.findViewById(R.id.tvPhone);
        TextView tvEmail = view.findViewById(R.id.tvEmail);
        Button btnEditProfile = view.findViewById(R.id.btnEditProfile);

        tvBackProfile.setOnClickListener(v ->
                requireActivity().getSupportFragmentManager().popBackStack()
        );

        SharedPreferences prefs =
                requireActivity().getSharedPreferences("loginPrefs", Context.MODE_PRIVATE);

        String email = prefs.getString("email", "");

        DBHelper dbHelper = new DBHelper(requireContext());
        Cursor cursor = dbHelper.getUserProfile(email);

        if (cursor.moveToFirst()) {

            String firstName = cursor.getString(0);
            String lastName = cursor.getString(1);
            String phone = cursor.getString(2);
            String userEmail = cursor.getString(3);

            tvFullName.setText(firstName + " " + lastName);
            tvFirstName.setText("First Name: " + firstName);
            tvLastName.setText("Last Name: " + lastName);
            tvPhone.setText("Phone: " + phone);
            tvEmail.setText("Email: " + userEmail);

        } else {
            Toast.makeText(requireContext(), "Profile not found", Toast.LENGTH_SHORT).show();
        }

        cursor.close();

        btnEditProfile.setOnClickListener(v ->
                requireActivity()
                        .getSupportFragmentManager()
                        .beginTransaction()
                        .replace(R.id.fragment_container, new EditProfileFragment())
                        .addToBackStack(null)
                        .commit()
        );

        return view;
    }
}