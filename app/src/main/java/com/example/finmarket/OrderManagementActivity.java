package com.example.finmarket;

import android.os.Bundle;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.fragment.app.Fragment;
import androidx.viewpager2.adapter.FragmentStateAdapter;
import androidx.viewpager2.widget.ViewPager2;

import com.google.android.material.tabs.TabLayout;
import com.google.android.material.tabs.TabLayoutMediator;

import java.util.ArrayList;

public class OrderManagementActivity extends AppCompatActivity {

    private boolean isAdmin;
    private String filterType;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_order_management);

        isAdmin = getIntent().getBooleanExtra("isAdmin", false);
        filterType = getIntent().getStringExtra("filterType");
        if (filterType == null) filterType = "ALL";

        TextView tvTitle = findViewById(R.id.tv_order_mgmt_title);
        if (isAdmin) {
            tvTitle.setText("Quản lý đơn hàng");
        } else {
            if ("TRACKING".equals(filterType)) {
                tvTitle.setText("Theo dõi đơn hàng");
            } else if ("HISTORY".equals(filterType)) {
                tvTitle.setText("Lịch sử mua hàng");
            }
        }

        findViewById(R.id.btn_order_back).setOnClickListener(v -> finish());

        TabLayout tabLayout = findViewById(R.id.tab_layout_orders);
        ViewPager2 viewPager = findViewById(R.id.view_pager_orders);

        viewPager.setAdapter(new OrderPagerAdapter(this));

        new TabLayoutMediator(tabLayout, viewPager, (tab, position) -> {
            switch (position) {
                case 0:
                    tab.setText("Chờ xác nhận");
                    break;
                case 1:
                    tab.setText("Đang giao");
                    break;
                case 2:
                    tab.setText("Đã hoàn thành");
                    break;
                case 3:
                    tab.setText("Đã hủy");
                    break;
            }
        }).attach();
    }

    private class OrderPagerAdapter extends FragmentStateAdapter {
        public OrderPagerAdapter(@NonNull AppCompatActivity activity) {
            super(activity);
        }

        @NonNull
        @Override
        public Fragment createFragment(int position) {
            ArrayList<String> statuses = new ArrayList<>();
            switch (position) {
                case 0:
                    statuses.add("PENDING");
                    break;
                case 1:
                    statuses.add("CONFIRMED");
                    break;
                case 2:
                    statuses.add("DELIVERED");
                    break;
                case 3:
                    statuses.add("CANCELLED");
                    break;
            }
            return OrderListFragment.newInstance(statuses, isAdmin);
        }

        @Override
        public int getItemCount() {
            return 4; // Tăng lên 4 tab
        }
    }
}
