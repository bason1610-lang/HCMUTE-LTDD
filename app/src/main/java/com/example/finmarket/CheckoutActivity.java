package com.example.finmarket;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.RadioButton;
import android.widget.RadioGroup;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.cardview.widget.CardView;

import com.bumptech.glide.Glide;
import com.google.android.material.textfield.TextInputLayout;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.QueryDocumentSnapshot;

import java.util.List;

public class CheckoutActivity extends AppCompatActivity {

    private EditText etName, etPhone, etAddress;
    private TextInputLayout tilAddress;
    private RadioGroup rgAddressChoice, rgPaymentMethod;
    private RadioButton rbSavedAddress;
    private CardView cvBankDetails;
    private ImageView imgQrCode;
    private FirebaseFirestore firestore;
    private String userId;
    private List<CartItem> cartItems;
    private double totalAmount;
    private String savedAddress = "";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_checkout);

        firestore = FirebaseFirestore.getInstance();
        userId = FirebaseAuth.getInstance().getCurrentUser().getUid();
        
        cartItems = (List<CartItem>) getIntent().getSerializableExtra("cartItems");
        totalAmount = getIntent().getDoubleExtra("totalAmount", 0);

        etName = findViewById(R.id.et_checkout_name);
        etPhone = findViewById(R.id.et_checkout_phone);
        etAddress = findViewById(R.id.et_checkout_address);
        tilAddress = findViewById(R.id.til_checkout_address);
        rgAddressChoice = findViewById(R.id.rg_address_choice);
        rbSavedAddress = findViewById(R.id.rb_use_saved_address);

        rgPaymentMethod = findViewById(R.id.rg_payment_method);
        cvBankDetails = findViewById(R.id.cv_bank_details);
        imgQrCode = findViewById(R.id.img_qr_code);

        Button btnConfirm = findViewById(R.id.btn_confirm_order);

        findViewById(R.id.btn_checkout_back).setOnClickListener(v -> finish());

        loadUserInfo();

        rgAddressChoice.setOnCheckedChangeListener((group, checkedId) -> {
            if (checkedId == R.id.rb_use_saved_address) {
                tilAddress.setVisibility(View.GONE);
                etAddress.setText(savedAddress);
            } else {
                tilAddress.setVisibility(View.VISIBLE);
                etAddress.setText("");
            }
        });

        rgPaymentMethod.setOnCheckedChangeListener((group, checkedId) -> {
            if (checkedId == R.id.rb_bank_transfer) {
                cvBankDetails.setVisibility(View.VISIBLE);
                loadQrCode();
            } else {
                cvBankDetails.setVisibility(View.GONE);
            }
        });

        btnConfirm.setOnClickListener(v -> placeOrder());
    }

    private void loadQrCode() {
        // Tạo link VietQR động dựa trên thông tin ngân hàng của bạn
        // Template compact2 hiển thị QR + Logo ngân hàng + Thông tin STK
        String qrUrl = "https://img.vietqr.io/image/tpbank-03785433001-compact2.png" +
                "?amount=" + (int)totalAmount +
                "&addInfo=Thanh toan don hang Finmarket" +
                "&accountName=BA HOAI SON";

        Glide.with(this)
                .load(qrUrl)
                .into(imgQrCode);
    }

    private void loadUserInfo() {
        firestore.collection("users").document(userId).get().addOnSuccessListener(doc -> {
            User user = doc.toObject(User.class);
            if (user != null) {
                etName.setText(user.getFullName());
                etPhone.setText(user.getPhoneNumber());
                if (user.getAddress() != null && !user.getAddress().isEmpty()) {
                    savedAddress = user.getAddress();
                    rbSavedAddress.setText("Sử dụng địa chỉ đã lưu: " + savedAddress);
                    rbSavedAddress.setVisibility(View.VISIBLE);
                    rbSavedAddress.setChecked(true);
                    tilAddress.setVisibility(View.GONE);
                    etAddress.setText(savedAddress);
                }
            }
        });
    }

    private void placeOrder() {
        String name = etName.getText().toString().trim();
        String phone = etPhone.getText().toString().trim();
        String address = etAddress.getText().toString().trim();
        String paymentMethod = rgPaymentMethod.getCheckedRadioButtonId() == R.id.rb_bank_transfer ? "BANK_TRANSFER" : "COD";

        if (name.isEmpty() || phone.isEmpty() || address.isEmpty()) {
            Toast.makeText(this, "Vui lòng nhập đầy đủ thông tin giao hàng", Toast.LENGTH_SHORT).show();
            return;
        }

        Order order = new Order(
                userId, name, address, phone,
                cartItems, totalAmount, "PENDING",
                System.currentTimeMillis(), paymentMethod
        );

        firestore.collection("orders").add(order).addOnSuccessListener(docRef -> {
            clearCart();
            Toast.makeText(this, "Đặt hàng thành công!", Toast.LENGTH_LONG).show();
            Intent intent = new Intent(this, MainActivity.class);
            intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_NEW_TASK);
            startActivity(intent);
            finish();
        });
    }

    private void clearCart() {
        firestore.collection("users").document(userId).collection("cart")
                .get()
                .addOnSuccessListener(queryDocumentSnapshots -> {
                    for (QueryDocumentSnapshot doc : queryDocumentSnapshots) {
                        doc.getReference().delete();
                    }
                });
    }
}
