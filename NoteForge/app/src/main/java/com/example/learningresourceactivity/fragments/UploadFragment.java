package com.example.learningresourceactivity.fragments;

import android.net.Uri;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.example.learningresourceactivity.R;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.storage.FirebaseStorage;
import com.google.firebase.storage.StorageReference;

import java.util.HashMap;
import java.util.Map;
import java.util.Objects;

public class UploadFragment extends Fragment {

    private EditText etTitle, etDescription, etSubject;
    private TextView tvFileName, tvProgressPercent;
    private ProgressBar progressBar;
    private Uri selectedFileUri;

    private FirebaseStorage storage;
    private FirebaseFirestore firestore;
    private FirebaseAuth auth;

    private String uploaderType = "student"; // default

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater,
                             @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {

        View view = inflater.inflate(R.layout.fragment_upload, container, false);

        etTitle = view.findViewById(R.id.etTitle);
        etDescription = view.findViewById(R.id.etDescription);
        etSubject = view.findViewById(R.id.etSubject);

        tvFileName = view.findViewById(R.id.tvFileName);
        tvProgressPercent = view.findViewById(R.id.tvProgressPercent);

        progressBar = view.findViewById(R.id.progressBar);

        Button btnSelectFile = view.findViewById(R.id.btnSelectFile);
        Button btnUploadFile = view.findViewById(R.id.btnUploadFile);

        storage = FirebaseStorage.getInstance();
        firestore = FirebaseFirestore.getInstance();
        auth = FirebaseAuth.getInstance();

        // Hide UI initially
        progressBar.setVisibility(View.GONE);
        tvProgressPercent.setVisibility(View.GONE);

        fetchUploaderType();

        btnSelectFile.setOnClickListener(v -> openFilePicker());
        btnUploadFile.setOnClickListener(v -> uploadSelectedFile());

        return view;
    }

    private void fetchUploaderType() {
        if (auth.getCurrentUser() != null) {
            String uid = auth.getCurrentUser().getUid();
            firestore.collection("users").document(uid)
                    .get()
                    .addOnSuccessListener(doc -> {
                        if (doc.exists() && doc.getString("role") != null) {
                            uploaderType = Objects.requireNonNull(doc.getString("role")).toLowerCase();
                        }
                    })
                    .addOnFailureListener(e -> uploaderType = "student");
        }
    }

    private void openFilePicker() {
        android.content.Intent intent = new android.content.Intent();
        intent.setType("*/*");
        intent.setAction(android.content.Intent.ACTION_GET_CONTENT);
        startActivityForResult(android.content.Intent.createChooser(intent, "Select File"), 101);
    }

    @Override
    public void onActivityResult(int requestCode, int resultCode, @Nullable android.content.Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode == 101 && data != null && data.getData() != null) {
            selectedFileUri = data.getData();
            tvFileName.setText("Selected: " + selectedFileUri.getLastPathSegment());
        }
    }

    private void uploadSelectedFile() {
        if (selectedFileUri == null) {
            Toast.makeText(getContext(), "Please select a file", Toast.LENGTH_SHORT).show();
            return;
        }

        String title = etTitle.getText().toString().trim();
        String description = etDescription.getText().toString().trim();
        String subject = etSubject.getText().toString().trim();

        if (title.isEmpty() || description.isEmpty() || subject.isEmpty()) {
            Toast.makeText(getContext(), "Please fill all fields", Toast.LENGTH_SHORT).show();
            return;
        }

        showUploadingUI(true);

        String uid = auth.getCurrentUser() != null ? auth.getCurrentUser().getUid() : "anonymous";
        String filename = System.currentTimeMillis() + "_" + title;

        StorageReference fileRef = storage.getReference()
                .child("uploads/" + uid + "/" + filename);

        fileRef.putFile(selectedFileUri)
                .addOnProgressListener(task -> {
                    double percent = 100.0 * task.getBytesTransferred() / task.getTotalByteCount();
                    int rounded = (int) percent;

                    progressBar.setProgress(rounded);
                    tvProgressPercent.setText(rounded + "%");
                })
                .addOnSuccessListener(taskSnapshot ->
                        fileRef.getDownloadUrl()
                                .addOnSuccessListener(url ->
                                        saveFileMetadata(url.toString(), title, description, subject, uid)
                                )
                                .addOnFailureListener(e ->
                                        handleFailure("Failed to get file URL: " + e.getMessage())
                                )
                )
                .addOnFailureListener(e ->
                        handleFailure("Upload failed: " + e.getMessage())
                );
    }

    private void saveFileMetadata(String fileUrl, String title, String description, String subject, String uploaderId) {
        String uploaderEmail = auth.getCurrentUser() != null
                ? auth.getCurrentUser().getEmail()
                : "Unknown";

        Map<String, Object> resourceData = new HashMap<>();
        resourceData.put("title", title);
        resourceData.put("description", description);
        resourceData.put("subject", subject);
        resourceData.put("fileUrl", fileUrl);
        resourceData.put("uploader", uploaderEmail);
        resourceData.put("uploaderId", uploaderId);
        resourceData.put("fileType", detectFileType(selectedFileUri));
        resourceData.put("uploaderType", uploaderType);
        resourceData.put("timestamp", System.currentTimeMillis());

        firestore.collection("resources")
                .add(resourceData)
                .addOnSuccessListener(docRef -> {
                    showUploadingUI(false);
                    Toast.makeText(getContext(), "File uploaded successfully", Toast.LENGTH_SHORT).show();

                    // CREATE NOTIFICATION FOR USER
                    saveNotificationToFirestore(
                            uploaderId,
                            "New Upload: " + title,
                            "Subject: " + subject
                    );

                    resetFields();
                })
                .addOnFailureListener(e ->
                        handleFailure("Failed to save metadata: " + e.getMessage())
                );
    }

    private String detectFileType(Uri uri) {
        if (uri == null) return "Unknown";

        String type = requireContext().getContentResolver().getType(uri);
        if (type != null) {
            if (type.contains("pdf")) return "PDF";
            if (type.contains("word")) return "DOCX";
            if (type.contains("presentation")) return "PPT";
            if (type.contains("image")) return "Image";
            if (type.contains("video")) return "Video";
        }

        String path = uri.getLastPathSegment();
        if (path != null && path.contains(".")) {
            String ext = path.substring(path.lastIndexOf(".") + 1).toLowerCase();
            switch (ext) {
                case "pdf": return "PDF";
                case "doc":
                case "docx": return "DOCX";
                case "ppt":
                case "pptx": return "PPT";
                case "jpg":
                case "jpeg":
                case "png": return "Image";
                case "mp4":
                case "mov": return "Video";
                default: return ext.toUpperCase();
            }
        }

        return "Unknown";
    }

    private void handleFailure(String message) {
        showUploadingUI(false);
        Toast.makeText(getContext(), message, Toast.LENGTH_SHORT).show();
    }

    private void showUploadingUI(boolean uploading) {
        if (uploading) {
            progressBar.setVisibility(View.VISIBLE);
            tvProgressPercent.setVisibility(View.VISIBLE);
            progressBar.setProgress(0);
            tvProgressPercent.setText("0%");
        } else {
            progressBar.setVisibility(View.GONE);
            tvProgressPercent.setVisibility(View.GONE);
        }
    }

    private void saveNotificationToFirestore(String userId, String title, String message) {
        long timestamp = System.currentTimeMillis();

        Map<String, Object> notif = new HashMap<>();
        notif.put("title", title);
        notif.put("message", message);
        notif.put("timestamp", timestamp);

        FirebaseFirestore.getInstance()
                .collection("users")
                .document(userId)
                .collection("notifications")
                .add(notif);
    }

    private void resetFields() {
        etTitle.setText("");
        etDescription.setText("");
        etSubject.setText("");
        tvFileName.setText("No file selected");
        selectedFileUri = null;
    }
}
