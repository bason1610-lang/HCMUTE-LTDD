package com.example.finmarket;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.ImageView;
import android.widget.TextView;

import com.bumptech.glide.Glide;

import java.text.DecimalFormat;
import java.util.List;

public class ProductAdapter extends ArrayAdapter<Product> {
    private boolean isAdmin = false;

    public ProductAdapter(Context context, List<Product> products) {
        super(context, 0, products);
    }

    public ProductAdapter(Context context, List<Product> products, boolean isAdmin) {
        super(context, 0, products);
        this.isAdmin = isAdmin;
    }

    @Override
    public View getView(int position, View convertView, ViewGroup parent) {
        Product product = getItem(position);
        if (convertView == null) {
            convertView = LayoutInflater.from(getContext()).inflate(R.layout.item_product, parent, false);
        }

        ImageView imgProduct = convertView.findViewById(R.id.img_product);
        TextView tvName = convertView.findViewById(R.id.tv_product_name);
        TextView tvMaterial = convertView.findViewById(R.id.tv_product_material);
        TextView tvPrice = convertView.findViewById(R.id.tv_product_price);
        TextView tvStock = convertView.findViewById(R.id.tv_product_stock);

        tvName.setText(product.getName());
        tvMaterial.setText("Chất liệu: " + product.getMaterial());
        
        DecimalFormat formatter = new DecimalFormat("###,###,###");
        tvPrice.setText(formatter.format(product.getPrice()) + " đ");

        if (isAdmin) {
            tvStock.setVisibility(View.VISIBLE);
            tvStock.setText("Kho: " + product.getStockQuantity());
            if (product.getStockQuantity() <= 5) {
                tvStock.setTextColor(getContext().getResources().getColor(android.R.color.holo_red_dark));
            } else {
                tvStock.setTextColor(getContext().getResources().getColor(R.color.gray_text_secondary));
            }
        } else {
            tvStock.setVisibility(View.GONE);
        }

        if (product.getImageUrl() != null && !product.getImageUrl().isEmpty()) {
            Glide.with(getContext())
                    .load(product.getImageUrl())
                    .placeholder(android.R.drawable.ic_menu_gallery)
                    .into(imgProduct);
        } else {
            imgProduct.setImageResource(android.R.drawable.ic_menu_gallery);
        }

        return convertView;
    }
}
