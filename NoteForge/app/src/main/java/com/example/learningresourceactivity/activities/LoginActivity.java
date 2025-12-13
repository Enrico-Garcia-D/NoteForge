package com.example.learningresourceactivity.activities;

import android.content.Intent;
import android.os.Bundle;
import android.text.TextUtils;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.learningresourceactivity.R;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.messaging.FirebaseMessaging;

import java.util.Objects;

public class LoginActivity extends AppCompatActivity {

    private EditText etEmail, etPassword;
    private FirebaseAuth auth;
    private FirebaseFirestore db;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_login);

        auth = FirebaseAuth.getInstance();
        db = FirebaseFirestore.getInstance();

        // Already logged-in user
        FirebaseUser currentUser = auth.getCurrentUser();
        if (currentUser != null) {
            //saveFCMToken(currentUser.getUid());
            startActivity(new Intent(this, MainActivity.class));
            finish();
            return;
        }

        etEmail = findViewById(R.id.etEmail);
        etPassword = findViewById(R.id.etPassword);
        Button btnLogin = findViewById(R.id.btnLogin);
        TextView tvSignupRedirect = findViewById(R.id.tvSignupRedirect);

        btnLogin.setOnClickListener(v -> loginUser());
        tvSignupRedirect.setOnClickListener(v -> {
            startActivity(new Intent(LoginActivity.this, SignupActivity.class));
            finish();
        });

        if (getIntent() != null && getIntent().getBooleanExtra("signupSuccess", false)) {
            Toast.makeText(this, "Account created! Please log in.", Toast.LENGTH_SHORT).show();
        }
    }

    private void loginUser() {
        String email = etEmail.getText().toString().trim();
        String password = etPassword.getText().toString().trim();

        if (TextUtils.isEmpty(email) || TextUtils.isEmpty(password)) {
            Toast.makeText(this, "Enter email and password", Toast.LENGTH_SHORT).show();
            return;
        }

        findViewById(R.id.btnLogin).setEnabled(false);

        // Shortcut for Admin login
        if (email.equalsIgnoreCase("Admin") && password.equalsIgnoreCase("Admin")) {
            email = "admin@gmail.com";
            password = "admin123";
        }

        auth.signInWithEmailAndPassword(email, password)
                .addOnCompleteListener(task -> {
                    findViewById(R.id.btnLogin).setEnabled(true);

                    if (task.isSuccessful()) {
                        FirebaseUser user = auth.getCurrentUser();
                        if (user != null) {
                            Toast.makeText(this, "Login Successful", Toast.LENGTH_SHORT).show();
                            startActivity(new Intent(LoginActivity.this, MainActivity.class));
                            finish();
                        } else {
                            Toast.makeText(this, "Login failed: user not found.", Toast.LENGTH_SHORT).show();
                        }
                    } else {
                        Toast.makeText(this,
                                "Login Failed: " + Objects.requireNonNull(task.getException()).getMessage(),
                                Toast.LENGTH_SHORT).show();
                    }
                });
    }

    /*private void saveFCMToken(String uid) {
        FirebaseMessaging.getInstance().getToken()
                .addOnCompleteListener(task -> {
                    if (task.isSuccessful() && task.getResult() != null) {
                        String fcmToken = task.getResult();
                        db.collection("users")
                                .document(uid)
                                .update("fcmToken", fcmToken)
                                .addOnSuccessListener(aVoid -> System.out.println("FCM token saved for user: " + uid))
                                .addOnFailureListener(e -> System.out.println("Failed to save FCM token: " + e.getMessage()));
                    }
                });
    }*/
}
