package com.unipi.demoapp;

import android.os.Bundle;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

public class User {
    public String username, email;

    public User() {}
    public User(String u, String e) {
        username = u;
        email = e;
    }
}
