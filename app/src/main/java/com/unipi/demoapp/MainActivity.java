package com.unipi.demoapp;

import android.content.Intent;
import android.os.Bundle;
import android.widget.*;
import androidx.appcompat.app.AppCompatActivity;
import com.google.android.material.floatingactionbutton.FloatingActionButton;
import com.google.firebase.auth.*;
import com.google.firebase.database.*;
import java.util.ArrayList;

public class MainActivity extends AppCompatActivity {

    FloatingActionButton logoutButton;
    FloatingActionButton newChatButton;
    private ListView chatListView;

    private ArrayList<String> chatUsernames = new ArrayList<>();
    private ArrayList<String> chatUserIds = new ArrayList<>();
    private ArrayAdapter<String> adapter;

    private FirebaseAuth mAuth;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        mAuth = FirebaseAuth.getInstance();
        FirebaseUser currentUser = mAuth.getCurrentUser();

        if (currentUser == null) {
            startActivity(new Intent(this, LoginActivity.class));
            finish();
            return;
        }

        setContentView(R.layout.activity_main);

        logoutButton = findViewById(R.id.logoutButton);
        newChatButton = findViewById(R.id.newChatButton);
        chatListView = findViewById(R.id.chatList);

        adapter = new ArrayAdapter<>(this,
                android.R.layout.simple_list_item_1, chatUsernames);
        chatListView.setAdapter(adapter);

        logoutButton.setOnClickListener(v -> {
            mAuth.signOut();
            startActivity(new Intent(this, LoginActivity.class));
            finish();
        });

        newChatButton.setOnClickListener(v ->
                startActivity(new Intent(this, NewChatActivity.class)));

        chatListView.setOnItemClickListener((p, v, pos, id) -> {
            String otherUid = chatUserIds.get(pos);
            String otherUsername = chatUsernames.get(pos);
            String chatId = currentUser.getUid().compareTo(otherUid) < 0 ?
                    currentUser.getUid() + "_" + otherUid :
                    otherUid + "_" + currentUser.getUid();

            Intent i = new Intent(this, ChatActivity.class);
            i.putExtra("chatId", chatId);
            i.putExtra("otherUserId", otherUid);
            i.putExtra("otherUsername", otherUsername);
            startActivity(i);
        });

        loadActiveChats(currentUser.getUid());
    }

    private void loadActiveChats(String myUid) {
        FirebaseHelper.getChatsRef()
                .addValueEventListener(new ValueEventListener() {
                    @Override
                    public void onDataChange(DataSnapshot snapshot) {

                        chatUsernames.clear();
                        chatUserIds.clear();

                        for (DataSnapshot chatSnap : snapshot.getChildren()) {
                            if (!chatSnap.child("users").hasChild(myUid)) continue;

                            for (DataSnapshot user : chatSnap.child("users").getChildren()) {
                                String uid = user.getKey();
                                if (uid.equals(myUid)) continue;

                                FirebaseHelper.getUsersRef()
                                        .child(uid)
                                        .child("username")
                                        .addListenerForSingleValueEvent(
                                                new ValueEventListener() {
                                                    @Override
                                                    public void onDataChange(DataSnapshot snap) {
                                                        String username = snap.getValue(String.class);
                                                        if (username != null &&
                                                                !chatUserIds.contains(uid)) {
                                                            chatUserIds.add(uid);
                                                            chatUsernames.add(username);
                                                            adapter.notifyDataSetChanged();
                                                        }
                                                    }
                                                    @Override public void onCancelled(DatabaseError e){}
                                                });
                            }
                        }
                    }

                    @Override
                    public void onCancelled(DatabaseError error) {}
                });
    }
}
