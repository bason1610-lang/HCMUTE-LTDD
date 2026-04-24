package com.example.finmarket;

import android.graphics.Color;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import com.bumptech.glide.Glide;

import java.text.DecimalFormat;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

public class OrderDetailActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_order_detail);

        Order order = (Order) getIntent().getSerializableExtra("order");
        if (order == null) {
            finish();
            return;
        }

        findViewById(R.id.btn_detail_back).setOnClickListener(v -> finish());

        TextView tvId = findViewById(R.id.tv_detail_id);
        TextView tvStatus = findViewById(R.id.tv_detail_status);
        TextView tvDate = findViewById(R.id.tv_detail_date);
        TextView tvName = findViewById(R.id.tv_detail_name);
        TextView tvPhone = findViewById(R.id.tv_detail_phone);
        TextView tvAddress = findViewById(R.id.tv_detail_address);
        TextView tvTotal = findViewById(R.id.tv_detail_total);
        LinearLayout llItems = findViewById(R.id.ll_detail_items_container);

        tvId.setText("Mã đơn hàng: #" + (order.getId() != null ? order.getId().toUpperCase() : "N/A"));
        
        String status = order.getStatus();
        tvStatus.setText("Trạng thái: " + getTranslatedStatus(status));
        tvStatus.setTextColor(getStatusColor(status));

        SimpleDateFormat sdf = new SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.getDefault());
        tvDate.setText("Ngày đặt: " + sdf.format(new Date(order.getTimestamp())));

        tvName.setText("Người nhận: " + order.getUserName());
        tvPhone.setText("Số điện thoại: " + order.getPhone());
        tvAddress.setText("Địa chỉ: " + order.getAddress());

        DecimalFormat formatter = new DecimalFormat("###,###,###");
        tvTotal.setText(formatter.format(order.getTotalAmount()) + " đ");

        if (order.getItems() != null) {
            for (CartItem item : order.getItems()) {
                View itemView = LayoutInflater.from(this).inflate(R.layout.item_cart, llItems, false);
                
                TextView name = itemView.findViewById(R.id.tv_cart_item_name);
                TextView price = itemView.findViewById(R.id.tv_cart_item_price);
                TextView qty = itemView.findViewById(R.id.tv_quantity);
                ImageView img = itemView.findViewById(R.id.img_cart_product);
                
                // Hide quantity controls as this is a detail view
                itemView.findViewById(R.id.btn_minus).setVisibility(View.GONE);
                itemView.findViewById(R.id.btn_plus).setVisibility(View.GONE);
                itemView.findViewById(R.id.btn_remove).setVisibility(View.GONE);

                name.setText(item.getProductName());
                price.setText(formatter.format(item.getPrice()) + " đ");
                qty.setText("Số lượng: " + item.getQuantity());

                if (item.getImageUrl() != null && !item.getImageUrl().isEmpty()) {
                    Glide.with(this).load(item.getImageUrl()).into(img);
                }
                
                llItems.addView(itemView);
            }
        }
    }

    private String getTranslatedStatus(String status) {
        if ("PENDING".equals(status)) return "CHỜ XÁC NHẬN";
        if ("CONFIRMED".equals(status)) return "ĐÃ XÁC NHẬN";
        if ("DELIVERED".equals(status)) return "ĐÃ GIAO HÀNG";
        if ("CANCELLED".equals(status)) return "ĐÃ HỦY";
        return status;
    }

    private int getStatusColor(String status) {
        if ("PENDING".equals(status)) return Color.parseColor("#AF9164");
        if ("CONFIRMED".equals(status)) return Color.BLUE;
        if ("DELIVERED".equals(status)) return Color.parseColor("#4CAF50");
        if ("CANCELLED".equals(status)) return Color.RED;
        return Color.BLACK;
    }
}
