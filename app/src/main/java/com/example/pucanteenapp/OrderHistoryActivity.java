package com.example.pucanteenapp;

import android.content.Intent;
import android.os.Bundle;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.ListView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.Timestamp;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Locale;

public class OrderHistoryActivity extends AppCompatActivity {

    ListView lvOrderHistory;
    Button btnBackHome;

    FirebaseFirestore db;
    FirebaseAuth auth;

    ArrayList<String> orderList;
    ArrayAdapter<String> adapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_order_history);

        lvOrderHistory = findViewById(R.id.lvOrderHistory);
        btnBackHome = findViewById(R.id.btnBackHome);

        db = FirebaseFirestore.getInstance();
        auth = FirebaseAuth.getInstance();

        orderList = new ArrayList<>();

        adapter = new ArrayAdapter<>(
                this,
                android.R.layout.simple_list_item_1,
                orderList
        );

        lvOrderHistory.setAdapter(adapter);

        // Back to Home button
        btnBackHome.setOnClickListener(v -> {

            Intent intent = new Intent(
                    OrderHistoryActivity.this,
                    HomeActivity.class
            );

            intent.addFlags(
                    Intent.FLAG_ACTIVITY_CLEAR_TOP |
                            Intent.FLAG_ACTIVITY_SINGLE_TOP
            );

            startActivity(intent);
            finish();
        });

        loadOrders();
    }

    private void loadOrders() {

        if (auth.getCurrentUser() == null) {
            finish();
            return;
        }

        String userId = auth.getCurrentUser().getUid();

        db.collection("Orders")
                .whereEqualTo("userId", userId)
                .get()
                .addOnSuccessListener(querySnapshot -> {

                    orderList.clear();

                    ArrayList<DocumentSnapshot> documents =
                            new ArrayList<>(querySnapshot.getDocuments());

                    // Sort newest orders first
                    Collections.sort(
                            documents,
                            (a, b) -> {

                                Timestamp timeA =
                                        a.getTimestamp("createdAt");

                                Timestamp timeB =
                                        b.getTimestamp("createdAt");

                                if (timeA == null && timeB == null) {
                                    return 0;
                                }

                                if (timeA == null) return 1;
                                if (timeB == null) return -1;

                                return timeB.compareTo(timeA);
                            }
                    );

                    for (DocumentSnapshot document : documents) {

                        String status =
                                document.getString("status");

                        String pickup =
                                document.getString("pickupMethod");

                        Double total =
                                document.getDouble("totalPrice");

                        String display = "Order ID: "
                                + document.getId()
                                + "\nStatus: " + status
                                + "\nPickup: " + pickup
                                + "\nTotal: Rp "
                                + String.format(
                                Locale.getDefault(),
                                "%,.0f",
                                total != null ? total : 0
                        );

                        orderList.add(display);
                    }

                    adapter.notifyDataSetChanged();

                    if (orderList.isEmpty()) {

                        Toast.makeText(
                                this,
                                "You have no previous orders",
                                Toast.LENGTH_SHORT
                        ).show();
                    }
                })
                .addOnFailureListener(e -> {

                    Toast.makeText(
                            this,
                            "Failed to load orders: "
                                    + e.getMessage(),
                            Toast.LENGTH_LONG
                    ).show();
                });
    }
}