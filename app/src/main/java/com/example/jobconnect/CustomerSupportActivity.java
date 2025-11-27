package com.example.jobconnect;

import android.content.Intent;
import android.content.SharedPreferences;
import android.net.Uri;
import android.os.Bundle;
import android.view.MenuItem;
import android.view.View;
import android.view.animation.Animation;
import android.view.animation.AnimationUtils;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.widget.Toolbar;
import androidx.cardview.widget.CardView;

import com.example.jobconnect.ChatMessage;
import com.example.jobconnect.ChatUIHelper;
import com.google.android.material.floatingactionbutton.FloatingActionButton;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

public class CustomerSupportActivity extends BaseActivity {

    private Button btnChat, btnFAQ, btnContact;

    private LinearLayout layoutChat;
    private ScrollView layoutFAQ, layoutContact;

    private FloatingActionButton btnSendMessage;
    private EditText edtMessage;
    private LinearLayout chatMessagesContainer;
    private ScrollView chatScrollView;

    private Button btnCallHotline, btnSendEmail;

    private DatabaseReference chatRef;
    private String userId, userName;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_customer_support);

        setupToolbar();

        // ===========================
        // REQUIRE LOGIN
        // ===========================
        SharedPreferences prefs = getSharedPreferences("UserSession", MODE_PRIVATE);
        int uid = prefs.getInt("userId", -1);

        if (uid == -1) {
            // chưa đăng nhập → bắt login
            Intent i = new Intent(this, LoginActivity.class);
            i.putExtra("return_to_chat", true);
            startActivity(i);
            finish();
            return;
        }

        // Có đăng nhập
        userId = String.valueOf(uid);
        userName = prefs.getString("username", "User");

        initViews();
        setupListeners();
        showSection("chat");

        // ===========================
        // Firebase Realtime Database
        // ===========================
        FirebaseDatabase db = FirebaseDatabase.getInstance(
                "https://jobconnect-d7307-default-rtdb.asia-southeast1.firebasedatabase.app/"
        );

        chatRef = db.getReference("chats").child(userId);

        listenForMessages();
    }

    private void setupToolbar() {
        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);

        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setTitle(getString(R.string.support_title));
        }
    }

    private void initViews() {

        btnChat = findViewById(R.id.btnChat);
        btnFAQ = findViewById(R.id.btnFAQ);
        btnContact = findViewById(R.id.btnContact);

        layoutChat = findViewById(R.id.layoutChat);
        layoutFAQ = findViewById(R.id.layoutFAQ);
        layoutContact = findViewById(R.id.layoutContact);

        edtMessage = findViewById(R.id.edtMessage);
        btnSendMessage = findViewById(R.id.btnSendMessage);
        chatMessagesContainer = findViewById(R.id.chatMessagesContainer);
        chatScrollView = findViewById(R.id.chatScrollView);

        btnCallHotline = findViewById(R.id.btnCallHotline);
        btnSendEmail = findViewById(R.id.btnSendEmail);
    }

    private void setupListeners() {
        btnChat.setOnClickListener(v -> showSection("chat"));
        btnFAQ.setOnClickListener(v -> showSection("faq"));
        btnContact.setOnClickListener(v -> showSection("contact"));

        btnSendMessage.setOnClickListener(v -> sendMessage());

        btnCallHotline.setOnClickListener(v -> {
            Intent intent = new Intent(Intent.ACTION_DIAL);
            intent.setData(Uri.parse("tel:19001515"));
            startActivity(intent);
        });

        btnSendEmail.setOnClickListener(v -> {
            Intent email = new Intent(Intent.ACTION_SENDTO);
            email.setData(Uri.parse("mailto:support@jobconnect.com"));
            email.putExtra(Intent.EXTRA_SUBJECT, getString(R.string.email_subject_support));

            try {
                startActivity(Intent.createChooser(email, getString(R.string.choose_email_app)));
            } catch (Exception e) {
                Toast.makeText(this, getString(R.string.error_no_email_app), Toast.LENGTH_SHORT).show();
            }
        });

        setupFAQClickEvents();
    }

    private void showSection(String section) {
        layoutChat.setVisibility(View.GONE);
        layoutFAQ.setVisibility(View.GONE);
        layoutContact.setVisibility(View.GONE);

        btnChat.setBackgroundResource(R.color.tab_inactive);
        btnFAQ.setBackgroundResource(R.color.tab_inactive);
        btnContact.setBackgroundResource(R.color.tab_inactive);

        switch (section) {
            case "chat":
                layoutChat.setVisibility(View.VISIBLE);
                btnChat.setBackgroundResource(R.color.tab_active);
                break;

            case "faq":
                layoutFAQ.setVisibility(View.VISIBLE);
                btnFAQ.setBackgroundResource(R.color.tab_active);
                break;

            case "contact":
                layoutContact.setVisibility(View.VISIBLE);
                btnContact.setBackgroundResource(R.color.tab_active);
                break;
        }
    }

    // =====================================================
    // SEND MESSAGE → Firebase
    // =====================================================
    private void sendMessage() {
        String message = edtMessage.getText().toString().trim();

        if (message.isEmpty()) {
            Toast.makeText(this, getString(R.string.error_message_empty), Toast.LENGTH_SHORT).show();
            return;
        }

        String msgId = chatRef.push().getKey();

        ChatMessage chat = new ChatMessage(
                "user",            // sender
                userId,
                userName,
                message,
                System.currentTimeMillis()
        );

        chatRef.child(msgId).setValue(chat);
        edtMessage.setText("");
    }

    // =====================================================
    // LISTEN MESSAGE FROM ADMIN
    // =====================================================
    private void listenForMessages() {

        final String currentUid = userId; // userId bạn lấy từ SharedPreferences

        chatRef.addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {

                chatMessagesContainer.removeAllViews();

                for (DataSnapshot msgSnap : snapshot.getChildren()) {
                    ChatMessage msg = msgSnap.getValue(ChatMessage.class);
                    if (msg == null) continue;

                    if (msg.senderId.equals(currentUid)) {
                        // tin của người đang đăng nhập → bên phải
                        ChatUIHelper.addRightMessage(
                                CustomerSupportActivity.this,
                                chatMessagesContainer,
                                msg.senderId,
                                msg.senderName,
                                msg.message
                        );
                    } else {
                        // tin nhắn của người còn lại → bên trái
                        ChatUIHelper.addLeftMessage(
                                CustomerSupportActivity.this,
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
            public void onCancelled(@NonNull DatabaseError error) {

            }
        });
    }


    private void scrollToBottom() {
        chatScrollView.post(() -> chatScrollView.fullScroll(View.FOCUS_DOWN));
    }

    // =====================================================
    // FAQ collapse
    // =====================================================
    private void setupFAQClickEvents() {

        int[] faqCards = {R.id.faqCard1, R.id.faqCard2, R.id.faqCard3, R.id.faqCard4, R.id.faqCard5};
        int[] faqAnswers = {R.id.faq_answer_1, R.id.faq_answer_2, R.id.faq_answer_3, R.id.faq_answer_4, R.id.faq_answer_5};
        int[] faqArrows = {R.id.faq_arrow_1, R.id.faq_arrow_2, R.id.faq_arrow_3, R.id.faq_arrow_4, R.id.faq_arrow_5};

        Animation rotateOpen = AnimationUtils.loadAnimation(this, R.anim.rotate_open);
        Animation rotateClose = AnimationUtils.loadAnimation(this, R.anim.rotate_close);

        final int[] openedIndex = {-1};

        for (int i = 0; i < faqCards.length; i++) {

            CardView card = findViewById(faqCards[i]);
            TextView answer = findViewById(faqAnswers[i]);
            ImageView arrow = findViewById(faqArrows[i]);

            int index = i;

            card.setOnClickListener(v -> {

                if (openedIndex[0] == index) {
                    answer.setVisibility(View.GONE);
                    arrow.startAnimation(rotateClose);
                    openedIndex[0] = -1;
                    return;
                }

                for (int j = 0; j < faqAnswers.length; j++) {
                    TextView ans = findViewById(faqAnswers[j]);
                    ImageView arr = findViewById(faqArrows[j]);

                    if (ans.getVisibility() == View.VISIBLE) {
                        ans.setVisibility(View.GONE);
                        arr.startAnimation(rotateClose);
                    }
                }

                answer.setVisibility(View.VISIBLE);
                arrow.startAnimation(rotateOpen);
                openedIndex[0] = index;
            });
        }
    }

    // =====================================================
    // BACK BUTTON
    // =====================================================
    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        if (item.getItemId() == android.R.id.home) {
            finish();
            return true;
        }
        return super.onOptionsItemSelected(item);
    }
}
