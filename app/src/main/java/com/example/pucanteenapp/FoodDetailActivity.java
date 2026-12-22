package com.example.pucanteenapp;

import android.os.Bundle;
import android.widget.Button;
import android.widget.SeekBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import java.util.Locale;

public class FoodDetailActivity extends AppCompatActivity {

    TextView tvFoodName;
    TextView tvCategory;
    TextView tvPrice;
    TextView tvQuantity;
    TextView tvTotalPrice;

    SeekBar seekQuantity;

    Button btnConfirmQuantity;

    String foodName;
    String category;

    double price;

    int quantity = 1;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_food_detail);

        tvFoodName = findViewById(R.id.tvFoodName);
        tvCategory = findViewById(R.id.tvCategory);
        tvPrice = findViewById(R.id.tvPrice);
        tvQuantity = findViewById(R.id.tvQuantity);
        tvTotalPrice = findViewById(R.id.tvTotalPrice);

        seekQuantity = findViewById(R.id.seekQuantity);
        btnConfirmQuantity =
                findViewById(R.id.btnConfirmQuantity);

        // Receive food information from MenuActivity
        foodName = getIntent().getStringExtra("foodName");
        category = getIntent().getStringExtra("category");

        price = getIntent().getDoubleExtra("price", 0);

        if (foodName == null) {
            foodName = "Unknown Food";
        }

        if (category == null) {
            category = "Other";
        }

        // Display food information
        tvFoodName.setText(foodName);

        tvCategory.setText("Category: " + category);

        tvPrice.setText(String.format(
                Locale.getDefault(),
                "Price: Rp %,.0f",
                price
        ));

        // Initialize quantity
        seekQuantity.setProgress(1);

        updateTotalPrice();

        // Quantity selection using SeekBar
        seekQuantity.setOnSeekBarChangeListener(
                new SeekBar.OnSeekBarChangeListener() {

                    @Override
                    public void onProgressChanged(
                            SeekBar seekBar,
                            int progress,
                            boolean fromUser) {

                        quantity = Math.max(1, progress);

                        updateTotalPrice();
                    }

                    @Override
                    public void onStartTrackingTouch(
                            SeekBar seekBar) {
                    }

                    @Override
                    public void onStopTrackingTouch(
                            SeekBar seekBar) {
                    }
                }
        );

        // Confirm quantity
        btnConfirmQuantity.setOnClickListener(v -> {

            double total = price * quantity;

            Toast.makeText(
                    FoodDetailActivity.this,
                    foodName + " x " + quantity
                            + " selected.\nTotal: Rp "
                            + String.format(
                            Locale.getDefault(),
                            "%,.0f",
                            total
                    ),
                    Toast.LENGTH_LONG
            ).show();
        });
    }

    private void updateTotalPrice() {

        tvQuantity.setText("Quantity: " + quantity);

        double total = price * quantity;

        tvTotalPrice.setText(String.format(
                Locale.getDefault(),
                "Total: Rp %,.0f",
                total
        ));
    }
}
