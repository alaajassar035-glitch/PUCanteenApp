package com.example.pucanteenapp;

import android.content.Intent;
import android.os.Bundle;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.ListView;
import android.widget.TextView;
import android.widget.Toast;
import android.app.AlertDialog;

import androidx.appcompat.app.AppCompatActivity;

import java.util.ArrayList;
import java.util.Locale;

public class CartActivity extends AppCompatActivity {

    ListView lvCart;
    TextView tvCartTotal;

    Button btnCheckout;
    Button btnBackHome;

    ArrayList<String> displayItems;
    ArrayAdapter<String> adapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_cart);

        lvCart = findViewById(R.id.lvCart);
        tvCartTotal = findViewById(R.id.tvCartTotal);

        btnCheckout = findViewById(R.id.btnCheckout);
        btnBackHome = findViewById(R.id.btnBackHome);

        displayItems = new ArrayList<>();

        adapter = new ArrayAdapter<>(
                this,
                android.R.layout.simple_list_item_1,
                displayItems
        );

        lvCart.setAdapter(adapter);

        // Back to Home button
        btnBackHome.setOnClickListener(v -> {

            Intent intent = new Intent(
                    CartActivity.this,
                    HomeActivity.class
            );

            intent.addFlags(
                    Intent.FLAG_ACTIVITY_CLEAR_TOP |
                            Intent.FLAG_ACTIVITY_SINGLE_TOP
            );

            startActivity(intent);
            finish();
        });

        // Tap an item to remove it
        lvCart.setOnItemClickListener((parent, view, position, id) -> {

            new AlertDialog.Builder(CartActivity.this)
                    .setTitle("Remove Item")
                    .setMessage("Do you want to remove this food?")
                    .setPositiveButton("Remove", (dialog, which) -> {

                        CartManager.removeItem(position);
                        loadCart();

                        Toast.makeText(
                                CartActivity.this,
                                "Item removed",
                                Toast.LENGTH_SHORT
                        ).show();
                    })
                    .setNegativeButton("Cancel", null)
                    .show();
        });

        // Open checkout
        btnCheckout.setOnClickListener(v -> {

            if (CartManager.isEmpty()) {

                Toast.makeText(
                        this,
                        "Your cart is empty",
                        Toast.LENGTH_SHORT
                ).show();

                return;
            }

            Intent intent = new Intent(
                    CartActivity.this,
                    CheckoutActivity.class
            );

            startActivity(intent);
        });

        loadCart();
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadCart();
    }

    private void loadCart() {

        displayItems.clear();

        for (CartManager.CartItem item :
                CartManager.getItems()) {

            String display = item.foodName
                    + "\nQuantity: " + item.quantity
                    + "\nPrice: Rp "
                    + String.format(
                    Locale.getDefault(),
                    "%,.0f",
                    item.price
            )
                    + "\nSubtotal: Rp "
                    + String.format(
                    Locale.getDefault(),
                    "%,.0f",
                    item.getSubtotal()
            );

            displayItems.add(display);
        }

        adapter.notifyDataSetChanged();

        tvCartTotal.setText(String.format(
                Locale.getDefault(),
                "Grand Total: Rp %,.0f",
                CartManager.getTotal()
        ));

        if (CartManager.isEmpty()) {
            tvCartTotal.setText("Your cart is empty");
        }
    }
}