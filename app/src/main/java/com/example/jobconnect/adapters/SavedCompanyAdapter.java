package com.example.jobconnect.adapters;

import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.graphics.Bitmap;
import android.net.Uri;
import android.provider.MediaStore;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.jobconnect.CompanyDetailActivity;
import com.example.jobconnect.R;
import com.example.jobconnect.data.AppDatabase;
import com.example.jobconnect.models.SavedCompanyModel;

import java.util.List;

public class SavedCompanyAdapter extends RecyclerView.Adapter<SavedCompanyAdapter.Holder> {

    private List<SavedCompanyModel> list;

    public SavedCompanyAdapter(List<SavedCompanyModel> list) {
        this.list = list;
    }

    @NonNull
    @Override
    public Holder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_company_card, parent, false);
        return new Holder(v);
    }

    @Override
    public void onBindViewHolder(@NonNull Holder h, int pos) {
        SavedCompanyModel c = list.get(pos);
        Context ctx = h.itemView.getContext();

        h.tvName.setText(c.getName());
        h.tvField.setText(c.getField());

        // Load logo
        if (c.getLogoUri() != null && !c.getLogoUri().isEmpty()) {
            try {
                Bitmap bmp = MediaStore.Images.Media.getBitmap(
                        ctx.getContentResolver(),
                        Uri.parse(c.getLogoUri())
                );
                h.imgLogo.setImageBitmap(bmp);
            } catch (Exception e) {
                h.imgLogo.setImageResource(R.drawable.ic_company_default);
            }
        }

        // ================================
        // ROLE → ẨN HIỆN NÚT
        // ================================
        SharedPreferences pref = ctx.getSharedPreferences("UserSession", Context.MODE_PRIVATE);
        String role = pref.getString("role", "user");
        boolean isUser = role.equals("user");

        if (isUser) {
            // user → chỉ bookmark
            h.btnEdit.setVisibility(View.GONE);
            h.btnDelete.setVisibility(View.GONE);

            h.btnSave.setVisibility(View.VISIBLE);
            h.btnSave.setImageResource(R.drawable.ic_bookmark_filled);

            // UNSAVE
            h.btnSave.setOnClickListener(v -> {
                int userId = pref.getInt("userId", -1);
                AppDatabase.getInstance(ctx)
                        .savedCompanyDao()
                        .unsave(userId, c.getCompanyId());

                list.remove(pos);
                notifyItemRemoved(pos);
                notifyItemRangeChanged(pos, list.size());
            });

        } else {
            // admin / employer → có edit/delete
            h.btnEdit.setVisibility(View.VISIBLE);
            h.btnDelete.setVisibility(View.VISIBLE);

            h.btnSave.setVisibility(View.GONE);
        }

        // OPEN DETAIL
        h.itemView.setOnClickListener(v -> {
            Intent i = new Intent(ctx, CompanyDetailActivity.class);
            i.putExtra("company_id", c.getCompanyId());
            ctx.startActivity(i);
        });
    }

    @Override
    public int getItemCount() {
        return list.size();
    }

    static class Holder extends RecyclerView.ViewHolder {

        ImageView imgLogo, btnSave, btnEdit, btnDelete;
        TextView tvName, tvField;

        Holder(@NonNull View v) {
            super(v);
            imgLogo = v.findViewById(R.id.img_company_logo);
            tvName = v.findViewById(R.id.tv_company_name);
            tvField = v.findViewById(R.id.tv_company_field);

            btnSave = v.findViewById(R.id.btn_save_company);
            btnEdit = v.findViewById(R.id.btn_edit);
            btnDelete = v.findViewById(R.id.btn_delete);
        }
    }
}

