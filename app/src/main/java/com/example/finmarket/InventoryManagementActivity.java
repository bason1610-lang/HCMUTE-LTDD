package com.example.finmarket;

import android.os.Bundle;
import android.text.InputType;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.BaseAdapter;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.ListView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import com.bumptech.glide.Glide;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.QueryDocumentSnapshot;

import java.util.ArrayList;
import java.util.List;

public class InventoryManagementActivity extends AppCompatActivity {

    private FirebaseFirestore firestore;
    private List<Product> productList;
    private InventoryAdapter adapter;
    private ListView lvInventory;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_inventory_management);

        firestore = FirebaseFirestore.getInstance();
        lvInventory = findViewById(R.id.lv_inventory);
        productList = new ArrayList<>();
        adapter = new InventoryAdapter();
        lvInventory.setAdapter(adapter);

        findViewById(R.id.btn_inventory_back).setOnClickListener(v -> finish());

        loadProducts();
    }

    private void loadProducts() {
        firestore.collection("products").get().addOnSuccessListener(queryDocumentSnapshots -> {
            productList.clear();
            for (QueryDocumentSnapshot doc : queryDocumentSnapshots) {
                Product p = doc.toObject(Product.class);
                p.setId(doc.getId());
                productList.add(p);
            }
            adapter.notifyDataSetChanged();
        }).addOnFailureListener(e -> Toast.makeText(this, "Lỗi tải sản phẩm: " + e.getMessage(), Toast.LENGTH_SHORT).show());
    }

    private void showEditStockDialog(Product product) {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle("Cập nhật số lượng tồn kho");

        final EditText input = new EditText(this);
        input.setInputType(InputType.TYPE_CLASS_NUMBER);
        input.setText(String.valueOf(product.getStockQuantity()));
        input.setPadding(50, 20, 50, 20);
        builder.setView(input);

        builder.setPositiveButton("Cập nhật", (dialog, which) -> {
            String val = input.getText().toString().trim();
            if (!val.isEmpty()) {
                int newQuantity = Integer.parseInt(val);
                updateStock(product, newQuantity);
            }
        });
        builder.setNegativeButton("Hủy", null);
        builder.show();
    }

    private void updateStock(Product product, int newQuantity) {
        firestore.collection("products").document(product.getId())
                .update("stockQuantity", newQuantity)
                .addOnSuccessListener(aVoid -> {
                    product.setStockQuantity(newQuantity);
                    adapter.notifyDataSetChanged();
                    Toast.makeText(this, "Cập nhật thành công", Toast.LENGTH_SHORT).show();
                })
                .addOnFailureListener(e -> Toast.makeText(this, "Lỗi cập nhật: " + e.getMessage(), Toast.LENGTH_SHORT).show());
    }

    private class InventoryAdapter extends BaseAdapter {
        @Override
        public int getCount() { return productList.size(); }
        @Override
        public Object getItem(int position) { return productList.get(position); }
        @Override
        public long getItemId(int position) { return position; }

        @Override
        public View getView(int position, View convertView, ViewGroup parent) {
            if (convertView == null) {
                convertView = LayoutInflater.from(InventoryManagementActivity.this).inflate(R.layout.item_inventory, parent, false);
            }

            Product product = productList.get(position);
            
            ImageView img = convertView.findViewById(R.id.img_inv_product);
            TextView name = convertView.findViewById(R.id.tv_inv_product_name);
            TextView material = convertView.findViewById(R.id.tv_inv_product_material);
            TextView stock = convertView.findViewById(R.id.tv_inv_stock_quantity);
            View btnEdit = convertView.findViewById(R.id.btn_inv_edit_stock);

            name.setText(product.getName());
            material.setText(product.getMaterial());
            stock.setText(String.valueOf(product.getStockQuantity()));

            if (product.getImageUrl() != null && !product.getImageUrl().isEmpty()) {
                Glide.with(InventoryManagementActivity.this).load(product.getImageUrl()).into(img);
            }

            btnEdit.setOnClickListener(v -> showEditStockDialog(product));

            return convertView;
        }
    }
}
