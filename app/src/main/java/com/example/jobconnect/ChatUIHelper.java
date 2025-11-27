package com.example.jobconnect;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.TextView;

public class ChatUIHelper {

    // ================================
    // 1) Tin nhắn bên trái
    // ================================
    public static void addLeftMessage(Context ctx,
                                      LinearLayout container,
                                      String senderId,
                                      String senderName,
                                      String msg) {

        View view = LayoutInflater.from(ctx).inflate(R.layout.item_chat_left, container, false);

        TextView tvSender = view.findViewById(R.id.tvSender);
        TextView tvMessage = view.findViewById(R.id.tvMessage);

        tvSender.setText(senderName);
        tvMessage.setText(msg);

        container.addView(view);
    }

    // ================================
    // 2) Tin nhắn bên phải
    // ================================
    public static void addRightMessage(Context ctx,
                                       LinearLayout container,
                                       String senderId,
                                       String senderName,
                                       String msg) {

        View view = LayoutInflater.from(ctx).inflate(R.layout.item_chat_right, container, false);

        TextView tvSender = view.findViewById(R.id.tvSender);
        TextView tvMessage = view.findViewById(R.id.tvMessage);

        tvSender.setText(senderName);
        tvMessage.setText(msg);

        container.addView(view);
    }

    // Giữ lại cho tương thích (nếu cần)
    public static void addUserMessage(Context ctx, LinearLayout container,
                                      String senderId, String senderName, String msg) {
        addLeftMessage(ctx, container, senderId, senderName, msg);
    }

    public static void addAdminMessage(Context ctx, LinearLayout container,
                                       String senderId, String senderName, String msg) {
        addRightMessage(ctx, container, senderId, senderName, msg);
    }
}
