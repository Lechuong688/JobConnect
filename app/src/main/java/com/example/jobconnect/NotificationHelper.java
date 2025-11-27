package com.example.jobconnect;

import android.content.Context;

import com.example.jobconnect.data.AppDatabase;
import com.example.jobconnect.models.NotificationModel;

public class NotificationHelper {

    public static void push(Context ctx, int userId, String title, String message) {
        NotificationModel n = new NotificationModel(
                userId,
                title,
                message,
                System.currentTimeMillis(),
                false
        );
        AppDatabase.getInstance(ctx).notificationDao().insert(n);
    }
}
