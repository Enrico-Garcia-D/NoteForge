package com.example.learningresourceactivity.activities;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.learningresourceactivity.R;
import com.example.learningresourceactivity.adapters.UploadsAdapter;
import com.example.learningresourceactivity.models.UploadModel;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.EventListener;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.FirebaseFirestoreException;
import com.google.firebase.firestore.Query;
import com.google.firebase.firestore.QuerySnapshot;

import java.util.ArrayList;
import java.util.List;

public class ViewUploadsActivity extends AppCompatActivity {

    private FirebaseFirestore db;
    private List<UploadModel> uploadList;
    private UploadsAdapter adapter;
    private ProgressBar progressBar;
    private TextView tvEmpty;

    private String userId;

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_view_uploads);

        db = FirebaseFirestore.getInstance();
        uploadList = new ArrayList<>();

        RecyclerView recyclerView = findViewById(R.id.recyclerUploads);
        progressBar = findViewById(R.id.progressBarUploads);
        tvEmpty = findViewById(R.id.tvEmptyUploads);

        recyclerView.setLayoutManager(new LinearLayoutManager(this));

        adapter = new UploadsAdapter(this, uploadList, upload -> {
            Intent intent = new Intent(ViewUploadsActivity.this, PreviewActivity.class);
            intent.putExtra("fileUrl", upload.getFileUrl());
            intent.putExtra("fileType", upload.getFileType());
            intent.putExtra("fileName", upload.getTitle());
            startActivity(intent);
        });

        recyclerView.setAdapter(adapter);

        // Get userId passed from previous activity/fragment
        userId = getIntent().getStringExtra("userId");
        if (userId == null) {
            Toast.makeText(this, "No user selected.", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        loadUploads();
    }

    private void loadUploads() {
        progressBar.setVisibility(View.VISIBLE);
        tvEmpty.setVisibility(View.GONE);

        // Listen to resources uploaded by this specific user
        db.collection("resources")
                .whereEqualTo("uploaderId", userId)
                .orderBy("timestamp", Query.Direction.DESCENDING)
                .addSnapshotListener(new EventListener<QuerySnapshot>() {
                    @Override
                    public void onEvent(@Nullable QuerySnapshot snapshots, @Nullable FirebaseFirestoreException e) {
                        progressBar.setVisibility(View.GONE);
                        if (e != null) {
                            Toast.makeText(ViewUploadsActivity.this, "Error loading uploads: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                            return;
                        }

                        uploadList.clear();

                        if (snapshots != null && !snapshots.isEmpty()) {
                            for (DocumentSnapshot doc : snapshots) {
                                UploadModel upload = doc.toObject(UploadModel.class);
                                if (upload != null) uploadList.add(upload);
                            }
                            tvEmpty.setVisibility(View.GONE);
                        } else {
                            tvEmpty.setText("No uploads found for this user.");
                            tvEmpty.setVisibility(View.VISIBLE);
                        }

                        adapter.notifyDataSetChanged();
                    }
                });
    }
}
