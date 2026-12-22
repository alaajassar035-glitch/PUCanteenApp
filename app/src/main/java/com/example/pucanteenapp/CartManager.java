package com.example.pucanteenapp;

import java.util.ArrayList;

public class CartManager {

    private static final ArrayList<CartItem> cartItems =
            new ArrayList<>();

    public static class CartItem {

        String foodName;
        String category;
        double price;
        int quantity;

        public CartItem(String foodName, String category,
                        double price, int quantity) {

            this.foodName = foodName;
            this.category = category;
            this.price = price;
            this.quantity = quantity;
        }

        public double getSubtotal() {
            return price * quantity;
        }
    }

    public static void addItem(String foodName, String category,
                               double price, int quantity) {

        for (CartItem item : cartItems) {

            if (item.foodName.equals(foodName)) {
                item.quantity += quantity;
                return;
            }
        }

        cartItems.add(new CartItem(
                foodName, category, price, quantity
        ));
    }

    public static ArrayList<CartItem> getItems() {
        return cartItems;
    }

    public static double getTotal() {

        double total = 0;

        for (CartItem item : cartItems) {
            total += item.getSubtotal();
        }

        return total;
    }

    public static void removeItem(int position) {

        if (position >= 0 && position < cartItems.size()) {
            cartItems.remove(position);
        }
    }

    public static void clearCart() {
        cartItems.clear();
    }

    public static boolean isEmpty() {
        return cartItems.isEmpty();
    }
}
