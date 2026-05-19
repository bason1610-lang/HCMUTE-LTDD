package com.example.finmarket;

import android.os.Bundle;
import android.text.InputType;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import com.bumptech.glide.Glide;
import com.google.firebase.firestore.FirebaseFirestore;

import java.text.DecimalFormat;

public class AdminProductDetailActivity extends AppCompatActivity {

    private FirebaseFirestore firestore;
    private Product product;
    
    private ImageView imgProduct;
    private TextView tvName, tvPrice, tvSold, tvStock, tvDescription;
    private Button btnUpdateStock, btnEdit, btnDelete;
    private ImageButton btnBack;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_product_detail_admin);

        firestore = FirebaseFirestore.getInstance();
        product = (Product) getIntent().getSerializableExtra("product");
        
        if (product == null) {
            finish();
            return;
        }

        initViews();
        displayProductInfo();
        
        btnBack.setOnClickListener(v -> finish());
        btnUpdateStock.setOnClickListener(v -> showUpdateStockDialog());
        btnEdit.setOnClickListener(v -> showEditProductDialog());
        btnDelete.setOnClickListener(v -> deleteProduct());
    }

    private void initViews() {
        imgProduct = findViewById(R.id.img_admin_detail_product);
        tvName = findViewById(R.id.tv_admin_detail_name);
        tvPrice = findViewById(R.id.tv_admin_detail_price);
        tvSold = findViewById(R.id.tv_admin_detail_sold);
        tvStock = findViewById(R.id.tv_admin_detail_stock);
        tvDescription = findViewById(R.id.tv_admin_detail_description);
        btnUpdateStock = findViewById(R.id.btn_admin_update_stock);
        btnEdit = findViewById(R.id.btn_admin_edit_product);
        btnDelete = findViewById(R.id.btn_admin_delete_product);
        btnBack = findViewById(R.id.btn_admin_detail_back);
    }

    private void displayProductInfo() {
        tvName.setText(product.getName());
        DecimalFormat formatter = new DecimalFormat("###,###,###");
        tvPrice.setText(formatter.format(product.getPrice()) + " đ");
        tvSold.setText(String.valueOf(product.getSoldCount()));
        tvStock.setText(String.valueOf(product.getStockQuantity()));
        tvDescription.setText(product.getDescription());

        Glide.with(this)
                .load(product.getImageUrl())
                .placeholder(android.R.drawable.ic_menu_gallery)
                .into(imgProduct);
    }

    private void showUpdateStockDialog() {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle("Cập nhật tồn kho");
        final EditText input = new EditText(this);
        input.setInputType(InputType.TYPE_CLASS_NUMBER);
        input.setText(String.valueOf(product.getStockQuantity()));
        builder.setView(input);

        builder.setPositiveButton("Lưu", (dialog, which) -> {
            try {
                int newQty = Integer.parseInt(input.getText().toString());
                firestore.collection("products").document(product.getId())
                        .update("stockQuantity", newQty)
                        .addOnSuccessListener(aVoid -> {
                            product.setStockQuantity(newQty);
                            tvStock.setText(String.valueOf(newQty));
                            Toast.makeText(this, "Cập nhật thành công", Toast.LENGTH_SHORT).show();
                        });
            } catch (Exception e) {
                Toast.makeText(this, "Số lượng không hợp lệ", Toast.LENGTH_SHORT).show();
            }
        });
        builder.setNegativeButton("Hủy", null);
        builder.show();
    }

    private void showEditProductDialog() {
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
                .setTitle("Sửa thông tin sản phẩm")
                .setPositiveButton("Lưu", (dialog, which) -> {
                    product.setName(etName.getText().toString());
                    product.setMaterial(etMaterial.getText().toString());
                    product.setPrice(Double.parseDouble(etPrice.getText().toString()));
                    product.setDescription(etDesc.getText().toString());
                    product.setImageUrl(etImage.getText().toString());
                    
                    firestore.collection("products").document(product.getId())
                            .set(product)
                            .addOnSuccessListener(aVoid -> {
                                displayProductInfo();
                                Toast.makeText(this, "Đã cập nhật thông tin", Toast.LENGTH_SHORT).show();
                            });
                })
                .setNegativeButton("Hủy", null)
                .show();
    }

    private void deleteProduct() {
        new AlertDialog.Builder(this)
                .setTitle("Xác nhận xóa")
                .setMessage("Bạn có chắc chắn muốn xóa sản phẩm này?")
                .setPositiveButton("Xóa", (dialog, which) -> {
                    firestore.collection("products").document(product.getId())
                            .delete()
                            .addOnSuccessListener(aVoid -> {
                                Toast.makeText(this, "Đã xóa sản phẩm", Toast.LENGTH_SHORT).show();
                                finish();
                            });
                })
                .setNegativeButton("Hủy", null)
                .show();
    }
}
