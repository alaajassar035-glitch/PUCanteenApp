package com.example.pucanteenapp;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.auth.FirebaseAuth;

public class HomeActivity extends AppCompatActivity {

    TextView tvWelcome;
    Button btnViewMenu, btnLogout;
    Button btnViewCart, btnOrderHistory;

    FirebaseAuth auth;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_home);

        auth = FirebaseAuth.getInstance();

        tvWelcome = findViewById(R.id.tvWelcome);
        btnViewMenu = findViewById(R.id.btnViewMenu);
        btnLogout = findViewById(R.id.btnLogout);
        btnViewCart = findViewById(R.id.btnViewCart);
        btnOrderHistory = findViewById(R.id.btnOrderHistory);

        // Display student email
        if (auth.getCurrentUser() != null) {

            String email = auth.getCurrentUser().getEmail();

            tvWelcome.setText("Welcome!\n" + email);

        } else {

            openLogin();
            return;
        }

        // Open food menu
        btnViewMenu.setOnClickListener(v -> {

            Intent intent = new Intent(
                    HomeActivity.this,
                    MenuActivity.class
            );

            startActivity(intent);
        });

        // Logout
        btnLogout.setOnClickListener(v -> {

            auth.signOut();
            openLogin();
        });
        btnViewCart.setOnClickListener(v -> {

            Intent intent = new Intent(
                    HomeActivity.this,
                    CartActivity.class
            );

            startActivity(intent);
        });

        btnOrderHistory.setOnClickListener(v -> {

            Intent intent = new Intent(
                    HomeActivity.this,
                    OrderHistoryActivity.class
            );

            startActivity(intent);
        });
    }

    private void openLogin() {

        Intent intent = new Intent(
                HomeActivity.this,
                MainActivity.class
        );

        intent.setFlags(
                Intent.FLAG_ACTIVITY_NEW_TASK |
                        Intent.FLAG_ACTIVITY_CLEAR_TASK
        );

        startActivity(intent);
        finish();
    }
}
