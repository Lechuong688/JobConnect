package com.example.jobconnect.adapters;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.jobconnect.R;
import com.example.jobconnect.models.AppliedJobModel;
import com.example.jobconnect.models.JobModel;
import com.example.jobconnect.models.UserModel;

import java.util.List;

public class ApplicantAdapter extends RecyclerView.Adapter<ApplicantAdapter.ViewHolder> {

    public interface ApplicantListener {
        void onViewDetail(UserModel user, AppliedJobModel applied, JobModel job);
        void onAccept(AppliedJobModel applied, JobModel job, UserModel user);
        void onReject(AppliedJobModel applied, JobModel job, UserModel user);
    }

    private List<UserModel> userList;
    private List<AppliedJobModel> appliedList;
    private List<JobModel> jobList;
    private ApplicantListener listener;

    public ApplicantAdapter(List<UserModel> userList,
                            List<AppliedJobModel> appliedList,
                            List<JobModel> jobList,
                            ApplicantListener listener) {

        this.userList = userList;
        this.appliedList = appliedList;
        this.jobList = jobList;
        this.listener = listener;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_applicant, parent, false);
        return new ViewHolder(v);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder h, int position) {

        UserModel user = userList.get(position);
        AppliedJobModel applied = appliedList.get(position);
        JobModel job = jobList.get(position);

        h.tvName.setText(user.getName());
        h.tvEmail.setText(user.getEmail());
        h.tvPhone.setText(user.getPhone());
        h.tvPosition.setText("Ứng tuyển: " + job.getTitle());

        h.itemView.setOnClickListener(v ->
                listener.onViewDetail(user, applied, job)
        );
    }

    @Override
    public int getItemCount() {
        return userList.size();
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        TextView tvName, tvEmail, tvPhone, tvPosition;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);

            tvName = itemView.findViewById(R.id.tv_applicant_name);
            tvEmail = itemView.findViewById(R.id.tv_applicant_email);
            tvPhone = itemView.findViewById(R.id.tv_applicant_phone);
            tvPosition = itemView.findViewById(R.id.tv_applicant_position);
        }
    }
}

