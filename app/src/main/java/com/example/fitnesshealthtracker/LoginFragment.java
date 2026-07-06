package com.example.fitnesshealthtracker;

import android.content.Context;
import android.content.SharedPreferences;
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

public class LoginFragment extends Fragment {

    public LoginFragment() {
    }

    @Override
    public View onCreateView(LayoutInflater inflater,
                             ViewGroup container,
                             Bundle savedInstanceState) {

        View view = inflater.inflate(R.layout.fragment_login, container, false);

        EditText etEmail = view.findViewById(R.id.etLoginEmail);
        EditText etPassword = view.findViewById(R.id.etLoginPassword);
        Button btnLogin = view.findViewById(R.id.btnLogin);
        TextView tvGoRegister = view.findViewById(R.id.tvGoRegister);

        DBHelper dbHelper = new DBHelper(requireContext());

        btnLogin.setOnClickListener(v -> {

            String email = etEmail.getText().toString().trim();
            String password = etPassword.getText().toString().trim();

            if (TextUtils.isEmpty(email) || TextUtils.isEmpty(password)) {
                Toast.makeText(requireContext(),
                        "Enter email and password",
                        Toast.LENGTH_SHORT).show();
                return;
            }

            boolean valid = dbHelper.checkUser(email, password);

            if (valid) {
                Toast.makeText(requireContext(),
                        "Login Successful",
                        Toast.LENGTH_SHORT).show();

                SharedPreferences sharedPreferences =
                        requireActivity().getSharedPreferences(
                                "loginPrefs",
                                Context.MODE_PRIVATE
                        );

                sharedPreferences.edit()
                        .putBoolean("isLoggedIn", true)
                        .putString("email", email)
                        .apply();

                requireActivity()
                        .getSupportFragmentManager()
                        .beginTransaction()
                        .replace(R.id.fragment_container, new HomeFragment())
                        .commit();

            } else {
                Toast.makeText(requireContext(),
                        "Invalid email or password",
                        Toast.LENGTH_SHORT).show();
            }
        });

        tvGoRegister.setOnClickListener(v -> {
            requireActivity()
                    .getSupportFragmentManager()
                    .beginTransaction()
                    .replace(R.id.fragment_container, new RegisterFragment())
                    .addToBackStack(null)
                    .commit();
        });

        return view;
    }
}