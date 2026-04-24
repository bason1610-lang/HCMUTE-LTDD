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
    public ProductAdapter(Context context, List<Product> products) {
        super(context, 0, products);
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

        tvName.setText(product.getName());
        tvMaterial.setText("Chất liệu: " + product.getMaterial());
        
        DecimalFormat formatter = new DecimalFormat("###,###,###");
        tvPrice.setText(formatter.format(product.getPrice()) + " đ");

        // Load ảnh từ URL bằng Glide
        if (product.getImageUrl() != null && !product.getImageUrl().isEmpty()) {
            Glide.with(getContext())
                    .load(product.getImageUrl())
                    .placeholder(android.R.drawable.ic_menu_gallery) // Ảnh mặc định khi đang load
                    .into(imgProduct);
        } else {
            imgProduct.setImageResource(android.R.drawable.ic_menu_gallery);
        }

        return convertView;
    }
}
