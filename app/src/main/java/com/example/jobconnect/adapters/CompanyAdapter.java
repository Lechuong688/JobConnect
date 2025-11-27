package com.example.jobconnect.adapters;

import android.content.Context;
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
import androidx.cardview.widget.CardView;
import androidx.recyclerview.widget.RecyclerView;

import com.example.jobconnect.R;
import com.example.jobconnect.data.AppDatabase;
import com.example.jobconnect.models.CompanyModel;
import com.example.jobconnect.models.SavedCompanyModel;

import java.util.List;

public class CompanyAdapter extends RecyclerView.Adapter<CompanyAdapter.ViewHolder> {

    private List<CompanyModel> companyList;

    // ==============================
    // CALLBACK INTERFACES
    // ==============================
    public interface OnViewListener { void onView(CompanyModel company); }
    public interface OnEditListener { void onEdit(CompanyModel company); }
    public interface OnDeleteListener { void onDelete(CompanyModel company); }
    public interface OnSaveListener { void onSave(CompanyModel company); }

    private OnViewListener viewListener;
    private OnEditListener editListener;
    private OnDeleteListener deleteListener;
    private OnSaveListener saveListener;

    private final boolean isSavedList;

    // Constructor đầy đủ 6 tham số
    public CompanyAdapter(
            List<CompanyModel> companyList,
            OnViewListener viewListener,
            OnEditListener editListener,
            OnDeleteListener deleteListener,
            OnSaveListener saveListener,
            boolean isSavedList
    ) {
        this.companyList = companyList;
        this.viewListener = viewListener;
        this.editListener = editListener;
        this.deleteListener = deleteListener;
        this.saveListener = saveListener;
        this.isSavedList = isSavedList;
    }

    public void updateList(List<CompanyModel> newList) {
        this.companyList = newList;
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public CompanyAdapter.ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_company_card, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull CompanyAdapter.ViewHolder holder, int position) {

        CompanyModel company = companyList.get(position);
        Context context = holder.itemView.getContext();

        holder.tvName.setText(company.getName());
        holder.tvField.setText("Lĩnh vực: " + company.getField());
        holder.tvAddress.setText("Địa chỉ: " + company.getAddress());

        // ======================
        // LOAD LOGO
        // ======================
        if (company.getLogoUri() != null && !company.getLogoUri().isEmpty()) {
            try {
                Uri uri = Uri.parse(company.getLogoUri());
                Bitmap bitmap = MediaStore.Images.Media.getBitmap(
                        context.getContentResolver(), uri);
                holder.imgLogo.setImageBitmap(bitmap);
            } catch (Exception e) {
                holder.imgLogo.setImageResource(R.drawable.ic_company_default);
            }
        } else {
            holder.imgLogo.setImageResource(R.drawable.ic_company_default);
        }

        // ======================
        // CHECK USER ROLE
        // ======================
        SharedPreferences prefs = context.getSharedPreferences("UserSession", Context.MODE_PRIVATE);
        String role = prefs.getString("role", "user");
        int userId = prefs.getInt("userId", -1);

        boolean canEdit = role.equals("admin") || role.equals("employer");

        if (canEdit) {
            holder.btnEdit.setVisibility(View.VISIBLE);
            holder.btnDelete.setVisibility(View.VISIBLE);
            holder.btnSave.setVisibility(View.GONE);
        } else {
            holder.btnEdit.setVisibility(View.GONE);
            holder.btnDelete.setVisibility(View.GONE);
            holder.btnSave.setVisibility(View.VISIBLE);
        }

        // ======================
        // CHECK SAVED STATE
        // ======================
        boolean isSaved =
                userId != -1 &&
                        AppDatabase.getInstance(context)
                                .savedCompanyDao()
                                .isSaved(userId, company.getId()) > 0;

        holder.btnSave.setImageResource(
                isSaved ? R.drawable.ic_bookmark_filled : R.drawable.ic_bookmark_outline
        );

        // ======================
        // SAVE / UNSAVE CLICK
        // ======================
        holder.btnSave.setOnClickListener(v -> {
            if (saveListener != null) {
                saveListener.onSave(company);
            }

            // update icon immediately
            boolean nowSaved =
                    AppDatabase.getInstance(context)
                            .savedCompanyDao()
                            .isSaved(userId, company.getId()) > 0;

            holder.btnSave.setImageResource(
                    nowSaved ? R.drawable.ic_bookmark_filled : R.drawable.ic_bookmark_outline
            );

            // Nếu ở SavedCompaniesActivity → xóa khỏi list
            if (!nowSaved && isSavedList) {
                companyList.remove(position);
                notifyItemRemoved(position);
            }
        });

        // ======================
        // VIEW / EDIT / DELETE
        // ======================
        holder.card.setOnClickListener(v -> {
            if (viewListener != null) viewListener.onView(company);
        });

        holder.btnEdit.setOnClickListener(v -> {
            if (editListener != null) editListener.onEdit(company);
        });

        holder.btnDelete.setOnClickListener(v -> {
            if (deleteListener != null) deleteListener.onDelete(company);
        });
    }

    @Override
    public int getItemCount() {
        return companyList.size();
    }

    // ==============================
    // VIEW HOLDER
    // ==============================
    public static class ViewHolder extends RecyclerView.ViewHolder {

        TextView tvName, tvField, tvAddress;
        ImageView imgLogo, btnEdit, btnDelete, btnSave;
        CardView card;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);

            tvName = itemView.findViewById(R.id.tv_company_name);
            tvField = itemView.findViewById(R.id.tv_company_field);
            tvAddress = itemView.findViewById(R.id.tv_company_address);

            imgLogo = itemView.findViewById(R.id.img_company_logo);

            btnEdit = itemView.findViewById(R.id.btn_edit);
            btnDelete = itemView.findViewById(R.id.btn_delete);
            btnSave = itemView.findViewById(R.id.btn_save_company);

            card = (CardView) itemView;
        }
    }
}
