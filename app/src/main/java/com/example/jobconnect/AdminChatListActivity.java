package com.example.jobconnect;

import android.content.Intent;
import android.os.Bundle;
import android.widget.ArrayAdapter;
import android.widget.ListView;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

import java.util.ArrayList;

public class AdminChatListActivity extends BaseActivity {

    private ListView listView;
    private ArrayList<String> userList = new ArrayList<>();
    private ArrayList<String> userIds = new ArrayList<>();
    private ArrayAdapter<String> adapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_admin_chat_list);

        listView = findViewById(R.id.listUsers);
        adapter = new ArrayAdapter<>(this, android.R.layout.simple_list_item_1, userList);
        listView.setAdapter(adapter);

        loadUsers();

        listView.setOnItemClickListener((parent, view, position, id) -> {
            String userId = userIds.get(position);

            Intent i = new Intent(AdminChatListActivity.this, AdminChatActivity.class);
            i.putExtra("userId", userId);
            startActivity(i);
        });
    }

    private void loadUsers() {

        FirebaseDatabase db = FirebaseDatabase.getInstance(
                "https://jobconnect-d7307-default-rtdb.asia-southeast1.firebasedatabase.app/"
        );

        DatabaseReference ref = db.getReference("chats");

        ref.addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {

                userList.clear();
                userIds.clear();

                for (DataSnapshot userSnap : snapshot.getChildren()) {

                    String userId = userSnap.getKey();
                    userIds.add(userId);

                    // lấy tin nhắn đầu tiên để lấy tên user
                    String displayName = userId; // fallback nếu không có tên

                    for (DataSnapshot msgSnap : userSnap.getChildren()) {
                        ChatMessage msg = msgSnap.getValue(ChatMessage.class);
                        if (msg != null && msg.senderName != null) {
                            displayName = userId + " - " + msg.senderName;
                            break;
                        }
                    }

                    userList.add(displayName);
                }

                adapter.notifyDataSetChanged();
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {}
        });
    }

}
