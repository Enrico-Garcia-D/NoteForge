package com.example.learningresourceactivity.adapters;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.learningresourceactivity.R;
import com.example.learningresourceactivity.models.UploadModel;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class UploadsAdapter extends RecyclerView.Adapter<UploadsAdapter.UploadHolder> {

    private final Context context;
    private final List<UploadModel> uploads;
    private final OnUploadClickListener listener;

    public interface OnUploadClickListener {
        void onUploadClick(UploadModel upload);
    }

    public UploadsAdapter(Context context, List<UploadModel> uploads, OnUploadClickListener listener) {
        this.context = context;
        this.uploads = uploads;
        this.listener = listener;
    }

    @NonNull
    @Override
    public UploadHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_upload, parent, false);
        return new UploadHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull UploadHolder holder, int position) {
        UploadModel upload = uploads.get(position);

        holder.txtFileName.setText(upload.getTitle());
        holder.txtFileType.setText(upload.getFileType());

        // Format date
        String date = new SimpleDateFormat("MMM dd, yyyy HH:mm", Locale.getDefault())
                .format(new Date(upload.getUploadedAt()));
        holder.txtUploadedAt.setText(date);

        holder.itemView.setOnClickListener(v -> listener.onUploadClick(upload));
    }

    @Override
    public int getItemCount() {
        return uploads.size();
    }

    static class UploadHolder extends RecyclerView.ViewHolder {

        TextView txtFileName, txtFileType, txtUploadedAt;

        public UploadHolder(@NonNull View itemView) {
            super(itemView);

            txtFileName = itemView.findViewById(R.id.txtFileName);
            txtFileType = itemView.findViewById(R.id.txtFileType);
            txtUploadedAt = itemView.findViewById(R.id.txtUploadedAt);
        }
    }
}
