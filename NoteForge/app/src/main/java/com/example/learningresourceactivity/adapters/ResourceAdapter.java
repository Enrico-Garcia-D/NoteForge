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
import androidx.cardview.widget.CardView;
import androidx.recyclerview.widget.RecyclerView;

import com.example.learningresourceactivity.R;
import com.example.learningresourceactivity.activities.PreviewActivity;
import com.example.learningresourceactivity.models.ResourceItem;
import com.google.firebase.storage.FirebaseStorage;
import com.google.firebase.storage.StorageReference;

import java.util.List;

public class ResourceAdapter extends RecyclerView.Adapter<ResourceAdapter.ViewHolder> {

    public interface OnReportClickListener {
        void onReportClick(ResourceItem item);
    }

    private final List<ResourceItem> list;
    private final Context context;
    private final OnReportClickListener reportClickListener;

    public ResourceAdapter(Context ctx, List<ResourceItem> list, OnReportClickListener listener) {
        this.context = ctx;
        this.list = list;
        this.reportClickListener = listener;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        return new ViewHolder(LayoutInflater.from(context).inflate(R.layout.resource_item, parent, false));
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        ResourceItem item = list.get(position);

        holder.tvTitle.setText(item.title != null ? item.title : "No Title");
        holder.tvSubject.setText("Subject: " + (item.subject != null ? item.subject : "N/A"));
        holder.tvUploader.setText("Uploaded by: " + (item.uploader != null ? item.uploader : "Unknown"));
        holder.tvUploaderType.setText("Uploader Type: " + (item.uploaderType != null ? item.uploaderType : "Unknown"));

        String fileType = item.fileType != null ? item.fileType.toLowerCase() : "unknown";
        holder.tvFileType.setText(fileType.toUpperCase());
        holder.ivFileIcon.setImageResource(getIconForFileType(fileType));

        // Preview file
        holder.card.setOnClickListener(v -> openPreview(item, fileType));

        // Report click
        holder.ivReport.setOnClickListener(v -> {
            if (reportClickListener != null) reportClickListener.onReportClick(item);
        });
    }

    private void openPreview(ResourceItem item, String fileType) {
        if (item.fileUrl == null || item.fileUrl.isEmpty()) {
            Toast.makeText(context, "File URL is empty", Toast.LENGTH_SHORT).show();
            return;
        }
        try {
            StorageReference ref = FirebaseStorage.getInstance().getReferenceFromUrl(item.fileUrl);
            ref.getDownloadUrl().addOnSuccessListener(uri -> {
                Intent i = new Intent(context, PreviewActivity.class);
                i.putExtra("fileUrl", uri.toString());
                i.putExtra("fileName", (item.title != null ? item.title : "resource") + "." + fileType);
                i.putExtra("fileType", fileType);
                context.startActivity(i);
            }).addOnFailureListener(e -> Toast.makeText(context, "Failed to fetch file", Toast.LENGTH_SHORT).show());
        } catch (Exception e) {
            Toast.makeText(context, "Invalid file URL", Toast.LENGTH_SHORT).show();
        }
    }

    private int getIconForFileType(String type) {
        switch (type) {
            case "pdf": return R.drawable.ic_pdf;
            case "doc":
            case "docx": return R.drawable.ic_docs;
            case "ppt":
            case "pptx": return R.drawable.ic_ppt;
            case "jpg":
            case "jpeg":
            case "png":
            case "gif": return R.drawable.ic_image;
            case "mp4":
            case "mov": return R.drawable.ic_video;
            default: return R.drawable.ic_file;
        }
    }

    @Override
    public int getItemCount() { return list.size(); }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        CardView card;
        TextView tvTitle, tvSubject, tvUploader, tvFileType, tvUploaderType;
        ImageView ivFileIcon, ivReport;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            card = (CardView) itemView;
            tvTitle = itemView.findViewById(R.id.tvTitle);
            tvSubject = itemView.findViewById(R.id.tvSubject);
            tvUploader = itemView.findViewById(R.id.tvUploader);
            tvFileType = itemView.findViewById(R.id.tvFileType);
            tvUploaderType = itemView.findViewById(R.id.tvUploaderType);
            ivFileIcon = itemView.findViewById(R.id.ivFileIcon);
            ivReport = itemView.findViewById(R.id.btnReport);
        }
    }
}
