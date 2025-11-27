package com.example.jobconnect.adapters;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.BaseAdapter;
import android.widget.ImageView;
import android.widget.TextView;

import com.example.jobconnect.R;
import com.example.jobconnect.data.AppDatabase;
import com.example.jobconnect.models.JobModel;

import java.util.List;

public class SavedJobAdapter extends BaseAdapter {

    private Context context;
    private List<JobModel> list;
    private int userId; // thêm userId để unsave

    public SavedJobAdapter(Context context, List<JobModel> list, int userId) {
        this.context = context;
        this.list = list;
        this.userId = userId;
    }

    @Override
    public int getCount() {
        return list.size();
    }

    @Override
    public JobModel getItem(int position) {
        return list.get(position);
    }

    @Override
    public long getItemId(int position) {
        return list.get(position).getId();
    }

    @Override
    public View getView(int position, View convertView, ViewGroup parent) {

        if (convertView == null) {
            convertView = LayoutInflater.from(context)
                    .inflate(R.layout.item_jobcard, parent, false);
        }

        JobModel job = list.get(position);

        // Views
        ImageView imgLogo = convertView.findViewById(R.id.img_company_logo);
        ImageView btnBookmark = convertView.findViewById(R.id.btn_bookmark_item);

        TextView tvTitle = convertView.findViewById(R.id.tv_job_title_item);
        TextView tvCompany = convertView.findViewById(R.id.tv_company_name_item);
        TextView tvSalary = convertView.findViewById(R.id.tv_salary_item);
        TextView tvLocation = convertView.findViewById(R.id.tv_location_item);
        TextView tvPosted = convertView.findViewById(R.id.tv_posted_time_item);

        TextView chip1 = convertView.findViewById(R.id.tv_chip_1);
        TextView chip2 = convertView.findViewById(R.id.tv_chip_2);
        TextView chip3 = convertView.findViewById(R.id.tv_chip_3);

        ImageView btnEdit = convertView.findViewById(R.id.btn_edit_job);
        ImageView btnDelete = convertView.findViewById(R.id.btn_delete_job);

        // Set data
        tvTitle.setText(job.getTitle());
        tvCompany.setText(job.getCompanyName());
        tvSalary.setText(job.getSalary());
        tvLocation.setText(job.getLocation());
        tvPosted.setText(formatPostedTime(job.getPostedDate()));

        imgLogo.setImageResource(R.drawable.company_logo_placeholder);

        btnBookmark.setImageResource(R.drawable.ic_bookmark_filled);

        setupTags(job.getTags(), chip1, chip2, chip3);

        btnEdit.setVisibility(View.GONE);
        btnDelete.setVisibility(View.GONE);

        // ============================
        //      UNSAVE JOB
        // ============================
        btnBookmark.setOnClickListener(v -> {
            AppDatabase.getInstance(context)
                    .savedJobDao()
                    .unsave(userId, job.getId());

            list.remove(position);
            notifyDataSetChanged();
        });

        return convertView;
    }

    private String formatPostedTime(long timestamp) {
        long diff = System.currentTimeMillis() - timestamp;
        long days = diff / (1000 * 60 * 60 * 24);

        if (days <= 0) return "Đăng hôm nay";
        if (days == 1) return "Đăng 1 ngày trước";

        return "Đăng " + days + " ngày trước";
    }

    private void setupTags(String tags, TextView chip1, TextView chip2, TextView chip3) {

        chip1.setVisibility(View.GONE);
        chip2.setVisibility(View.GONE);
        chip3.setVisibility(View.GONE);

        if (tags == null || tags.trim().isEmpty()) return;

        String[] arr = tags.split(",");

        if (arr.length > 0) {
            chip1.setText(arr[0].trim());
            chip1.setVisibility(View.VISIBLE);
        }
        if (arr.length > 1) {
            chip2.setText(arr[1].trim());
            chip2.setVisibility(View.VISIBLE);
        }
        if (arr.length > 2) {
            chip3.setText(arr[2].trim());
            chip3.setVisibility(View.VISIBLE);
        }
    }
}
