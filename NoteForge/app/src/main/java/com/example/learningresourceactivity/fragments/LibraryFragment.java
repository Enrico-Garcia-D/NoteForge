package com.example.learningresourceactivity.fragments;

import android.app.AlertDialog;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.EditText;
import android.widget.ProgressBar;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.learningresourceactivity.R;
import com.example.learningresourceactivity.adapters.ResourceAdapter;
import com.example.learningresourceactivity.helpers.SimpleFilterListener;
import com.example.learningresourceactivity.models.ResourceItem;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.FieldValue;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.Query;
import com.google.firebase.firestore.DocumentSnapshot;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class LibraryFragment extends Fragment {

    private ProgressBar progressBar;
    private TextView tvEmpty;
    private EditText etSearch;
    private Spinner spinnerSubject, spinnerFileType, spinnerUploader;

    private FirebaseFirestore firestore;
    private List<ResourceItem> resourceList;
    private List<ResourceItem> filteredList;
    private ResourceAdapter adapter;

    private final List<String> subjectOptions = new ArrayList<>();
    private final List<String> fileTypeOptions = new ArrayList<>();
    private final List<String> uploaderOptions = new ArrayList<>();

    private ArrayAdapter<String> subjectAdapter;
    private ArrayAdapter<String> fileTypeAdapter;
    private ArrayAdapter<String> uploaderAdapter;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater,
                             @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {

        View view = inflater.inflate(R.layout.fragment_library, container, false);

        RecyclerView recyclerView = view.findViewById(R.id.recyclerResources);
        progressBar = view.findViewById(R.id.progressBar);
        tvEmpty = view.findViewById(R.id.tvEmpty);
        etSearch = view.findViewById(R.id.etSearch);

        spinnerSubject = view.findViewById(R.id.spinnerSubject);
        spinnerFileType = view.findViewById(R.id.spinnerFileType);
        spinnerUploader = view.findViewById(R.id.spinnerUploader);

        recyclerView.setLayoutManager(new LinearLayoutManager(getContext()));
        resourceList = new ArrayList<>();
        filteredList = new ArrayList<>();
        adapter = new ResourceAdapter(getContext(), filteredList, this::showReportDialog);
        recyclerView.setAdapter(adapter);

        firestore = FirebaseFirestore.getInstance();

        setupSpinners();
        setupFilters();
        loadResources();

        return view;
    }

    private void setupSpinners() {
        subjectOptions.add("All");
        fileTypeOptions.add("All");
        uploaderOptions.add("All");

        subjectAdapter = new ArrayAdapter<>(requireContext(),
                android.R.layout.simple_spinner_item, subjectOptions);
        fileTypeAdapter = new ArrayAdapter<>(requireContext(),
                android.R.layout.simple_spinner_item, fileTypeOptions);
        uploaderAdapter = new ArrayAdapter<>(requireContext(),
                android.R.layout.simple_spinner_item, uploaderOptions);

        subjectAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        fileTypeAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        uploaderAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);

        spinnerSubject.setAdapter(subjectAdapter);
        spinnerFileType.setAdapter(fileTypeAdapter);
        spinnerUploader.setAdapter(uploaderAdapter);
    }

    private void setupFilters() {
        etSearch.addTextChangedListener(new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
            @Override public void onTextChanged(CharSequence s, int start, int before, int count) { applyAllFilters(); }
            @Override public void afterTextChanged(Editable s) {}
        });

        spinnerSubject.setOnItemSelectedListener(new SimpleFilterListener(this::applyAllFilters));
        spinnerFileType.setOnItemSelectedListener(new SimpleFilterListener(this::applyAllFilters));
        spinnerUploader.setOnItemSelectedListener(new SimpleFilterListener(this::applyAllFilters));
    }

    @SuppressWarnings("unchecked")
    private void loadResources() {
        progressBar.setVisibility(View.VISIBLE);
        tvEmpty.setVisibility(View.GONE);

        firestore.collection("resources")
                .orderBy("timestamp", Query.Direction.DESCENDING)
                .get()
                .addOnSuccessListener(query -> {
                    progressBar.setVisibility(View.GONE);
                    resourceList.clear();

                    subjectOptions.clear(); subjectOptions.add("All");
                    fileTypeOptions.clear(); fileTypeOptions.add("All");
                    uploaderOptions.clear(); uploaderOptions.add("All");

                    for (DocumentSnapshot doc : query) {
                        ResourceItem item = doc.toObject(ResourceItem.class);
                        if (item != null) {
                            item.fileType = (item.fileType == null || item.fileType.trim().isEmpty() || item.fileType.equalsIgnoreCase("unknown"))
                                    ? capitalize(inferFileTypeFromUrl(item.fileUrl))
                                    : capitalize(item.fileType);
                            if (item.uploaderType != null && !item.uploaderType.trim().isEmpty())
                                item.uploaderType = capitalize(item.uploaderType);
                            if (item.subject != null && !item.subject.trim().isEmpty())
                                item.subject = capitalize(item.subject);

                            resourceList.add(item);

                            if (item.subject != null && !subjectOptions.contains(item.subject))
                                subjectOptions.add(item.subject);
                            if (item.fileType != null && !fileTypeOptions.contains(item.fileType))
                                fileTypeOptions.add(item.fileType);
                            if (item.uploaderType != null && !uploaderOptions.contains(item.uploaderType))
                                uploaderOptions.add(item.uploaderType);
                        }
                    }

                    subjectAdapter.notifyDataSetChanged();
                    fileTypeAdapter.notifyDataSetChanged();
                    uploaderAdapter.notifyDataSetChanged();

                    applyAllFilters();
                })
                .addOnFailureListener(e -> {
                    progressBar.setVisibility(View.GONE);
                    Toast.makeText(getContext(), "Failed to load resources: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                });
    }

    private String capitalize(String str) {
        if (str == null || str.isEmpty()) return str;
        return str.substring(0,1).toUpperCase() + str.substring(1).toLowerCase();
    }

    private String inferFileTypeFromUrl(String url) {
        if (url == null || url.trim().isEmpty()) return "Unknown";

        url = url.toLowerCase();
        if (url.endsWith(".pdf")) return "Pdf";
        if (url.endsWith(".doc") || url.endsWith(".docx")) return "Docx";
        if (url.endsWith(".ppt") || url.endsWith(".pptx")) return "Ppt";
        if (url.endsWith(".jpg") || url.endsWith(".jpeg") || url.endsWith(".png") || url.endsWith(".gif")) return "Image";
        if (url.endsWith(".mp4") || url.endsWith(".mov")) return "Video";

        return "Unknown";
    }

    private void applyAllFilters() {
        filteredList.clear();

        String search = etSearch.getText() != null ? etSearch.getText().toString().toLowerCase() : "";
        String selectedSubject = spinnerSubject.getSelectedItem() != null ? spinnerSubject.getSelectedItem().toString().toLowerCase() : "all";
        String selectedFileType = spinnerFileType.getSelectedItem() != null ? spinnerFileType.getSelectedItem().toString().toLowerCase() : "all";
        String selectedUploader = spinnerUploader.getSelectedItem() != null ? spinnerUploader.getSelectedItem().toString().toLowerCase() : "all";

        for (ResourceItem item : resourceList) {
            String title = item.title != null ? item.title.toLowerCase() : "";
            String subject = item.subject != null ? item.subject.toLowerCase() : "";
            String uploader = item.uploaderType != null ? item.uploaderType.toLowerCase() : "";
            String fileType = item.fileType != null ? item.fileType.toLowerCase() : "";

            boolean matchSearch = search.isEmpty() || title.contains(search) || subject.contains(search) || uploader.contains(search);
            boolean matchSubject = selectedSubject.equals("all") || subject.equals(selectedSubject);
            boolean matchFileType = selectedFileType.equals("all") || fileType.equals(selectedFileType);
            boolean matchUploader = selectedUploader.equals("all") || uploader.equals(selectedUploader);

            if (matchSearch && matchSubject && matchFileType && matchUploader)
                filteredList.add(item);
        }

        adapter.notifyDataSetChanged();
        tvEmpty.setVisibility(filteredList.isEmpty() ? View.VISIBLE : View.GONE);
    }

    // ================= REPORT DIALOG =================
    private void showReportDialog(ResourceItem item) {
        View dialogView = LayoutInflater.from(getContext())
                .inflate(R.layout.dialog_report_file, null);
        EditText etReason = dialogView.findViewById(R.id.etReason);

        AlertDialog dialog = new AlertDialog.Builder(getContext())
                .setView(dialogView)
                .setCancelable(false)
                .create();

        dialog.show();

        // Add buttons manually
        dialog.getWindow().findViewById(R.id.btnSubmit).setOnClickListener(v -> {
            String reason = etReason.getText().toString().trim();
            if (!reason.isEmpty()) {
                submitReport(item, reason);
                dialog.dismiss();
            }
        });

        dialog.getWindow().findViewById(R.id.btnCancel).setOnClickListener(v -> dialog.dismiss());

        // Disable Submit initially
        dialog.getWindow().findViewById(R.id.btnSubmit).setEnabled(false);

        // Enable Submit only when user types
        etReason.addTextChangedListener(new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
            @Override public void onTextChanged(CharSequence s, int start, int before, int count) {
                dialog.getWindow().findViewById(R.id.btnSubmit).setEnabled(s.toString().trim().length() > 0);
            }
            @Override public void afterTextChanged(Editable s) {}
        });
    }

    private void submitReport(ResourceItem item, String reason) {
        FirebaseFirestore db = FirebaseFirestore.getInstance();
        Map<String, Object> report = new HashMap<>();
        report.put("title", item.title);
        report.put("reportedBy", FirebaseAuth.getInstance().getCurrentUser().getEmail());
        report.put("reason", reason);
        report.put("fileUrl", item.fileUrl);
        report.put("fileType", item.fileType);
        report.put("timestamp", FieldValue.serverTimestamp());

        db.collection("reports").add(report)
                .addOnSuccessListener(r -> Toast.makeText(getContext(), "Report submitted", Toast.LENGTH_SHORT).show())
                .addOnFailureListener(e -> Toast.makeText(getContext(), "Failed to submit report", Toast.LENGTH_SHORT).show());
    }
}
