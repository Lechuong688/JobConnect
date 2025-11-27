package com.example.jobconnect.adapters;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.jobconnect.R;
import com.example.jobconnect.models.NotificationModel;

import java.util.List;

public class NotificationAdapter extends RecyclerView.Adapter<NotificationAdapter.VH> {

    private final List<NotificationModel> list;
    private final Context ctx;

    public NotificationAdapter(Context ctx, List<NotificationModel> list) {
        this.ctx = ctx;
        this.list = list;
    }

    @NonNull
    @Override
    public VH onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(ctx).inflate(R.layout.item_notification, parent, false);
        return new VH(v);
    }

    @Override
    public void onBindViewHolder(@NonNull VH h, int i) {
        NotificationModel n = list.get(i);
        h.title.setText(n.getTitle());
        h.message.setText(n.getMessage());
        h.time.setText(formatTime(n.getTime()));
    }

    @Override
    public int getItemCount() {
        return list.size();
    }

    private String formatTime(long t) {
        long diff = System.currentTimeMillis() - t;
        long m = diff / 60000;
        if (m < 1) return "Vừa xong";
        if (m < 60) return m + " phút trước";
        long h = m / 60;
        if (h < 24) return h + " giờ trước";
        long d = h / 24;
        return d + " ngày trước";
    }

    static class VH extends RecyclerView.ViewHolder {
        TextView title, message, time;
        VH(View v) {
            super(v);
            title = v.findViewById(R.id.tv_title);
            message = v.findViewById(R.id.tv_message);
            time = v.findViewById(R.id.tv_time);
        }
    }
}

