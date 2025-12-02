package com.example.floradeluxe;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.DocumentReference;
import com.google.firebase.firestore.FirebaseFirestore;

public class OrderDetailsActivity extends AppCompatActivity {

    private String selectedFlower;
    private String orderId = null; // Firestore document ID for update
    private TextView txtFlowerName;
    private EditText etQuantity, etColor, etCardMessage, etAddress;
    private Button btnPlaceOrder;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_order_details);

        txtFlowerName = findViewById(R.id.txtFlowerName);
        etQuantity = findViewById(R.id.etQuantity);
        etColor = findViewById(R.id.etColor);
        etCardMessage = findViewById(R.id.etCardMessage);
        etAddress = findViewById(R.id.etAddress);
        btnPlaceOrder = findViewById(R.id.btnPlaceOrder);

        FirebaseAuth auth = FirebaseAuth.getInstance();
        String uid = auth.getCurrentUser().getUid();
        FirebaseFirestore db = FirebaseFirestore.getInstance();

        // Check if this is for updating an existing order
        if (getIntent().hasExtra("ORDER_ID")) {
            orderId = getIntent().getStringExtra("ORDER_ID");
            selectedFlower = getIntent().getStringExtra("FLOWER_NAME");

            txtFlowerName.setText("Flower: " + selectedFlower);

            // Load existing data from Firestore
            db.collection("orders").document(orderId).get()
                    .addOnSuccessListener(doc -> {
                        if (doc.exists()) {
                            etQuantity.setText(doc.getString("quantity"));
                            etColor.setText(doc.getString("color"));
                            etCardMessage.setText(doc.getString("message"));
                            etAddress.setText(doc.getString("address"));
                        }
                    });
        } else {
            selectedFlower = getIntent().getStringExtra("FLOWER_NAME");
            txtFlowerName.setText("Flower: " + selectedFlower);
        }

        btnPlaceOrder.setOnClickListener(v -> {
            String quantity = etQuantity.getText().toString().trim();
            String color = etColor.getText().toString().trim();
            String message = etCardMessage.getText().toString().trim();
            String address = etAddress.getText().toString().trim();

            if (quantity.isEmpty() || color.isEmpty() || address.isEmpty()) {
                Toast.makeText(this, "Please fill in Quantity, Color, and Address.", Toast.LENGTH_LONG).show();
                return;
            }

            if (orderId != null) {
                // Update existing order
                DocumentReference docRef = db.collection("orders").document(orderId);
                docRef.update(
                        "quantity", quantity,
                        "color", color,
                        "message", message,
                        "address", address
                ).addOnSuccessListener(aVoid -> {
                    Toast.makeText(this, "Order Updated!", Toast.LENGTH_SHORT).show();
                    goBackToDashboard();
                }).addOnFailureListener(e ->
                        Toast.makeText(this, "Update Failed: " + e.getMessage(), Toast.LENGTH_SHORT).show()
                );
            } else {
                // Add new order
                OrderModel order = new OrderModel(selectedFlower, quantity, color, message, address, uid);
                db.collection("orders")
                        .add(order)
                        .addOnSuccessListener(doc -> {
                            Toast.makeText(this, "Order Placed!", Toast.LENGTH_SHORT).show();
                            goBackToDashboard();
                        })
                        .addOnFailureListener(e ->
                                Toast.makeText(this, "Failed: " + e.getMessage(), Toast.LENGTH_SHORT).show()
                        );
            }
        });
    }

    private void goBackToDashboard() {
        Intent intent = new Intent(OrderDetailsActivity.this, DashboardActivity.class);
        intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP);
        startActivity(intent);
        finish();
    }
}
