package com.example.finmarket;

import android.content.Intent;
import android.os.Bundle;
import android.widget.ListView;

import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.QueryDocumentSnapshot;

import java.util.ArrayList;
import java.util.List;

public class FavoriteActivity extends AppCompatActivity {

    private FirebaseFirestore firestore;
    private FirebaseAuth mAuth;
    private List<Product> favoriteList;
    private ProductAdapter adapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_favorite);

        mAuth = FirebaseAuth.getInstance();
        firestore = FirebaseFirestore.getInstance();

        if (mAuth.getCurrentUser() == null) {
            finish();
            return;
        }

        findViewById(R.id.btn_fav_back).setOnClickListener(v -> finish());

        ListView lvFavorites = findViewById(R.id.lv_favorite_items);
        favoriteList = new ArrayList<>();
        adapter = new ProductAdapter(this, favoriteList);
        lvFavorites.setAdapter(adapter);

        loadFavorites();

        lvFavorites.setOnItemClickListener((parent, view, position, id) -> {
            Product selectedProduct = favoriteList.get(position);
            Intent intent = new Intent(FavoriteActivity.this, ProductDetailActivity.class);
            intent.putExtra("product", selectedProduct);
            startActivity(intent);
        });
    }

    private void loadFavorites() {
        String userId = mAuth.getCurrentUser().getUid();
        firestore.collection("users").document(userId).collection("favorites")
                .get()
                .addOnSuccessListener(queryDocumentSnapshots -> {
                    favoriteList.clear();
                    for (QueryDocumentSnapshot doc : queryDocumentSnapshots) {
                        Product product = doc.toObject(Product.class);
                        product.setId(doc.getId());
                        favoriteList.add(product);
                    }
                    adapter.notifyDataSetChanged();
                });
    }
}
