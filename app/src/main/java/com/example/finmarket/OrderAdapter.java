package com.example.finmarket;

import android.content.Context;
import android.graphics.Color;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.TextView;

import java.text.DecimalFormat;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class OrderAdapter extends ArrayAdapter<Order> {
    private OrderActionListener listener;
    private boolean isAdmin;

    public interface OrderActionListener {
        void onAction(Order order);
    }

    public OrderAdapter(Context context, List<Order> orders, boolean isAdmin, OrderActionListener listener) {
        super(context, 0, orders);
        this.isAdmin = isAdmin;
        this.listener = listener;
    }

    @Override
    public View getView(int position, View convertView, ViewGroup parent) {
        Order order = getItem(position);
        if (convertView == null) {
            convertView = LayoutInflater.from(getContext()).inflate(R.layout.item_order, parent, false);
        }

        TextView tvOrderId = convertView.findViewById(R.id.tv_order_id);
        TextView tvStatus = convertView.findViewById(R.id.tv_order_status);
        TextView tvCustomerName = convertView.findViewById(R.id.tv_order_customer_name);
        TextView tvDate = convertView.findViewById(R.id.tv_order_date);
        TextView tvSummary = convertView.findViewById(R.id.tv_order_items_summary);
        TextView tvTotal = convertView.findViewById(R.id.tv_order_total);
        TextView tvPaymentMethod = convertView.findViewById(R.id.tv_order_payment_method);
        Button btnAction = convertView.findViewById(R.id.btn_order_action);

        tvOrderId.setText("Đơn hàng: #" + (order.getId() != null ? order.getId().substring(0, 5).toUpperCase() : "N/A"));
        tvCustomerName.setText("Khách hàng: " + order.getUserName());
        
        // Status display with Vietnamese translation and colors
        String status = order.getStatus();
        if ("PENDING".equals(status)) {
            tvStatus.setText("CHỜ XÁC NHẬN");
            tvStatus.setBackgroundResource(R.drawable.bg_label_gold); // Reuse existing gold bg
            btnAction.setText(isAdmin ? "XÁC NHẬN" : "HỦY ĐƠN");
            btnAction.setVisibility(View.VISIBLE);
            btnAction.setBackgroundTintList(android.content.res.ColorStateList.valueOf(Color.parseColor("#D4AF37")));
        } else if ("CONFIRMED".equals(status)) {
            tvStatus.setText("ĐÃ XÁC NHẬN");
            tvStatus.setBackgroundResource(R.drawable.bg_role_tag_user); // Reuse blue tag
            btnAction.setText(isAdmin ? "GIAO HÀNG" : "HỦY ĐƠN");
            btnAction.setVisibility(View.VISIBLE);
            btnAction.setBackgroundTintList(android.content.res.ColorStateList.valueOf(Color.BLUE));
        } else if ("DELIVERED".equals(status)) {
            tvStatus.setText("ĐÃ HOÀN THÀNH");
            tvStatus.setBackgroundResource(R.drawable.bg_role_tag_admin); // Reuse green tag
            btnAction.setVisibility(View.GONE);
        } else if ("CANCELLED".equals(status)) {
            tvStatus.setText("ĐÃ HỦY");
            tvStatus.setBackgroundResource(R.drawable.bg_role_tag_user); // Fallback color
            tvStatus.setBackgroundTintList(android.content.res.ColorStateList.valueOf(Color.RED));
            btnAction.setVisibility(View.GONE);
        } else {
            tvStatus.setText(status);
            btnAction.setVisibility(View.GONE);
        }

        SimpleDateFormat sdf = new SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.getDefault());
        tvDate.setText("Ngày đặt: " + sdf.format(new Date(order.getTimestamp())));

        // Payment method info
        String pMethod = order.getPaymentMethod();
        if ("BANK_TRANSFER".equals(pMethod)) {
            tvPaymentMethod.setText("Thanh toán: Chuyển khoản");
        } else {
            tvPaymentMethod.setText("Thanh toán: Tiền mặt (COD)");
        }

        SimpleStringBuilder summary = new SimpleStringBuilder();
        if (order.getItems() != null) {
            for (CartItem item : order.getItems()) {
                summary.append(item.getProductName()).append(" x").append(item.getQuantity()).append(", ");
            }
        }
        tvSummary.setText(summary.toString());

        DecimalFormat formatter = new DecimalFormat("###,###,###");
        tvTotal.setText(formatter.format(order.getTotalAmount()) + " đ");

        btnAction.setOnClickListener(v -> listener.onAction(order));

        return convertView;
    }

    private static class SimpleStringBuilder {
        private StringBuilder sb = new StringBuilder();
        public SimpleStringBuilder append(Object s) { sb.append(s); return this; }
        @Override
        public String toString() {
            String res = sb.toString();
            if (res.endsWith(", ")) return res.substring(0, res.length() - 2);
            return res;
        }
    }
}
