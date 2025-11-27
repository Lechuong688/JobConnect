package com.example.jobconnect.adapters;

import android.content.Context;
import android.content.Intent;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.BaseAdapter;
import android.widget.TextView;

import com.example.jobconnect.JobDetailActivity;
import com.example.jobconnect.R;
import com.example.jobconnect.models.AppliedJobModel;

import java.util.List;

public class MyJobsAdapter extends BaseAdapter {

    private Context context;
    private List<AppliedJobModel> list;

    public MyJobsAdapter(Context context, List<AppliedJobModel> list) {
        this.context = context;
        this.list = list;
    }

    @Override
    public int getCount() {
        return list.size();
    }

    @Override
    public Object getItem(int i) {
        return list.get(i);
    }

    @Override
    public long getItemId(int i) {
        return list.get(i).getJobId();
    }

    @Override
    public View getView(int i, View view, ViewGroup parent) {
        if (view == null) {
            view = LayoutInflater.from(context).inflate(R.layout.item_my_job, parent, false);
        }

        AppliedJobModel job = list.get(i);

        TextView tvTitle = view.findViewById(R.id.tv_job_title);
        TextView tvCompany = view.findViewById(R.id.tv_company_name);
        TextView tvDate = view.findViewById(R.id.tv_apply_date);

        tvTitle.setText(job.getJobTitle());
        tvCompany.setText(job.getCompanyName());
        tvDate.setText("Ứng tuyển ngày: " + job.getApplyDate());

        view.setOnClickListener(v -> {
            Intent intent = new Intent(context, JobDetailActivity.class);
            intent.putExtra("job_id", job.getJobId());
            context.startActivity(intent);
        });

        return view;
    }
}
