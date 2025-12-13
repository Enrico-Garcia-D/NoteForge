package com.example.learningresourceactivity.fragments;

import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.fragment.app.Fragment;

import com.example.learningresourceactivity.R;
import com.example.learningresourceactivity.activities.LoginActivity;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.FirebaseFirestore;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

public class ProfileFragment extends Fragment {

    private TextView tvName, tvEmail, tvRole, tvCreated, tvExtra1, tvExtra2;
    private ProgressBar progressBar;

    private FirebaseAuth auth;
    private FirebaseFirestore db;
    private FirebaseUser currentUser;

    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {

        View v = inflater.inflate(R.layout.fragment_profile, container, false);

        tvName = v.findViewById(R.id.tvName);
        tvEmail = v.findViewById(R.id.tvEmail);
        tvRole = v.findViewById(R.id.tvRole);
        tvCreated = v.findViewById(R.id.tvCreated);
        tvExtra1 = v.findViewById(R.id.tvExtra1);
        tvExtra2 = v.findViewById(R.id.tvExtra2);
        progressBar = v.findViewById(R.id.progressBar);
        Button btnLogout = v.findViewById(R.id.btnLogout);

        auth = FirebaseAuth.getInstance();
        db = FirebaseFirestore.getInstance();
        currentUser = auth.getCurrentUser();

        if (currentUser == null) {
            Toast.makeText(getActivity(), "User not logged in", Toast.LENGTH_SHORT).show();
            return v;
        }

        loadUserProfile();

        btnLogout.setOnClickListener(view -> {
            auth.signOut();
            startActivity(new Intent(getActivity(), LoginActivity.class));
            requireActivity().finish();
        });

        return v;
    }

    private void loadUserProfile() {
        progressBar.setVisibility(View.VISIBLE);

        db.collection("users").document(currentUser.getUid())
                .get()
                .addOnSuccessListener(snapshot -> {
                    if (snapshot.exists()) {
                        String name = snapshot.getString("name");
                        String email = snapshot.getString("email");
                        String role = snapshot.getString("role");

                        tvName.setText("Name: " + (name != null ? name : ""));
                        tvEmail.setText("Email: " + (email != null ? email : ""));
                        tvRole.setText("Role: " + (role != null ? role : ""));

                        // Display account creation date
                        Object ts = snapshot.get("createdAt");
                        if (ts != null) {
                            Date createdDate = ts instanceof com.google.firebase.Timestamp ?
                                    ((com.google.firebase.Timestamp) ts).toDate() : new Date();
                            SimpleDateFormat sdf = new SimpleDateFormat("dd MMM yyyy", Locale.getDefault());
                            tvCreated.setText("Created: " + sdf.format(createdDate));
                        }

                        // Fetch dynamic total uploads from /resources
                        db.collection("resources")
                                .whereEqualTo("uploader", email)
                                .get()
                                .addOnSuccessListener(resourcesSnapshot -> {
                                    int userUploads = resourcesSnapshot.size();

                                    if ("Student".equalsIgnoreCase(role)) {
                                        Object joinedSubjects = snapshot.get("joinedSubjects");
                                        Object downloads = snapshot.get("downloadedCount");
                                        tvExtra2.setText("Total Uploads: " + userUploads);
                                    } else if ("Teacher".equalsIgnoreCase(role)) {
                                        Object subjectsHandled = snapshot.get("subjectsHandled");
                                        tvExtra1.setText("Subjects Handled: " + (subjectsHandled != null ? subjectsHandled.toString() : "0"));
                                        tvExtra2.setText("Total Uploads: " + userUploads);
                                    } else {
                                        // Admin
                                        tvExtra1.setText("");
                                        tvExtra2.setText("");
                                    }

                                    progressBar.setVisibility(View.GONE);
                                })
                                .addOnFailureListener(e -> {
                                    tvExtra1.setText("");
                                    tvExtra2.setText("Total Uploads: 0");
                                    progressBar.setVisibility(View.GONE);
                                });

                    } else {
                        Toast.makeText(getActivity(), "User data not found", Toast.LENGTH_SHORT).show();
                        progressBar.setVisibility(View.GONE);
                    }
                })
                .addOnFailureListener(e -> {
                    Toast.makeText(getActivity(), "Error loading profile: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                    progressBar.setVisibility(View.GONE);
                });
    }
}
