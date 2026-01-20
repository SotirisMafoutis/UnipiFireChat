package com.unipi.demoapp;

import android.os.Bundle;
import android.widget.*;
import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.database.*;

import java.util.ArrayList;

public class ChatActivity extends AppCompatActivity {

    private TextView chatTitle;
    private ListView messageListView;
    private EditText messageInput;
    private Button sendButton;

    private ArrayList<Message> messages = new ArrayList<>();
    private MessageAdapter adapter;

    private DatabaseReference chatRef;
    private String chatId, otherUserId;
    private String myUsername;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_chat);

        chatTitle = findViewById(R.id.otherUsernameText);
        messageListView = findViewById(R.id.messageList);
        messageInput = findViewById(R.id.messageText);
        sendButton = findViewById(R.id.sendButton);

        chatId = getIntent().getStringExtra("chatId");
        otherUserId = getIntent().getStringExtra("otherUserId");
        String otherUsername = getIntent().getStringExtra("otherUsername");

        if (chatId == null || otherUserId == null) {
            finish();
            return;
        }

        chatTitle.setText(otherUsername);

        chatRef = FirebaseHelper.getChatsRef().child(chatId);

        loadMyUsername();
        sendButton.setOnClickListener(v -> sendMessage());
    }

    private void loadMyUsername() {
        String myUid = FirebaseAuth.getInstance().getCurrentUser().getUid();

        FirebaseHelper.getUsersRef()
                .child(myUid)
                .child("username")
                .addListenerForSingleValueEvent(new ValueEventListener() {
                    @Override
                    public void onDataChange(DataSnapshot snapshot) {
                        myUsername = snapshot.getValue(String.class);
                        if (myUsername == null) myUsername = "Me";

                        adapter = new MessageAdapter(
                                ChatActivity.this,
                                messages,
                                myUsername
                        );
                        messageListView.setAdapter(adapter);

                        loadMessages();
                    }

                    @Override
                    public void onCancelled(DatabaseError error) {}
                });
    }

    private void loadMessages() {
        chatRef.child("messages")
                .addChildEventListener(new ChildEventListener() {
                    @Override
                    public void onChildAdded(DataSnapshot snapshot, String previousChildName) {
                        Message msg = snapshot.getValue(Message.class);
                        if (msg != null) {
                            messages.add(msg);
                            adapter.notifyDataSetChanged();
                            messageListView.setSelection(messages.size() - 1);
                        }
                    }

                    @Override public void onChildChanged(DataSnapshot s, String p) {}
                    @Override public void onChildRemoved(DataSnapshot s) {}
                    @Override public void onChildMoved(DataSnapshot s, String p) {}
                    @Override public void onCancelled(DatabaseError e) {}
                });
    }

    private void sendMessage() {
        String text = messageInput.getText().toString().trim();
        if (text.isEmpty()) return;

        String key = chatRef.child("messages").push().getKey();
        if (key != null) {
            chatRef.child("messages")
                    .child(key)
                    .setValue(new Message(myUsername, text));
        }

        messageInput.setText("");
    }
}
