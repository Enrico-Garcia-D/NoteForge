package com.example.learningresourceactivity.adapters;

import android.content.Context;
import android.content.Intent;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.learningresourceactivity.R;
import com.example.learningresourceactivity.activities.PreviewActivity;
import com.example.learningresourceactivity.models.ReportModel;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.storage.FirebaseStorage;

import java.util.List;

public class ReportsAdapter extends RecyclerView.Adapter<ReportsAdapter.ReportViewHolder> {

    private final List<ReportModel> list;
    private final Context context;

    public ReportsAdapter(Context context, List<ReportModel> list) {
        this.context = context;
        this.list = list;
    }

    @NonNull
    @Override
    public ReportViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(context).inflate(R.layout.item_report, parent, false);
        return new ReportViewHolder(v);
    }

    @Override
    public void onBindViewHolder(@NonNull ReportViewHolder holder, int position) {
        ReportModel r = list.get(position);

        holder.tvTitle.setText(r.getTitle());
        holder.tvReportedBy.setText("Reported by: " + r.getReportedBy());
        holder.tvReason.setText("Reason: " + (r.getReason() != null ? r.getReason() : "N/A"));

        holder.tvResolve.setOnClickListener(v -> {
            // Open preview
            if (r.getFileUrl() != null && !r.getFileUrl().isEmpty()) {
                Intent i = new Intent(context, PreviewActivity.class);
                i.putExtra("fileUrl", r.getFileUrl());
                i.putExtra("fileName", r.getTitle());
                i.putExtra("fileType", r.getFileType());
                context.startActivity(i);
            }
        });

        holder.ivDelete.setOnClickListener(v -> {
            if (r.getFileUrl() != null && !r.getFileUrl().isEmpty()) {
                // Delete from Firebase Storage
                try {
                    FirebaseStorage.getInstance().getReferenceFromUrl(r.getFileUrl())
                            .delete()
                            .addOnSuccessListener(aVoid -> deleteReportFromFirestore(r, holder))
                            .addOnFailureListener(e ->
                                    Toast.makeText(context, "Failed to delete file: " + e.getMessage(), Toast.LENGTH_SHORT).show()
                            );
                } catch (IllegalArgumentException e) {
                    Toast.makeText(context, "Invalid file URL", Toast.LENGTH_SHORT).show();
                    deleteReportFromFirestore(r, holder);
                }
            } else {
                deleteReportFromFirestore(r, holder);
            }
        });
    }

    private void deleteReportFromFirestore(ReportModel r, ReportViewHolder holder) {
        FirebaseFirestore.getInstance().collection("reports")
                .document(r.getId())
                .delete()
                .addOnSuccessListener(d -> {
                    Toast.makeText(context, "Report deleted", Toast.LENGTH_SHORT).show();
                    int pos = holder.getAdapterPosition();
                    list.remove(pos);
                    notifyItemRemoved(pos);
                })
                .addOnFailureListener(e ->
                        Toast.makeText(context, "Failed to delete report: " + e.getMessage(), Toast.LENGTH_SHORT).show()
                );
    }

    @Override
    public int getItemCount() {
        return list.size();
    }

    static class ReportViewHolder extends RecyclerView.ViewHolder {
        TextView tvTitle, tvReportedBy, tvReason, tvResolve;
        ImageView ivIcon, ivDelete;

        public ReportViewHolder(@NonNull View v) {
            super(v);
            tvTitle = v.findViewById(R.id.tvReportTitle);
            tvReportedBy = v.findViewById(R.id.tvReportedBy);
            tvReason = v.findViewById(R.id.tvReason);
            tvResolve = v.findViewById(R.id.tvResolve);
            ivIcon = v.findViewById(R.id.ivReportIcon);
            ivDelete = v.findViewById(R.id.ivDelete);
        }
    }
}
