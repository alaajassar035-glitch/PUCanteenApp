package com.example.pucanteenapp;

import android.content.Intent;
import android.os.Bundle;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.ListView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;

import java.util.ArrayList;
import java.util.Locale;

public class MenuActivity extends AppCompatActivity {

    ListView lvMenu;
    Button btnBackHome;

    FirebaseFirestore db;

    ArrayList<String> menuList;
    ArrayList<DocumentSnapshot> foodDocuments;

    ArrayAdapter<String> adapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_menu);

        lvMenu = findViewById(R.id.lvMenu);
        btnBackHome = findViewById(R.id.btnBackHome);

        db = FirebaseFirestore.getInstance();

        menuList = new ArrayList<>();
        foodDocuments = new ArrayList<>();

        adapter = new ArrayAdapter<>(
                this,
                android.R.layout.simple_list_item_1,
                menuList
        );

        lvMenu.setAdapter(adapter);

        // Back to Home button
        btnBackHome.setOnClickListener(v -> {
            Intent intent = new Intent(
                    MenuActivity.this,
                    HomeActivity.class
            );

            intent.addFlags(
                    Intent.FLAG_ACTIVITY_CLEAR_TOP |
                            Intent.FLAG_ACTIVITY_SINGLE_TOP
            );

            startActivity(intent);
            finish();
        });

        // Open food detail when selected
        lvMenu.setOnItemClickListener((parent, view, position, id) -> {

            if (position >= foodDocuments.size()) {
                return;
            }

            DocumentSnapshot document =
                    foodDocuments.get(position);

            String foodName =
                    document.getString("foodName");

            String category =
                    document.getString("category");

            Object priceValue = document.get("price");

            double price = priceValue instanceof Number
                    ? ((Number) priceValue).doubleValue()
                    : 0;

            Intent intent = new Intent(
                    MenuActivity.this,
                    FoodDetailActivity.class
            );

            intent.putExtra("foodName", foodName);
            intent.putExtra("category", category);
            intent.putExtra("price", price);

            startActivity(intent);
        });

        loadMenu();
    }

    private void loadMenu() {

        db.collection("MenuItems")
                .whereEqualTo("available", true)
                .get()
                .addOnSuccessListener(queryDocumentSnapshots -> {

                    menuList.clear();
                    foodDocuments.clear();

                    for (DocumentSnapshot document :
                            queryDocumentSnapshots) {

                        String foodName =
                                document.getString("foodName");

                        String category =
                                document.getString("category");

                        Object priceValue =
                                document.get("price");

                        if (foodName != null &&
                                priceValue instanceof Number) {

                            double price =
                                    ((Number) priceValue).doubleValue();

                            if (category == null) {
                                category = "Other";
                            }

                            String item = foodName
                                    + "\nCategory: " + category
                                    + "\nPrice: Rp "
                                    + String.format(
                                    Locale.getDefault(),
                                    "%,.0f",
                                    price
                            );

                            foodDocuments.add(document);
                            menuList.add(item);
                        }
                    }

                    adapter.notifyDataSetChanged();

                    if (menuList.isEmpty()) {

                        Toast.makeText(
                                MenuActivity.this,
                                "No food available yet.",
                                Toast.LENGTH_SHORT
                        ).show();
                    }
                })
                .addOnFailureListener(e -> {

                    Toast.makeText(
                            MenuActivity.this,
                            "Failed to load menu: "
                                    + e.getMessage(),
                            Toast.LENGTH_LONG
                    ).show();
                });
    }
}