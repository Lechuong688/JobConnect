package com.example.jobconnect.adapters;

import android.content.Context;
import android.content.SharedPreferences;
import android.net.Uri;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.jobconnect.R;
import com.example.jobconnect.data.AppDatabase;
import com.example.jobconnect.models.CompanyModel;
import com.example.jobconnect.models.JobModel;
import com.example.jobconnect.models.SavedJobModel;

import java.util.List;
import java.util.concurrent.TimeUnit;

public class JobAdapter extends RecyclerView.Adapter<JobAdapter.JobViewHolder> {

    public interface JobActionListener {
        void onView(JobModel job);
        void onEdit(JobModel job);
        void onDelete(JobModel job);
    }

    public interface UnsaveListener {
        void onUnsave(int jobId);
    }

    private final List<JobModel> jobList;
    private final Context context;
    private final JobActionListener listener;
    private final UnsaveListener unsaveListener;

    // Constructor cho các màn khác (KHÔNG UNSAVE)
    public JobAdapter(Context context, List<JobModel> jobList, JobActionListener listener) {
        this.context = context;
        this.jobList = jobList;
        this.listener = listener;
        this.unsaveListener = null;
    }

    // Constructor dành cho SavedJobsActivity (CÓ UNSAVE)
    public JobAdapter(Context context, List<JobModel> jobList,
                      JobActionListener listener, UnsaveListener unsaveListener) {
        this.context = context;
        this.jobList = jobList;
        this.listener = listener;
        this.unsaveListener = unsaveListener;
    }

    @NonNull
    @Override
    public JobViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context)
                .inflate(R.layout.item_jobcard, parent, false);
        return new JobViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull JobViewHolder holder, int position) {
        JobModel job = jobList.get(position);

        holder.tvJobTitle.setText(job.getTitle());
        holder.tvCompanyName.setText(job.getCompanyName());
        holder.tvSalary.setText(job.getSalary());
        holder.tvLocation.setText(job.getLocation());
        holder.tvPostedTime.setText(formatPostedTime(job.getPostedDate()));

        setTags(holder, job.getTags());

        // Logo
        CompanyModel company = AppDatabase.getInstance(context)
                .companyDao()
                .getById(job.getCompanyId());

        if (company != null && company.getLogoUri() != null) {
            try {
                holder.imgCompanyLogo.setImageURI(Uri.parse(company.getLogoUri()));
            } catch (Exception e) {
                holder.imgCompanyLogo.setImageResource(R.drawable.ic_company_default);
            }
        } else {
            holder.imgCompanyLogo.setImageResource(R.drawable.ic_company_default);
        }

        // Role
        SharedPreferences prefs = context.getSharedPreferences("UserSession", Context.MODE_PRIVATE);
        String role = prefs.getString("role", "user");
        boolean canManage = role.equals("admin") || role.equals("employer");

        holder.btnEdit.setVisibility(canManage ? View.VISIBLE : View.GONE);
        holder.btnDelete.setVisibility(canManage ? View.VISIBLE : View.GONE);

        // Bookmark (saved?)
        int userId = prefs.getInt("userId", -1);
        boolean isSaved = userId != -1 &&
                AppDatabase.getInstance(context).savedJobDao().isSaved(userId, job.getId()) > 0;

        holder.btnBookmark.setImageResource(
                isSaved ? R.drawable.ic_bookmark_filled : R.drawable.ic_bookmark_outline
        );

        // ======================
        // HANDLE SAVE / UNSAVE
        // ======================
        holder.btnBookmark.setOnClickListener(v -> {
            int uid = prefs.getInt("userId", -1);
            if (uid == -1) {
                Toast.makeText(context, "Bạn cần đăng nhập để lưu công việc!", Toast.LENGTH_SHORT).show();
                return;
            }
            if (!role.equals("user")) {
                Toast.makeText(context, "Chỉ ứng viên mới có thể lưu công việc!", Toast.LENGTH_SHORT).show();
                return;
            }

            int exist = AppDatabase.getInstance(context).savedJobDao().isSaved(uid, job.getId());

            if (exist > 0) {
                // UNSAVE
                AppDatabase.getInstance(context).savedJobDao().delete(uid, job.getId());
                holder.btnBookmark.setImageResource(R.drawable.ic_bookmark_outline);

                if (unsaveListener != null) {
                    unsaveListener.onUnsave(job.getId());
                }

            } else {
                // SAVE
                SavedJobModel save = new SavedJobModel(
                        uid, job.getId(), job.getTitle(),
                        job.getCompanyName(), job.getSalary(), job.getLocation()
                );
                AppDatabase.getInstance(context).savedJobDao().insert(save);
                holder.btnBookmark.setImageResource(R.drawable.ic_bookmark_filled);
            }
        });

        // ACTION HANDLERS
        holder.itemView.setOnClickListener(v -> listener.onView(job));
        holder.btnEdit.setOnClickListener(v -> listener.onEdit(job));
        holder.btnDelete.setOnClickListener(v -> listener.onDelete(job));
    }

    @Override
    public int getItemCount() {
        return jobList.size();
    }


    private String formatPostedTime(long postedMillis) {
        if (postedMillis <= 0) return "";
        long diff = System.currentTimeMillis() - postedMillis;
        long days = TimeUnit.MILLISECONDS.toDays(diff);

        if (days == 0) return "Đăng hôm nay";
        if (days == 1) return "Đăng 1 ngày trước";
        if (days < 7) return "Đăng " + days + " ngày trước";

        long weeks = days / 7;
        if (days < 30) return "Đăng " + weeks + " tuần trước";

        long months = days / 30;
        return "Đăng " + months + " tháng trước";
    }

    private void setTags(JobViewHolder h, String tagsCsv) {
        h.tvChip1.setVisibility(View.GONE);
        h.tvChip2.setVisibility(View.GONE);
        h.tvChip3.setVisibility(View.GONE);

        if (tagsCsv == null || tagsCsv.isEmpty()) return;

        String[] arr = tagsCsv.split(",");
        if (arr.length > 0) { h.tvChip1.setText(arr[0].trim()); h.tvChip1.setVisibility(View.VISIBLE); }
        if (arr.length > 1) { h.tvChip2.setText(arr[1].trim()); h.tvChip2.setVisibility(View.VISIBLE); }
        if (arr.length > 2) { h.tvChip3.setText(arr[2].trim()); h.tvChip3.setVisibility(View.VISIBLE); }
    }

    static class JobViewHolder extends RecyclerView.ViewHolder {
        ImageView imgCompanyLogo, btnBookmark, btnEdit, btnDelete;
        TextView tvJobTitle, tvCompanyName, tvSalary, tvLocation, tvPostedTime;
        TextView tvChip1, tvChip2, tvChip3;

        JobViewHolder(@NonNull View v) {
            super(v);
            imgCompanyLogo = v.findViewById(R.id.img_company_logo);
            btnBookmark = v.findViewById(R.id.btn_bookmark_item);
            btnEdit = v.findViewById(R.id.btn_edit_job);
            btnDelete = v.findViewById(R.id.btn_delete_job);

            tvJobTitle = v.findViewById(R.id.tv_job_title_item);
            tvCompanyName = v.findViewById(R.id.tv_company_name_item);
            tvSalary = v.findViewById(R.id.tv_salary_item);
            tvLocation = v.findViewById(R.id.tv_location_item);
            tvPostedTime = v.findViewById(R.id.tv_posted_time_item);

            tvChip1 = v.findViewById(R.id.tv_chip_1);
            tvChip2 = v.findViewById(R.id.tv_chip_2);
            tvChip3 = v.findViewById(R.id.tv_chip_3);
        }
    }
}
