package com.example.learningresourceactivity.fragments;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.learningresourceactivity.R;
import com.example.learningresourceactivity.adapters.UsersAdapter;
import com.example.learningresourceactivity.models.UserModel;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.QueryDocumentSnapshot;

import java.util.ArrayList;
import java.util.List;

public class AdminUsersFragment extends Fragment {

    private RecyclerView recyclerView;
    private UsersAdapter usersAdapter;
    private List<UserModel> userList;
    private FirebaseFirestore db;

    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        View v = inflater.inflate(R.layout.fragment_admin_users, container, false);

        recyclerView = v.findViewById(R.id.recyclerUsers);
        recyclerView.setLayoutManager(new LinearLayoutManager(getContext()));

        userList = new ArrayList<>();
        usersAdapter = new UsersAdapter(getContext(), userList);
        recyclerView.setAdapter(usersAdapter);

        db = FirebaseFirestore.getInstance();
        loadUsers();

        return v;
    }

    private void loadUsers() {
        db.collection("users")
                .get()
                .addOnSuccessListener(snapshot -> {
                    userList.clear();

                    for (QueryDocumentSnapshot doc : snapshot) {
                        String uid = doc.getId();
                        String name = doc.getString("name");
                        String email = doc.getString("email");
                        String role = doc.getString("role");

                        // Log every user document
                        System.out.println("Checking user doc: " + uid
                                + ", name: " + name
                                + ", email: " + email
                                + ", role: " + role);

                        // Skip admins
                        if ("Admin".equalsIgnoreCase(role)) {
                            System.out.println("Skipped Admin user: " + uid);
                            continue;
                        }

                        // Skip if any field is missing
                        if (name == null || email == null || role == null) {
                            System.out.println("Skipped incomplete user: " + uid);
                            continue;
                        }

                        // Add to list
                        userList.add(new UserModel(uid, name, email, role));
                    }

                    usersAdapter.notifyDataSetChanged();

                    // Optional: log total added users
                    System.out.println("Total users displayed: " + userList.size());
                })
                .addOnFailureListener(e -> {
                    System.out.println("Error loading users: " + e.getMessage());
                });
    }
}
