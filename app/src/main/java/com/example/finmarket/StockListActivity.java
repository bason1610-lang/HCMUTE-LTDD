package com.example.finmarket;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.ListView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.QueryDocumentSnapshot;

import java.util.ArrayList;
import java.util.List;

public class StockListActivity extends AppCompatActivity {

    private FirebaseFirestore firestore;
    private List<Stock> stockList;
    private StockAdapter adapter;
    private Sector currentSector;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_stock_list);

        currentSector = (Sector) getIntent().getSerializableExtra("sector");
        if (currentSector == null) {
            finish();
            return;
        }

        TextView tvTitle = findViewById(R.id.tv_sector_title);
        tvTitle.setText(currentSector.getName());
        ImageButton btnBack = findViewById(R.id.btn_back);
        btnBack.setOnClickListener(v -> finish());

        firestore = FirebaseFirestore.getInstance();
        stockList = new ArrayList<>();

        ListView lvStocks = findViewById(R.id.lv_stocks);
        adapter = new StockAdapter(this, stockList);
        lvStocks.setAdapter(adapter);

        loadStocks();

        findViewById(R.id.fab_add_stock).setOnClickListener(v -> showAddStockDialog());

        lvStocks.setOnItemLongClickListener((parent, view, position, id) -> {
            showStockOptionsDialog(stockList.get(position));
            return true;
        });
    }

    private void loadStocks() {
        firestore.collection("stocks")
                .whereEqualTo("sectorId", currentSector.getSectorId())
                .get()
                .addOnSuccessListener(queryDocumentSnapshots -> {
                    stockList.clear();
                    for (QueryDocumentSnapshot doc : queryDocumentSnapshots) {
                        Stock stock = doc.toObject(Stock.class);
                        stock.setId(doc.getId());
                        stockList.add(stock);
                    }
                    adapter.notifyDataSetChanged();
                });
    }

    private void showAddStockDialog() {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        View view = LayoutInflater.from(this).inflate(R.layout.dialog_add_stock, null);
        EditText etSymbol = view.findViewById(R.id.et_stock_symbol);
        EditText etName = view.findViewById(R.id.et_stock_name);
        EditText etPrice = view.findViewById(R.id.et_stock_price);
        EditText etChange = view.findViewById(R.id.et_stock_change);

        builder.setView(view)
                .setTitle("Thêm chứng khoán")
                .setPositiveButton("Thêm", (dialog, which) -> {
                    Stock stock = new Stock(
                            etSymbol.getText().toString(),
                            etName.getText().toString(),
                            Double.parseDouble(etPrice.getText().toString()),
                            Double.parseDouble(etChange.getText().toString()),
                            currentSector.getSectorId()
                    );
                    firestore.collection("stocks").add(stock).addOnSuccessListener(doc -> loadStocks());
                })
                .setNegativeButton("Hủy", null)
                .show();
    }

    private void showStockOptionsDialog(Stock stock) {
        String[] options = {"Sửa", "Xóa"};
        new AlertDialog.Builder(this)
                .setTitle(stock.getSymbol())
                .setItems(options, (dialog, which) -> {
                    if (which == 0) showEditStockDialog(stock);
                    else deleteStock(stock);
                }).show();
    }

    private void showEditStockDialog(Stock stock) {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        View view = LayoutInflater.from(this).inflate(R.layout.dialog_add_stock, null);
        EditText etSymbol = view.findViewById(R.id.et_stock_symbol);
        EditText etName = view.findViewById(R.id.et_stock_name);
        EditText etPrice = view.findViewById(R.id.et_stock_price);
        EditText etChange = view.findViewById(R.id.et_stock_change);

        etSymbol.setText(stock.getSymbol());
        etName.setText(stock.getName());
        etPrice.setText(String.valueOf(stock.getPrice()));
        etChange.setText(String.valueOf(stock.getChange()));

        builder.setView(view)
                .setTitle("Sửa chứng khoán")
                .setPositiveButton("Lưu", (dialog, which) -> {
                    stock.setSymbol(etSymbol.getText().toString());
                    stock.setName(etName.getText().toString());
                    stock.setPrice(Double.parseDouble(etPrice.getText().toString()));
                    stock.setChange(Double.parseDouble(etChange.getText().toString()));
                    firestore.collection("stocks").document(stock.getId()).set(stock).addOnSuccessListener(aVoid -> loadStocks());
                })
                .setNegativeButton("Hủy", null)
                .show();
    }

    private void deleteStock(Stock stock) {
        firestore.collection("stocks").document(stock.getId()).delete().addOnSuccessListener(aVoid -> loadStocks());
    }
}
