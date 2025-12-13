package com.example.learningresourceactivity.fragments;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ProgressBar;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.learningresourceactivity.R;
import com.example.learningresourceactivity.adapters.NotificationsAdapter;
import com.example.learningresourceactivity.models.NotificationsModel;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.Query;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.Locale;

public class NotificationsFragment extends Fragment {

    private NotificationsAdapter adapter;
    private ArrayList<NotificationsModel> notifList;
    private FirebaseFirestore db;
    private String userId;

    private ProgressBar progressBar;
    private TextView tvEmpty;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater,
                             @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {

        View view = inflater.inflate(R.layout.fragment_notifications, container, false);

        RecyclerView recyclerView = view.findViewById(R.id.notifRecycler);
        recyclerView.setLayoutManager(new LinearLayoutManager(getContext()));

        progressBar = view.findViewById(R.id.progressBarNotifications);
        tvEmpty = view.findViewById(R.id.tvEmptyNotifications);

        notifList = new ArrayList<>();
        adapter = new NotificationsAdapter(notifList);
        recyclerView.setAdapter(adapter);

        db = FirebaseFirestore.getInstance();
        userId = FirebaseAuth.getInstance().getCurrentUser().getUid();

        loadNotifications();

        return view;
    }

    private void loadNotifications() {
        progressBar.setVisibility(View.VISIBLE);
        tvEmpty.setVisibility(View.GONE);

        db.collection("users")
                .document(userId)
                .collection("notifications")
                .orderBy("timestamp", Query.Direction.DESCENDING)
                .addSnapshotListener((value, error) -> {
                    progressBar.setVisibility(View.GONE);
                    notifList.clear();

                    if (error != null) {
                        tvEmpty.setText("Error loading notifications: " + error.getMessage());
                        tvEmpty.setVisibility(View.VISIBLE);
                        return;
                    }

                    if (value != null && !value.isEmpty()) {
                        for (var doc : value) {
                            String title = doc.getString("title") != null ? doc.getString("title") : "No Title";
                            String message = doc.getString("message") != null ? doc.getString("message") : "";
                            long ts = doc.contains("timestamp") ? doc.getLong("timestamp") : 0;

                            String formatted = ts != 0
                                    ? new SimpleDateFormat("MMM dd, yyyy HH:mm", Locale.getDefault())
                                    .format(new Date(ts))
                                    : "";

                            NotificationsModel model = new NotificationsModel(title, message, ts);
                            notifList.add(model);
                        }
                        tvEmpty.setVisibility(View.GONE);
                    } else {
                        tvEmpty.setText("No notifications available.");
                        tvEmpty.setVisibility(View.VISIBLE);
                    }

                    adapter.notifyDataSetChanged();
                });
    }
}
