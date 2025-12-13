package com.example.learningresourceactivity.activities;

import android.content.Intent;
import android.os.Bundle;
import android.text.TextUtils;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.learningresourceactivity.R;
import com.google.firebase.FirebaseApp;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.FieldValue;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.messaging.FirebaseMessaging;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;
import java.util.Objects;

public class SignupActivity extends AppCompatActivity {

    private EditText etName, etEmail, etPassword;
    private Spinner spinnerRole;

    private FirebaseAuth auth;
    private FirebaseFirestore db;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_signup);

        FirebaseApp.initializeApp(this);
        auth = FirebaseAuth.getInstance();
        db = FirebaseFirestore.getInstance();

        etName = findViewById(R.id.etName);
        etEmail = findViewById(R.id.etEmail);
        etPassword = findViewById(R.id.etPassword);
        spinnerRole = findViewById(R.id.spinnerRole);
        Button btnRegister = findViewById(R.id.btnRegister);
        TextView tvLoginRedirect = findViewById(R.id.tvLoginRedirect);

        btnRegister.setOnClickListener(v -> registerUser());
        tvLoginRedirect.setOnClickListener(v -> {
            startActivity(new Intent(SignupActivity.this, LoginActivity.class));
            finish();
        });
    }

    private void registerUser() {
        String name = etName.getText().toString().trim();
        String email = etEmail.getText().toString().trim();
        String password = etPassword.getText().toString().trim();
        String role = spinnerRole.getSelectedItem().toString();

        if (TextUtils.isEmpty(name) || TextUtils.isEmpty(email) || TextUtils.isEmpty(password)) {
            Toast.makeText(this, "All fields are required!", Toast.LENGTH_SHORT).show();
            return;
        }

        auth.createUserWithEmailAndPassword(email, password)
                .addOnCompleteListener(task -> {
                    if (task.isSuccessful()) {
                        FirebaseUser user = auth.getCurrentUser();
                        if (user != null) {
                            String userId = user.getUid();

                            Map<String, Object> baseUser = new HashMap<>();
                            baseUser.put("uid", userId);
                            baseUser.put("name", name);
                            baseUser.put("email", email);
                            baseUser.put("role", role);
                            baseUser.put("notificationsOn", true);
                            baseUser.put("createdAt", FieldValue.serverTimestamp());

                            if (role.equalsIgnoreCase("Student")) {
                                baseUser.put("joinedSubjects", new ArrayList<>());
                                baseUser.put("downloadedCount", 0);
                            } else {
                                baseUser.put("subjectsHandled", new ArrayList<>());
                                baseUser.put("totalUploads", 0);
                            }

                            db.collection("users").document(userId)
                                    .set(baseUser)
                                    .addOnSuccessListener(unused -> {
                                        generateRoleSubCollections(userId, role);
                                        //saveFCMToken(userId); // <-- save token here
                                        Toast.makeText(this,
                                                "Account created successfully!",
                                                Toast.LENGTH_SHORT).show();
                                        startActivity(new Intent(SignupActivity.this, MainActivity.class));
                                        finish();
                                    })
                                    .addOnFailureListener(e -> Toast.makeText(this,
                                            "Firestore Error: " + e.getMessage(),
                                            Toast.LENGTH_SHORT).show());
                        }
                    } else {
                        Toast.makeText(this,
                                "Authentication Failed: " + Objects.requireNonNull(task.getException()).getMessage(),
                                Toast.LENGTH_SHORT).show();
                    }
                });
    }

    private void generateRoleSubCollections(String userId, String role) {
        Map<String, Object> placeholder = new HashMap<>();
        placeholder.put("init", true);

        db.collection("users")
                .document(userId)
                .collection("activityLogs")
                .document("sample")
                .set(placeholder);

        if (role.equalsIgnoreCase("Teacher")) {
            db.collection("users")
                    .document(userId)
                    .collection("uploadedResources")
                    .document("placeholder")
                    .set(placeholder);
        }
    }

   /* private void saveFCMToken(String uid) {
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
