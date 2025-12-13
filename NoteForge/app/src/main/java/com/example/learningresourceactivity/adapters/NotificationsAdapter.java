package com.example.learningresourceactivity.adapters;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.learningresourceactivity.R;
import com.example.learningresourceactivity.models.NotificationsModel;

import java.util.List;

public class NotificationsAdapter extends RecyclerView.Adapter<NotificationsAdapter.ViewHolder> {

    private final List<NotificationsModel> list;

    public NotificationsAdapter(List<NotificationsModel> list) {
        this.list = list;
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        TextView notifTitle, notifMessage, notifDate;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            notifTitle = itemView.findViewById(R.id.notifTitle);
            notifMessage = itemView.findViewById(R.id.notifMessage);
            notifDate = itemView.findViewById(R.id.notifDate);
        }
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_notification, parent, false);
        return new ViewHolder(v);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        NotificationsModel model = list.get(position);

        holder.notifTitle.setText(model.getTitle());
        holder.notifMessage.setText(model.getMessage());

        long ts = model.getTimestamp();
        String formatted = ts != 0
                ? android.text.format.DateFormat.format("MMM dd, yyyy HH:mm", ts).toString()
                : "";

        holder.notifDate.setText(formatted);
    }

    @Override
    public int getItemCount() {
        return list.size();
    }
}
