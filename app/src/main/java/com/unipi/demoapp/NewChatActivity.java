package com.unipi.demoapp;

import android.content.Intent;
import android.os.Bundle;
import android.widget.*;
import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.database.*;

public class NewChatActivity extends AppCompatActivity {

    private EditText usernameInput;
    private Button startChatButton;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_new_chat);

        usernameInput = findViewById(R.id.usernameInput);
        startChatButton = findViewById(R.id.startChatButton);

        startChatButton.setOnClickListener(v -> startChat());
    }

    private void startChat() {
        String targetUsername = usernameInput.getText().toString().trim();

        if (targetUsername.isEmpty()) {
            Toast.makeText(this, "Enter username", Toast.LENGTH_SHORT).show();
            return;
        }

        String myUid = FirebaseAuth.getInstance().getCurrentUser().getUid();
        DatabaseReference usersRef = FirebaseHelper.getUsersRef();

        usersRef.orderByChild("username")
                .equalTo(targetUsername)
                .addListenerForSingleValueEvent(new ValueEventListener() {

                    @Override
                    public void onDataChange(DataSnapshot snapshot) {
                        if (!snapshot.exists()) {
                            Toast.makeText(NewChatActivity.this,
                                    "User not found", Toast.LENGTH_SHORT).show();
                            return;
                        }

                        String otherUid =
                                snapshot.getChildren().iterator().next().getKey();

                        if (otherUid.equals(myUid)) {
                            Toast.makeText(NewChatActivity.this,
                                    "You cannot chat with yourself", Toast.LENGTH_SHORT).show();
                            return;
                        }

                        String chatId = myUid.compareTo(otherUid) < 0
                                ? myUid + "_" + otherUid
                                : otherUid + "_" + myUid;

                        // Δημιουργία node chat και users
                        DatabaseReference chatRef = FirebaseHelper.getChatsRef().child(chatId);
                        chatRef.child("users").child(myUid).setValue(true);
                        chatRef.child("users").child(otherUid).setValue(true);

                        Intent intent = new Intent(NewChatActivity.this, ChatActivity.class);
                        intent.putExtra("chatId", chatId);
                        intent.putExtra("otherUserId", otherUid);
                        intent.putExtra("otherUsername", targetUsername);
                        startActivity(intent);
                        finish();
                    }

                    @Override
                    public void onCancelled(DatabaseError error) {
                        Toast.makeText(NewChatActivity.this,
                                "Database error", Toast.LENGTH_SHORT).show();
                    }
                });
    }
}
