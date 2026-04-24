package com.example.finmarket;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.TextView;

import com.bumptech.glide.Glide;

import java.text.DecimalFormat;
import java.util.List;

public class CartAdapter extends ArrayAdapter<CartItem> {
    private CartUpdateListener listener;

    public interface CartUpdateListener {
        void onQuantityChanged(CartItem item, int newQuantity);
        void onItemRemoved(CartItem item);
    }

    public CartAdapter(Context context, List<CartItem> items, CartUpdateListener listener) {
        super(context, 0, items);
        this.listener = listener;
    }

    @Override
    public View getView(int position, View convertView, ViewGroup parent) {
        CartItem item = getItem(position);
        if (convertView == null) {
            convertView = LayoutInflater.from(getContext()).inflate(R.layout.item_cart, parent, false);
        }

        ImageView imgProduct = convertView.findViewById(R.id.img_cart_product);
        TextView tvName = convertView.findViewById(R.id.tv_cart_item_name);
        TextView tvPrice = convertView.findViewById(R.id.tv_cart_item_price);
        TextView tvQuantity = convertView.findViewById(R.id.tv_quantity);
        ImageButton btnPlus = convertView.findViewById(R.id.btn_plus);
        ImageButton btnMinus = convertView.findViewById(R.id.btn_minus);
        ImageButton btnRemove = convertView.findViewById(R.id.btn_remove);

        tvName.setText(item.getProductName());
        DecimalFormat formatter = new DecimalFormat("###,###,###");
        tvPrice.setText(formatter.format(item.getPrice()) + " đ");
        tvQuantity.setText(String.valueOf(item.getQuantity()));

        Glide.with(getContext())
                .load(item.getImageUrl())
                .placeholder(android.R.drawable.ic_menu_gallery)
                .into(imgProduct);

        btnPlus.setOnClickListener(v -> listener.onQuantityChanged(item, item.getQuantity() + 1));
        btnMinus.setOnClickListener(v -> {
            if (item.getQuantity() > 1) {
                listener.onQuantityChanged(item, item.getQuantity() - 1);
            }
        });
        btnRemove.setOnClickListener(v -> listener.onItemRemoved(item));

        return convertView;
    }
}
