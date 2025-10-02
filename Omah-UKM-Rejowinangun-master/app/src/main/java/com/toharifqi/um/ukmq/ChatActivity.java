package com.toharifqi.um.ukmq;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import android.os.Bundle;
import android.text.TextUtils;
import android.view.View;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.Toast;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;
import com.toharifqi.um.ukmq.adapter.MessageAdapter;
import com.toharifqi.um.ukmq.model.MessageModel;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Objects;

public class ChatActivity extends AppCompatActivity {

    private RecyclerView chatRecyclerView;
    private EditText messageEditText;
    private ImageButton sendMessageButton;
    private Toolbar chatToolbar;

    private MessageAdapter messageAdapter;
    private List<MessageModel> messageList;

    private FirebaseUser firebaseUser;
    private DatabaseReference chatRef;
    private String conversationId;
    private String receiverId;
    private String receiverName;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_chat);

        // Inisialisasi UI
        chatToolbar = findViewById(R.id.chatToolbar);
        setSupportActionBar(chatToolbar);
        Objects.requireNonNull(getSupportActionBar()).setDisplayHomeAsUpEnabled(true);
        chatToolbar.setNavigationOnClickListener(v -> onBackPressed());

        chatRecyclerView = findViewById(R.id.chatRecyclerView);
        messageEditText = findViewById(R.id.messageEditText);
        sendMessageButton = findViewById(R.id.sendMessageButton);

        // Inisialisasi Firebase
        firebaseUser = FirebaseAuth.getInstance().getCurrentUser();
        FirebaseDatabase firebaseDatabase = FirebaseDatabase.getInstance();

        // Dapatkan informasi penerima dari Intent
        receiverId = getIntent().getStringExtra("receiverId");
        receiverName = getIntent().getStringExtra("receiverName");

        if (receiverName != null) {
            getSupportActionBar().setTitle(receiverName);
        } else {
            getSupportActionBar().setTitle("Chat");
        }

        if (firebaseUser == null || receiverId == null) {
            Toast.makeText(this, "Kesalahan: Pengguna atau penerima tidak valid.", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        // Buat conversationId unik dari kedua ID pengguna (diurutkan untuk konsistensi)
        String user1 = firebaseUser.getUid();
        String user2 = receiverId;
        if (user1.compareTo(user2) < 0) {
            conversationId = user1 + "_" + user2;
        } else {
            conversationId = user2 + "_" + user1;
        }

        chatRef = firebaseDatabase.getReference("chats").child(conversationId);

        // Setup RecyclerView
        chatRecyclerView.setLayoutManager(new LinearLayoutManager(this));
        messageList = new ArrayList<>();
        messageAdapter = new MessageAdapter(this, messageList, firebaseUser.getUid());
        chatRecyclerView.setAdapter(messageAdapter);

        // Load pesan dari Firebase
        readMessages();

        // Kirim pesan saat tombol diklik
        sendMessageButton.setOnClickListener(v -> {
            String msg = messageEditText.getText().toString().trim();
            if (!TextUtils.isEmpty(msg)) {
                sendMessage(firebaseUser.getUid(), receiverId, msg);
            }
            messageEditText.setText("");
        });
    }

    private void sendMessage(String sender, String receiver, String message) {
        HashMap<String, Object> hashMap = new HashMap<>();
        hashMap.put("senderId", sender);
        hashMap.put("messageText", message);
        hashMap.put("timestamp", System.currentTimeMillis());

        // Push pesan baru ke sub-node 'messages' di bawah conversationId
        chatRef.child("messages").push().setValue(hashMap)
                .addOnSuccessListener(aVoid -> {
                    // Update last message info in the main conversation node
                    HashMap<String, Object> lastMessageMap = new HashMap<>();
                    lastMessageMap.put("lastMessage", message);
                    lastMessageMap.put("lastMessageTimestamp", System.currentTimeMillis());
                    lastMessageMap.put("participants/umkmId", sender); // Assume sender is UMKM for simplicity for now, refine later
                    lastMessageMap.put("participants/consumerId", receiver); // Assume receiver is consumer for simplicity for now
                    chatRef.updateChildren(lastMessageMap);
                })
                .addOnFailureListener(e -> Toast.makeText(ChatActivity.this, "Gagal mengirim: " + e.getMessage(), Toast.LENGTH_SHORT).show());
    }

    private void readMessages() {
        chatRef.child("messages").addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot dataSnapshot) {
                messageList.clear();
                for (DataSnapshot snapshot : dataSnapshot.getChildren()) {
                    MessageModel message = snapshot.getValue(MessageModel.class);
                    if (message != null) {
                        messageList.add(message);
                    }
                }
                messageAdapter.notifyDataSetChanged();
                chatRecyclerView.scrollToPosition(messageList.size() - 1); // Scroll ke pesan terbaru
            }

            @Override
            public void onCancelled(@NonNull DatabaseError databaseError) {
                Toast.makeText(ChatActivity.this, "Gagal memuat pesan: " + databaseError.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });
    }
}
