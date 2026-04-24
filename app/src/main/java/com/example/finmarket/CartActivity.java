package com.example.finmarket;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.ListView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.QueryDocumentSnapshot;

import java.io.Serializable;
import java.text.DecimalFormat;
import java.util.ArrayList;
import java.util.List;

public class CartActivity extends AppCompatActivity implements CartAdapter.CartUpdateListener {

    private FirebaseFirestore firestore;
    private FirebaseAuth mAuth;
    private List<CartItem> cartItems;
    private CartAdapter adapter;
    private TextView tvTotal;
    private String userId;
    private double currentTotal = 0;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_cart);

        mAuth = FirebaseAuth.getInstance();
        firestore = FirebaseFirestore.getInstance();
        
        if (mAuth.getCurrentUser() == null) {
            finish();
            return;
        }
        userId = mAuth.getCurrentUser().getUid();

        tvTotal = findViewById(R.id.tv_cart_total);
        ListView lvCart = findViewById(R.id.lv_cart_items);
        cartItems = new ArrayList<>();
        adapter = new CartAdapter(this, cartItems, this);
        lvCart.setAdapter(adapter);

        findViewById(R.id.btn_cart_back).setOnClickListener(v -> finish());
        
        findViewById(R.id.btn_checkout).setOnClickListener(v -> {
            if (cartItems.isEmpty()) {
                Toast.makeText(this, "Giỏ hàng rỗng!", Toast.LENGTH_SHORT).show();
                return;
            }
            Intent intent = new Intent(this, CheckoutActivity.class);
            intent.putExtra("cartItems", (Serializable) cartItems);
            intent.putExtra("totalAmount", currentTotal);
            startActivity(intent);
        });

        loadCartItems();
    }

    private void loadCartItems() {
        firestore.collection("users").document(userId).collection("cart")
                .get()
                .addOnSuccessListener(queryDocumentSnapshots -> {
                    cartItems.clear();
                    currentTotal = 0;
                    for (QueryDocumentSnapshot doc : queryDocumentSnapshots) {
                        CartItem item = doc.toObject(CartItem.class);
                        item.setId(doc.getId());
                        cartItems.add(item);
                        currentTotal += item.getPrice() * item.getQuantity();
                    }
                    adapter.notifyDataSetChanged();
                    updateTotal(currentTotal);
                });
    }

    private void updateTotal(double total) {
        DecimalFormat formatter = new DecimalFormat("###,###,###");
        tvTotal.setText(formatter.format(total) + " đ");
    }

    @Override
    public void onQuantityChanged(CartItem item, int newQuantity) {
        firestore.collection("users").document(userId).collection("cart")
                .document(item.getId())
                .update("quantity", newQuantity)
                .addOnSuccessListener(aVoid -> loadCartItems());
    }

    @Override
    public void onItemRemoved(CartItem item) {
        firestore.collection("users").document(userId).collection("cart")
                .document(item.getId())
                .delete()
                .addOnSuccessListener(aVoid -> loadCartItems());
    }
}
