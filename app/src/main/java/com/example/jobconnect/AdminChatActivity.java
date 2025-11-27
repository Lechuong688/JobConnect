package com.example.jobconnect;

import android.os.Bundle;
import android.view.View;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.ScrollView;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.floatingactionbutton.FloatingActionButton;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

public class AdminChatActivity extends BaseActivity {

    private LinearLayout chatMessagesContainer;
    private ScrollView chatScrollView;
    private EditText edtMessage;
    private FloatingActionButton btnSend;

    private String userId;
    private DatabaseReference chatRef;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_admin_chat);

        userId = getIntent().getStringExtra("userId");

        FirebaseDatabase db = FirebaseDatabase.getInstance(
                "https://jobconnect-d7307-default-rtdb.asia-southeast1.firebasedatabase.app/"
        );

        chatRef = db.getReference("chats").child(userId);

        chatMessagesContainer = findViewById(R.id.chatMessagesContainer);
        chatScrollView = findViewById(R.id.chatScrollView);
        edtMessage = findViewById(R.id.edtMessage);
        btnSend = findViewById(R.id.btnSend);

        loadMessages();

        btnSend.setOnClickListener(v -> sendAdminMessage());
    }

    private void loadMessages() {
        chatRef.addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {

                chatMessagesContainer.removeAllViews();

                for (DataSnapshot msgSnap : snapshot.getChildren()) {
                    ChatMessage msg = msgSnap.getValue(ChatMessage.class);
                    if (msg == null) continue;

                    if ("user".equals(msg.sender)) {
                        // User → bên trái
                        ChatUIHelper.addUserMessage(
                                AdminChatActivity.this,
                                chatMessagesContainer,
                                msg.senderId,
                                msg.senderName,
                                msg.message
                        );
                    } else {
                        // Admin → bên phải
                        ChatUIHelper.addAdminMessage(
                                AdminChatActivity.this,
                                chatMessagesContainer,
                                msg.senderId,
                                msg.senderName,
                                msg.message
                        );
                    }
                }

                scrollToBottom();
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {}
        });
    }

    private void sendAdminMessage() {
        String message = edtMessage.getText().toString().trim();
        if (message.isEmpty()) return;

        String msgId = chatRef.push().getKey();

        ChatMessage msg = new ChatMessage(
                "admin",
                "ADMIN",
                "Admin",
                message,
                System.currentTimeMillis()
        );

        chatRef.child(msgId).setValue(msg);
        edtMessage.setText("");
    }

    private void scrollToBottom() {
        chatScrollView.post(() -> chatScrollView.fullScroll(View.FOCUS_DOWN));
    }
}
