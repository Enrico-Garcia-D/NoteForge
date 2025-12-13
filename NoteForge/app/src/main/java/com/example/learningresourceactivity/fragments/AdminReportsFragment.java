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
import com.example.learningresourceactivity.adapters.ReportsAdapter;
import com.example.learningresourceactivity.models.ReportModel;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.QueryDocumentSnapshot;

import java.util.ArrayList;

public class AdminReportsFragment extends Fragment {

    private ReportsAdapter adapter;
    private ArrayList<ReportModel> list;
    private FirebaseFirestore db;
    private ProgressBar progressBar;
    private TextView tvEmpty;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater,
                             @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {

        View v = inflater.inflate(R.layout.fragment_admin_reports, container, false);

        RecyclerView rv = v.findViewById(R.id.recyclerReports);
        progressBar = v.findViewById(R.id.progressBarReports);
        tvEmpty = v.findViewById(R.id.tvEmptyReports);

        rv.setLayoutManager(new LinearLayoutManager(getContext()));
        list = new ArrayList<>();

        adapter = new ReportsAdapter(getContext(), list);
        rv.setAdapter(adapter);

        db = FirebaseFirestore.getInstance();
        loadReports();

        return v;
    }

    private void loadReports() {
        progressBar.setVisibility(View.VISIBLE);
        tvEmpty.setVisibility(View.GONE);

        db.collection("reports")
                .orderBy("timestamp", com.google.firebase.firestore.Query.Direction.DESCENDING)
                .get()
                .addOnSuccessListener(snapshot -> {
                    list.clear();
                    for (QueryDocumentSnapshot doc : snapshot) {
                        list.add(new ReportModel(
                                doc.getId(), // <-- store Firestore doc ID
                                doc.getString("title"),
                                doc.getString("reportedBy"),
                                doc.getString("reason"),
                                doc.getString("fileUrl"),
                                doc.getString("fileType")
                        ));
                    }
                    progressBar.setVisibility(View.GONE);
                    tvEmpty.setVisibility(list.isEmpty() ? View.VISIBLE : View.GONE);
                    adapter.notifyDataSetChanged();
                })
                .addOnFailureListener(e -> {
                    progressBar.setVisibility(View.GONE);
                    tvEmpty.setText("Failed to load reports");
                    tvEmpty.setVisibility(View.VISIBLE);
                });
    }
}
