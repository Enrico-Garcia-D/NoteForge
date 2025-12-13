package com.example.learningresourceactivity.fragments;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.fragment.app.Fragment;

import com.example.learningresourceactivity.R;
import com.google.firebase.firestore.FirebaseFirestore;

public class AdminDashboardFragment extends Fragment {

    private FirebaseFirestore db;
    private TextView tvTotalUsers, tvTotalUploads;

    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        View v = inflater.inflate(R.layout.fragment_admin_dashboard, container, false);

        // Initialize views
        tvTotalUsers = v.findViewById(R.id.tvTotalUsers);
        tvTotalUploads = v.findViewById(R.id.tvTotalUploads);
        Button btnManageUsers = v.findViewById(R.id.btnManageUsers);
        Button btnViewReports = v.findViewById(R.id.btnViewReports);

        // Initialize Firestore
        db = FirebaseFirestore.getInstance();

        // Load dashboard stats
        loadDashboard();

        // Button navigation
        btnManageUsers.setOnClickListener(view -> navigateTo(new AdminUsersFragment()));
        btnViewReports.setOnClickListener(view -> navigateTo(new AdminReportsFragment()));

        return v;
    }

    private void loadDashboard() {
        // Count total users
        db.collection("users")
                .get()
                .addOnSuccessListener(snapshot -> {
                    int totalUsers = snapshot.size();
                    tvTotalUsers.setText("Total Users: " + totalUsers);
                })
                .addOnFailureListener(e -> tvTotalUsers.setText("Failed to load users"));

        // Count total uploads from global resources collection
        db.collection("resources")
                .get()
                .addOnSuccessListener(snapshot -> {
                    int totalUploads = snapshot.size();
                    tvTotalUploads.setText("Total Uploads: " + totalUploads);
                })
                .addOnFailureListener(e -> tvTotalUploads.setText("Failed to load uploads"));
    }

    // Navigate to another fragment
    private void navigateTo(Fragment fragment) {
        if (getActivity() != null) {
            getActivity().getSupportFragmentManager()
                    .beginTransaction()
                    .replace(R.id.fragment_container, fragment)
                    .addToBackStack(null)
                    .commit();
        }
    }
}
