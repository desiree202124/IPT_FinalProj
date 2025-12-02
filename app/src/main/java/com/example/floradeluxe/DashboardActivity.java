package com.example.floradeluxe;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.ListView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;

import java.util.ArrayList;

public class DashboardActivity extends AppCompatActivity {

    private ListView listOrders;
    private ArrayList<OrderModel> orderList;
    private ArrayAdapter<String> adapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_shop_selection);

        Button btnRoses = findViewById(R.id.btnRoses);
        Button btnTulips = findViewById(R.id.btnTulips);
        Button btnLilies = findViewById(R.id.btnLilies);
        Button btnSunflowers = findViewById(R.id.btnSunflowers);
        Button btnLogout = findViewById(R.id.btnLogout);

        listOrders = findViewById(R.id.listOrders);
        orderList = new ArrayList<>();
        adapter = new ArrayAdapter<>(this, android.R.layout.simple_list_item_1, new ArrayList<>());
        listOrders.setAdapter(adapter);

        FirebaseAuth auth = FirebaseAuth.getInstance();
        String uid = auth.getCurrentUser().getUid();
        FirebaseFirestore db = FirebaseFirestore.getInstance();

        // Load Orders from Firebase
        db.collection("orders").whereEqualTo("userId", uid)
                .addSnapshotListener((value, error) -> {
                    orderList.clear();
                    adapter.clear();
                    if (value != null) {
                        for (DocumentSnapshot doc : value) {
                            OrderModel order = doc.toObject(OrderModel.class);
                            order.id = doc.getId();
                            orderList.add(order);
                            adapter.add(order.flowerName + " • " + order.quantity + " pcs");
                        }
                        adapter.notifyDataSetChanged();
                    }
                });

        // Flower button listener
        View.OnClickListener flowerClickListener = v -> {
            String selectedFlower = (String) v.getTag();
            Intent intent = new Intent(DashboardActivity.this, OrderDetailsActivity.class);
            intent.putExtra("FLOWER_NAME", selectedFlower);
            startActivity(intent);
        };

        btnRoses.setOnClickListener(flowerClickListener);
        btnTulips.setOnClickListener(flowerClickListener);
        btnLilies.setOnClickListener(flowerClickListener);
        btnSunflowers.setOnClickListener(flowerClickListener);

        // Logout
        btnLogout.setOnClickListener(v -> {
            auth.signOut();
            Intent intent = new Intent(DashboardActivity.this, LoginActivity.class);
            intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_NEW_TASK);
            startActivity(intent);
            finish();
        });

        // Click on order to update/delete
        listOrders.setOnItemClickListener((parent, view, position, id) -> {
            OrderModel order = orderList.get(position);

            AlertDialog.Builder dialog = new AlertDialog.Builder(DashboardActivity.this);
            dialog.setTitle("Order Options");
            dialog.setItems(new String[]{"Update", "Delete", "Close"}, (d, which) -> {
                if (which == 0) {
                    // Update
                    Intent i = new Intent(DashboardActivity.this, OrderDetailsActivity.class);
                    i.putExtra("ORDER_ID", order.id);
                    i.putExtra("FLOWER_NAME", order.flowerName);
                    startActivity(i);
                } else if (which == 1) {
                    // Delete
                    db.collection("orders").document(order.id).delete()
                            .addOnSuccessListener(aVoid ->
                                    Toast.makeText(DashboardActivity.this, "Order Deleted!", Toast.LENGTH_SHORT).show()
                            )
                            .addOnFailureListener(e ->
                                    Toast.makeText(DashboardActivity.this, "Failed: " + e.getMessage(), Toast.LENGTH_SHORT).show()
                            );
                }
            });
            dialog.show();
        });
    }
}
