package com.example.pucanteenapp;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.RadioGroup;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.FieldValue;
import com.google.firebase.firestore.FirebaseFirestore;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;
import java.util.Locale;

public class CheckoutActivity extends AppCompatActivity {

    TextView tvCheckoutTotal;
    RadioGroup rgPickupMethod;
    Button btnPlaceOrder;

    FirebaseAuth auth;
    FirebaseFirestore db;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_checkout);

        tvCheckoutTotal = findViewById(R.id.tvCheckoutTotal);
        rgPickupMethod = findViewById(R.id.rgPickupMethod);
        btnPlaceOrder = findViewById(R.id.btnPlaceOrder);

        auth = FirebaseAuth.getInstance();
        db = FirebaseFirestore.getInstance();

        tvCheckoutTotal.setText(String.format(
                Locale.getDefault(),
                "Total Payment: Rp %,.0f",
                CartManager.getTotal()
        ));

        btnPlaceOrder.setOnClickListener(v -> placeOrder());
    }

    private void placeOrder() {

        if (auth.getCurrentUser() == null) {
            Toast.makeText(
                    this,
                    "Please login first",
                    Toast.LENGTH_SHORT
            ).show();
            return;
        }

        if (CartManager.isEmpty()) {
            Toast.makeText(
                    this,
                    "Your cart is empty",
                    Toast.LENGTH_SHORT
            ).show();
            return;
        }

        int selectedId = rgPickupMethod.getCheckedRadioButtonId();

        if (selectedId == -1) {
            Toast.makeText(
                    this,
                    "Please select a pickup method",
                    Toast.LENGTH_SHORT
            ).show();
            return;
        }

        String pickupMethod;

        if (selectedId == R.id.rbPickup) {
            pickupMethod = "Self Pickup";
        } else {
            pickupMethod = "Canteen Collection";
        }

        String userId = auth.getCurrentUser().getUid();
        String email = auth.getCurrentUser().getEmail();

        ArrayList<Map<String, Object>> orderItems =
                new ArrayList<>();

        for (CartManager.CartItem item :
                CartManager.getItems()) {

            Map<String, Object> food = new HashMap<>();

            food.put("foodName", item.foodName);
            food.put("category", item.category);
            food.put("price", item.price);
            food.put("quantity", item.quantity);
            food.put("subtotal", item.getSubtotal());

            orderItems.add(food);
        }

        Map<String, Object> order = new HashMap<>();

        order.put("userId", userId);
        order.put("studentEmail", email);
        order.put("items", orderItems);
        order.put("totalPrice", CartManager.getTotal());
        order.put("pickupMethod", pickupMethod);
        order.put("status", "Pending");
        order.put("createdAt", FieldValue.serverTimestamp());

        btnPlaceOrder.setEnabled(false);

        db.collection("Orders")
                .add(order)
                .addOnSuccessListener(documentReference -> {

                    CartManager.clearCart();

                    Toast.makeText(
                            CheckoutActivity.this,
                            "Order placed successfully!",
                            Toast.LENGTH_LONG
                    ).show();

                    Intent intent = new Intent(
                            CheckoutActivity.this,
                            OrderHistoryActivity.class
                    );

                    intent.setFlags(
                            Intent.FLAG_ACTIVITY_NEW_TASK |
                                    Intent.FLAG_ACTIVITY_CLEAR_TASK
                    );

                    startActivity(intent);
                    finish();
                })
                .addOnFailureListener(e -> {

                    btnPlaceOrder.setEnabled(true);

                    Toast.makeText(
                            CheckoutActivity.this,
                            "Order failed: " + e.getMessage(),
                            Toast.LENGTH_LONG
                    ).show();
                });
    }
}
