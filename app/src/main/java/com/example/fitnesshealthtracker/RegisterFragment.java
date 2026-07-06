package com.example.fitnesshealthtracker;

import android.os.Bundle;
import android.text.TextUtils;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Button;
import android.widget.Toast;

import androidx.fragment.app.Fragment;

public class RegisterFragment extends Fragment {

    public RegisterFragment() {
    }

    @Override
    public View onCreateView(LayoutInflater inflater,
                             ViewGroup container,
                             Bundle savedInstanceState) {

        View view = inflater.inflate(R.layout.fragment_register, container, false);

        EditText etFirstName = view.findViewById(R.id.etFirstName);
        EditText etLastName = view.findViewById(R.id.etLastName);
        EditText etPhone = view.findViewById(R.id.etRegisterPhone);
        EditText etEmail = view.findViewById(R.id.etRegisterEmail);
        EditText etPassword = view.findViewById(R.id.etRegisterPassword);

        Button btnCreateAccount = view.findViewById(R.id.btnCreateAccount);
        TextView tvGoLogin = view.findViewById(R.id.tvGoLogin);

        DBHelper dbHelper = new DBHelper(requireContext());

        btnCreateAccount.setOnClickListener(v -> {

            String firstName = etFirstName.getText().toString().trim();
            String lastName = etLastName.getText().toString().trim();
            String phone = etPhone.getText().toString().trim();
            String email = etEmail.getText().toString().trim();
            String password = etPassword.getText().toString().trim();

            if (TextUtils.isEmpty(firstName) ||
                    TextUtils.isEmpty(lastName) ||
                    TextUtils.isEmpty(phone) ||
                    TextUtils.isEmpty(email) ||
                    TextUtils.isEmpty(password)) {

                Toast.makeText(requireContext(),
                        "Please fill all fields",
                        Toast.LENGTH_SHORT).show();
                return;
            }

            boolean registered = dbHelper.registerUser(
                    firstName,
                    lastName,
                    phone,
                    email,
                    password
            );

            if (registered) {
                Toast.makeText(requireContext(),
                        "Account Created Successfully",
                        Toast.LENGTH_SHORT).show();

                requireActivity()
                        .getSupportFragmentManager()
                        .beginTransaction()
                        .replace(R.id.fragment_container, new LoginFragment())
                        .commit();

            } else {
                Toast.makeText(requireContext(),
                        "Email already registered",
                        Toast.LENGTH_SHORT).show();
            }
        });

        tvGoLogin.setOnClickListener(v -> {
            requireActivity()
                    .getSupportFragmentManager()
                    .beginTransaction()
                    .replace(R.id.fragment_container, new LoginFragment())
                    .commit();
        });

        return view;
    }
}