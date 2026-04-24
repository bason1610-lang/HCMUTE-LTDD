package com.example.finmarket;

import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.ListView;
import android.widget.TextView;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.floatingactionbutton.FloatingActionButton;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.QueryDocumentSnapshot;

import java.util.ArrayList;
import java.util.List;

public class ProductListActivity extends AppCompatActivity {

    private FirebaseFirestore firestore;
    private List<Product> productList;
    private ProductAdapter adapter;
    private Category currentCategory;
    private boolean isAdmin = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_stock_list);

        currentCategory = (Category) getIntent().getSerializableExtra("category");
        isAdmin = getIntent().getBooleanExtra("isAdmin", false); // Nhận quyền từ MainActivity

        if (currentCategory == null) {
            finish();
            return;
        }

        TextView tvTitle = findViewById(R.id.tv_sector_title);
        tvTitle.setText(currentCategory.getName());
        ImageButton btnBack = findViewById(R.id.btn_back);
        btnBack.setOnClickListener(v -> finish());

        firestore = FirebaseFirestore.getInstance();
        productList = new ArrayList<>();

        ListView lvProducts = findViewById(R.id.lv_stocks);
        adapter = new ProductAdapter(this, productList);
        lvProducts.setAdapter(adapter);

        loadProducts();

        FloatingActionButton fabAdd = findViewById(R.id.fab_add_stock);
        // Chỉ hiện nút thêm sản phẩm nếu là Admin
        fabAdd.setVisibility(isAdmin ? View.VISIBLE : View.GONE);
        fabAdd.setOnClickListener(v -> showAddProductDialog());

        lvProducts.setOnItemClickListener((parent, view, position, id) -> {
            Product selectedProduct = productList.get(position);
            Intent intent = new Intent(ProductListActivity.this, ProductDetailActivity.class);
            intent.putExtra("product", selectedProduct);
            startActivity(intent);
        });

        // Chỉ cho phép Sửa/Xóa nếu là Admin
        if (isAdmin) {
            lvProducts.setOnItemLongClickListener((parent, view, position, id) -> {
                showProductOptionsDialog(productList.get(position));
                return true;
            });
        }
    }

    private void loadProducts() {
        firestore.collection("products")
                .whereEqualTo("categoryId", currentCategory.getCategoryId())
                .get()
                .addOnSuccessListener(queryDocumentSnapshots -> {
                    productList.clear();
                    for (QueryDocumentSnapshot doc : queryDocumentSnapshots) {
                        Product product = doc.toObject(Product.class);
                        product.setId(doc.getId());
                        productList.add(product);
                    }
                    adapter.notifyDataSetChanged();
                });
    }

    private void showAddProductDialog() {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        View view = LayoutInflater.from(this).inflate(R.layout.dialog_add_stock, null);
        EditText etName = view.findViewById(R.id.et_stock_name);
        EditText etMaterial = view.findViewById(R.id.et_stock_symbol);
        EditText etPrice = view.findViewById(R.id.et_stock_price);
        EditText etImage = view.findViewById(R.id.et_stock_image);
        EditText etDesc = view.findViewById(R.id.et_stock_change);

        builder.setView(view)
                .setTitle("Thêm trang sức mới")
                .setPositiveButton("Thêm", (dialog, which) -> {
                    Product product = new Product(
                            etName.getText().toString(),
                            etMaterial.getText().toString(),
                            Double.parseDouble(etPrice.getText().toString()),
                            etDesc.getText().toString(),
                            currentCategory.getCategoryId(),
                            etImage.getText().toString()
                    );
                    firestore.collection("products").add(product).addOnSuccessListener(doc -> loadProducts());
                })
                .setNegativeButton("Hủy", null)
                .show();
    }

    private void showProductOptionsDialog(Product product) {
        String[] options = {"Sửa", "Xóa"};
        new AlertDialog.Builder(this)
                .setTitle(product.getName())
                .setItems(options, (dialog, which) -> {
                    if (which == 0) showEditSectorDialog(product);
                    else deleteProduct(product);
                }).show();
    }

    private void showEditSectorDialog(Product product) {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        View view = LayoutInflater.from(this).inflate(R.layout.dialog_add_stock, null);
        EditText etName = view.findViewById(R.id.et_stock_name);
        EditText etMaterial = view.findViewById(R.id.et_stock_symbol);
        EditText etPrice = view.findViewById(R.id.et_stock_price);
        EditText etImage = view.findViewById(R.id.et_stock_image);
        EditText etDesc = view.findViewById(R.id.et_stock_change);

        etName.setText(product.getName());
        etMaterial.setText(product.getMaterial());
        etPrice.setText(String.valueOf(product.getPrice()));
        etImage.setText(product.getImageUrl());
        etDesc.setText(product.getDescription());

        builder.setView(view)
                .setTitle("Sửa thông tin")
                .setPositiveButton("Lưu", (dialog, which) -> {
                    product.setName(etName.getText().toString());
                    product.setMaterial(etMaterial.getText().toString());
                    product.setPrice(Double.parseDouble(etPrice.getText().toString()));
                    product.setDescription(etDesc.getText().toString());
                    product.setImageUrl(etImage.getText().toString());
                    firestore.collection("products").document(product.getId()).set(product).addOnSuccessListener(aVoid -> loadProducts());
                })
                .setNegativeButton("Hủy", null)
                .show();
    }

    private void deleteProduct(Product product) {
        firestore.collection("products").document(product.getId()).delete().addOnSuccessListener(aVoid -> loadProducts());
    }
}
