package com.example.chatapplication;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.textfield.TextInputEditText;

public class SignupActivity extends AppCompatActivity {

    private TextInputEditText mEmailEditText;
    private TextInputEditText mPasswordEditText;
    private TextInputEditText mConfirmPasswordEditText;
    private Button mSignupButton;
    private TextView mLoginText;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_signup);

        // Get UI component references
        mEmailEditText = findViewById(R.id.email_edit_text);
        mPasswordEditText = findViewById(R.id.password_edit_text);
        mConfirmPasswordEditText = findViewById(R.id.confirm_password_edit_text);
        mSignupButton = findViewById(R.id.signup_button);
        mLoginText = findViewById(R.id.login_text);

        // Set click listener for the Sign Up button
        mSignupButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                registerUser();
            }
        });

        // Set click listener to go back to Login screen
        mLoginText.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                finish(); // Close the current activity and return to the previous one
            }
        });
    }

    private void registerUser() {
        String email = mEmailEditText.getText().toString().trim();
        String password = mPasswordEditText.getText().toString().trim();
        String confirmPassword = mConfirmPasswordEditText.getText().toString().trim();

        if (TextUtils.isEmpty(email)) {
            mEmailEditText.setError("Email is required.");
            return;
        }

        if (!android.util.Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            mEmailEditText.setError("Please enter a valid email address.");
            return;
        }

        if (TextUtils.isEmpty(password) || password.length() < 6) {
            mPasswordEditText.setError("Password must be at least 6 characters.");
            return;
        }

        if (!password.equals(confirmPassword)) {
            mConfirmPasswordEditText.setError("Passwords do not match.");
            return;
        }

        // Use SQLite database to create new user
        UserLab userLab = UserLab.get(this);
        boolean userCreated = userLab.createUser(email, password);

        if (userCreated) {
            // Account created successfully
            Toast.makeText(SignupActivity.this, "Account created successfully.", Toast.LENGTH_SHORT).show();

            // Automatically log in the new user
            User newUser = userLab.loginUser(email, password);

            if (newUser != null) {
                // Save login state using SharedPreferences
                SharedPreferences.Editor editor = getSharedPreferences("app_prefs", MODE_PRIVATE).edit();
                editor.putBoolean("isLoggedIn", true);
                editor.putString("loggedInUserId", newUser.getId().toString());
                editor.apply();

                // Navigate to MainActivity after successful sign up
                Intent intent = new Intent(SignupActivity.this, MainActivity.class);
                startActivity(intent);
                finish(); // Close SignupActivity
            }
        } else {
            // Account creation failed (user already exists)
            Toast.makeText(SignupActivity.this, "User with this email already exists.", Toast.LENGTH_SHORT).show();
        }
    }
}