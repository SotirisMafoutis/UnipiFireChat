package com.unipi.demoapp;

import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;

public class FirebaseHelper {

    private static final String DATABASE_URL =" https://demoapp-2a51d-default-rtdb.firebaseio.com/";

    public static DatabaseReference getUsersRef() {
        FirebaseDatabase database = FirebaseDatabase.getInstance(DATABASE_URL);
        return database.getReference("Users");
    }

    public static DatabaseReference getChatsRef() {
        FirebaseDatabase database = FirebaseDatabase.getInstance(DATABASE_URL);
        return database.getReference("Chats");
    }
}
