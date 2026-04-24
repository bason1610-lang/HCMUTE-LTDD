package com.example.finmarket;

import android.content.Context;
import android.graphics.Color;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.TextView;

import java.util.List;

public class StockAdapter extends ArrayAdapter<Stock> {
    public StockAdapter(Context context, List<Stock> stocks) {
        super(context, 0, stocks);
    }

    @Override
    public View getView(int position, View convertView, ViewGroup parent) {
        Stock stock = getItem(position);
        if (convertView == null) {
            convertView = LayoutInflater.from(getContext()).inflate(R.layout.item_stock, parent, false);
        }

        TextView tvSymbol = convertView.findViewById(R.id.tv_stock_symbol);
        TextView tvName = convertView.findViewById(R.id.tv_stock_company);
        TextView tvPrice = convertView.findViewById(R.id.tv_stock_price);
        TextView tvChange = convertView.findViewById(R.id.tv_stock_change);

        tvSymbol.setText(stock.getSymbol());
        tvName.setText(stock.getName()); // Sử dụng getName() thay cho getCompanyName()
        tvPrice.setText(String.valueOf(stock.getPrice()));
        
        String changeStr = (stock.getChange() > 0 ? "+" : "") + stock.getChange() + "%";
        tvChange.setText(changeStr);
        tvChange.setTextColor(stock.getChange() >= 0 ? Color.parseColor("#4CAF50") : Color.RED);

        return convertView;
    }
}
