package com.example.fitnesshealthtracker;

import android.content.Context;
import android.content.SharedPreferences;
import android.database.Cursor;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.fragment.app.Fragment;

public class EditProfileFragment extends Fragment {

    private String oldEmail = "";

    public EditProfileFragment() {
    }

    @Override
    public View onCreateView(LayoutInflater inflater,
                             ViewGroup container,
                             Bundle savedInstanceState) {

        View view = inflater.inflate(R.layout.fragment_edit_profile, container, false);

        TextView tvBackEditProfile = view.findViewById(R.id.tvBackEditProfile);
        EditText etFirstName = view.findViewById(R.id.etEditFirstName);
        EditText etLastName = view.findViewById(R.id.etEditLastName);
        EditText etPhone = view.findViewById(R.id.etEditPhone);
        EditText etEmail = view.findViewById(R.id.etEditEmail);
        Button btnSaveProfile = view.findViewById(R.id.btnSaveProfile);

        DBHelper dbHelper = new DBHelper(requireContext());

        SharedPreferences prefs =
                requireActivity().getSharedPreferences("loginPrefs", Context.MODE_PRIVATE);

        oldEmail = prefs.getString("email", "");

        tvBackEditProfile.setOnClickListener(v ->
                requireActivity().getSupportFragmentManager().popBackStack()
        );

        Cursor cursor = dbHelper.getUserProfile(oldEmail);

        if (cursor.moveToFirst()) {
            etFirstName.setText(cursor.getString(0));
            etLastName.setText(cursor.getString(1));
            etPhone.setText(cursor.getString(2));
            etEmail.setText(cursor.getString(3));
        } else {
            Toast.makeText(requireContext(), "Profile not found", Toast.LENGTH_SHORT).show();
        }

        cursor.close();

        btnSaveProfile.setOnClickListener(v -> {

            String firstName = etFirstName.getText().toString().trim();
            String lastName = etLastName.getText().toString().trim();
            String phone = etPhone.getText().toString().trim();
            String newEmail = etEmail.getText().toString().trim();

            if (firstName.isEmpty() || lastName.isEmpty() ||
                    phone.isEmpty() || newEmail.isEmpty()) {

                Toast.makeText(requireContext(),
                        "Please fill all fields",
                        Toast.LENGTH_SHORT).show();
                return;
            }

            boolean updated = dbHelper.updateUserProfile(
                    oldEmail,
                    firstName,
                    lastName,
                    phone,
                    newEmail
            );

            if (updated) {

                prefs.edit()
                        .putString("email", newEmail)
                        .apply();

                Toast.makeText(requireContext(),
                        "Profile saved",
                        Toast.LENGTH_SHORT).show();

                requireActivity()
                        .getSupportFragmentManager()
                        .beginTransaction()
                        .replace(R.id.fragment_container, new ProfileFragment())
                        .commit();

            } else {
                Toast.makeText(requireContext(),
                        "Profile save failed",
                        Toast.LENGTH_SHORT).show();
            }
        });

        return view;
    }
}