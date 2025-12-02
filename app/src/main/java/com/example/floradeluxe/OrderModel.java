package com.example.floradeluxe;

public class OrderModel {
    public String id;       // Firestore document ID
    public String flowerName;
    public String quantity;
    public String color;
    public String message;
    public String address;
    public String userId;

    public OrderModel() {} // Required for Firebase

    public OrderModel(String flowerName, String quantity, String color, String message, String address, String userId) {
        this.flowerName = flowerName;
        this.quantity = quantity;
        this.color = color;
        this.message = message;
        this.address = address;
        this.userId = userId;
    }
}
