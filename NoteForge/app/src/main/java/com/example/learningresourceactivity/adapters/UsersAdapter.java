package com.example.learningresourceactivity.adapters;

import android.app.Dialog;
import android.content.Context;
import android.content.Intent;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.cardview.widget.CardView;
import androidx.recyclerview.widget.RecyclerView;

import com.example.learningresourceactivity.R;
import com.example.learningresourceactivity.activities.ViewUploadsActivity;
import com.example.learningresourceactivity.models.UserModel;

import java.util.List;

public class UsersAdapter extends RecyclerView.Adapter<UsersAdapter.UserViewHolder> {

    private final List<UserModel> userList;
    private final Context context;

    public UsersAdapter(Context context, List<UserModel> userList) {
        this.context = context;
        this.userList = userList;
    }

    @NonNull
    @Override
    public UserViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_user, parent, false);
        return new UserViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull UserViewHolder holder, int position) {
        UserModel user = userList.get(position);

        holder.tvUserName.setText(user.getName());
        holder.tvUserRole.setText("Role: " + user.getRole());

        holder.cardView.setOnClickListener(v -> showManageUserDialog(user));
    }

    @Override
    public int getItemCount() {
        return userList.size();
    }

    static class UserViewHolder extends RecyclerView.ViewHolder {
        TextView tvUserName, tvUserRole;
        CardView cardView;

        public UserViewHolder(@NonNull View itemView) {
            super(itemView);
            cardView = (CardView) itemView;
            tvUserName = itemView.findViewById(R.id.tvUserName);
            tvUserRole = itemView.findViewById(R.id.tvUserRole);
        }
    }

    private void showManageUserDialog(UserModel user) {
        Dialog dialog = new Dialog(context);
        dialog.setContentView(R.layout.dialog_manage_user);
        dialog.setCancelable(true);

        TextView tvViewUploads = dialog.findViewById(R.id.tvViewUploads);
        TextView tvDeleteUser = dialog.findViewById(R.id.tvDeleteUser);

        tvViewUploads.setOnClickListener(v -> {
            Intent intent = new Intent(context, ViewUploadsActivity.class);
            intent.putExtra("userId", user.getUid());
            intent.putExtra("userName", user.getName());
            context.startActivity(intent);
            dialog.dismiss();
        });

        tvDeleteUser.setOnClickListener(v -> {
            Toast.makeText(context, "Delete " + user.getName(), Toast.LENGTH_SHORT).show();
            dialog.dismiss();
        });

        dialog.show();
    }
}
