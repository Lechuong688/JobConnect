package com.example.jobconnect.adapters;

import android.app.AlertDialog;
import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.cardview.widget.CardView;
import androidx.recyclerview.widget.RecyclerView;

import com.example.jobconnect.R;
import com.example.jobconnect.data.AppDatabase;
import com.example.jobconnect.models.UserModel;

import java.util.List;

public class UserAdapter extends RecyclerView.Adapter<UserAdapter.UserViewHolder> {

    public interface OnDeleteClickListener {
        void onDelete(UserModel user);
    }

    private final List<UserModel> userList;
    private final OnDeleteClickListener listener;
    private final Context context;

    public UserAdapter(Context context, List<UserModel> userList, OnDeleteClickListener listener) {
        this.context = context;
        this.userList = userList;
        this.listener = listener;
    }

    @NonNull
    @Override
    public UserViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_user_card, parent, false);
        return new UserViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull UserViewHolder holder, int position) {
        UserModel user = userList.get(position);
        holder.tvName.setText(user.getName());
        holder.tvEmail.setText(user.getEmail());
        holder.tvRole.setText("Vai trò: " + user.getRole());

        // Nút Xóa
        holder.btnDelete.setOnClickListener(v -> listener.onDelete(user));

        // Nút Phân quyền
        holder.btnChangeRole.setOnClickListener(v -> showRoleDialog(user));
    }

    private void showRoleDialog(UserModel user) {
        final String[] roles = {"admin", "employer", "user"};
        int checked = 0;
        for (int i = 0; i < roles.length; i++) {
            if (roles[i].equalsIgnoreCase(user.getRole())) {
                checked = i;
                break;
            }
        }

        new AlertDialog.Builder(context)
                .setTitle("Phân quyền cho " + user.getName())
                .setSingleChoiceItems(roles, checked, (dialog, which) -> {
                    user.setRole(roles[which]);
                    AppDatabase.getInstance(context).userDao().update(user);
                    notifyDataSetChanged();
                    Toast.makeText(context, "Cập nhật vai trò thành công!", Toast.LENGTH_SHORT).show();
                    dialog.dismiss();
                })
                .setNegativeButton("Hủy", null)
                .show();
    }

    @Override
    public int getItemCount() {
        return userList.size();
    }

    static class UserViewHolder extends RecyclerView.ViewHolder {
        TextView tvName, tvEmail, tvRole;
        Button btnDelete, btnChangeRole;
        CardView cardUser;

        UserViewHolder(@NonNull View itemView) {
            super(itemView);
            cardUser = itemView.findViewById(R.id.card_user);
            tvName = itemView.findViewById(R.id.tv_user_name);
            tvEmail = itemView.findViewById(R.id.tv_user_email);
            tvRole = itemView.findViewById(R.id.tv_user_role);
            btnDelete = itemView.findViewById(R.id.btn_delete_user);
            btnChangeRole = itemView.findViewById(R.id.btn_change_role); // 👈 thêm
        }
    }
}
