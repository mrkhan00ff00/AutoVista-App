package com.automarket.app.adapters;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.automarket.app.R;
import com.automarket.app.models.User;
import com.automarket.app.utils.FormatUtils;
import com.google.android.material.button.MaterialButton;

import java.util.List;

public class AdminUserAdapter extends RecyclerView.Adapter<AdminUserAdapter.UserViewHolder> {

    public interface OnUserToggleListener {
        void onToggleActive(User user);
    }

    private final Context context;
    private final List<User> users;
    private final OnUserToggleListener listener;

    public AdminUserAdapter(Context context, List<User> users, OnUserToggleListener listener) {
        this.context = context;
        this.users = users;
        this.listener = listener;
    }

    @NonNull
    @Override
    public UserViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_admin_user, parent, false);
        return new UserViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull UserViewHolder holder, int position) {
        User u = users.get(position);
        holder.tvName.setText(u.getFullName());
        holder.tvEmail.setText(u.getEmail() + " • " + u.getRole());
        holder.tvMeta.setText(u.getCity() != null && !u.getCity().isEmpty() ? u.getCity() : "Pakistan");
        FormatUtils.styleStatusBadge(context, holder.tvStatus, u.isActive() ? "Active" : "Suspended");
        FormatUtils.loadUserAvatar(context, holder.ivAvatar, u.getAvatarUri(), u.getRole());

        if (User.ROLE_ADMIN.equals(u.getRole())) {
            holder.btnToggle.setVisibility(View.GONE);
        } else {
            holder.btnToggle.setVisibility(View.VISIBLE);
            holder.btnToggle.setText(u.isActive() ? "Deactivate" : "Activate");
            holder.btnToggle.setOnClickListener(v -> listener.onToggleActive(u));
        }
    }

    @Override
    public int getItemCount() {
        return users.size();
    }

    static class UserViewHolder extends RecyclerView.ViewHolder {
        final ImageView ivAvatar;
        final TextView tvName;
        final TextView tvEmail;
        final TextView tvStatus;
        final TextView tvMeta;
        final MaterialButton btnToggle;

        UserViewHolder(@NonNull View itemView) {
            super(itemView);
            ivAvatar = itemView.findViewById(R.id.ivAdminUserAvatar);
            tvName = itemView.findViewById(R.id.tvAdminUserName);
            tvEmail = itemView.findViewById(R.id.tvAdminUserEmail);
            tvStatus = itemView.findViewById(R.id.tvAdminUserStatus);
            tvMeta = itemView.findViewById(R.id.tvAdminUserMeta);
            btnToggle = itemView.findViewById(R.id.btnToggleUserActive);
        }
    }
}
