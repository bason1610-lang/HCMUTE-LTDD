package com.example.finmarket;

import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ListView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.fragment.app.Fragment;
import androidx.viewpager2.adapter.FragmentStateAdapter;
import androidx.viewpager2.widget.ViewPager2;

import com.bumptech.glide.Glide;
import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.google.android.material.floatingactionbutton.FloatingActionButton;
import com.google.android.material.tabs.TabLayout;
import com.google.android.material.tabs.TabLayoutMediator;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.FieldValue;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.Query;
import com.google.firebase.firestore.QueryDocumentSnapshot;

import java.text.DecimalFormat;
import java.util.ArrayList;
import java.util.List;

public class MainActivity extends AppCompatActivity implements OrderAdapter.OrderActionListener {

    private FirebaseFirestore firestore;
    private ArrayList<Category> categoryList;
    private ArrayList<Product> allProductList;
    private CategoryAdapter categoryAdapter;
    private ProductAdapter allProductAdapter;

    private ListView lvCategories;
    private LinearLayout llProductsContainer, llOrdersContainer, llBestSellersContainer;
    private View layoutHome, layoutDashboard;
    private View llProfile;
    private TextView tvTitle;
    private FloatingActionButton fabAdd;
    private ImageView imgBanner;

    private TabLayout tabLayoutOrders;
    private ViewPager2 viewPagerOrders;

    private boolean isAdmin = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.listview);

        firestore = FirebaseFirestore.getInstance();
        
        lvCategories = findViewById(R.id.lv_sectors);
        layoutHome = findViewById(R.id.layout_home_container);
        layoutDashboard = findViewById(R.id.layout_dashboard_container_include);
        llProductsContainer = findViewById(R.id.ll_home_products_container);
        llBestSellersContainer = findViewById(R.id.ll_best_sellers_container);
        llOrdersContainer = findViewById(R.id.ll_orders_container);
        llProfile = findViewById(R.id.ll_profile);
        tvTitle = findViewById(R.id.tv_list_title);
        fabAdd = findViewById(R.id.fab_add_sector);
        imgBanner = findViewById(R.id.img_home_banner);

        tabLayoutOrders = findViewById(R.id.tab_layout_main_orders);
        viewPagerOrders = findViewById(R.id.view_pager_main_orders);

        if (imgBanner != null) {
            Glide.with(this)
                .load("https://cdn.pnj.io/images/promo/153/CHARM_1200_X_450.jpg")
                .centerCrop()
                .into(imgBanner);
        }

        categoryList = new ArrayList<>();
        allProductList = new ArrayList<>();

        categoryAdapter = new CategoryAdapter(this, categoryList);
        allProductAdapter = new ProductAdapter(this, allProductList);
        
        lvCategories.setAdapter(categoryAdapter);

        setupNavigation();
        checkUserRole();

        findViewById(R.id.btn_cart_main).setOnClickListener(v -> {
            startActivity(new Intent(MainActivity.this, CartActivity.class));
        });

        findViewById(R.id.btn_logout).setOnClickListener(v -> {
            FirebaseAuth.getInstance().signOut();
            startActivity(new Intent(MainActivity.this, LoginActivity.class));
            finish();
        });

        findViewById(R.id.btn_fav_list).setOnClickListener(v -> {
            startActivity(new Intent(MainActivity.this, FavoriteActivity.class));
        });

        findViewById(R.id.btn_warranty_policy).setOnClickListener(v -> {
            startActivity(new Intent(MainActivity.this, WarrantyActivity.class));
        });

        findViewById(R.id.btn_store_system).setOnClickListener(v -> {
            Toast.makeText(this, "Tính năng Hệ thống cửa hàng đang được cập nhật", Toast.LENGTH_SHORT).show();
        });

        setupOrderButtons();

        fabAdd.setOnClickListener(v -> showAddCategoryDialog());
        
        lvCategories.setOnItemClickListener((parent, view, position, id) -> {
            Category selectedCategory = categoryList.get(position);
            Intent intent = new Intent(MainActivity.this, ProductListActivity.class);
            intent.putExtra("category", selectedCategory);
            intent.putExtra("isAdmin", isAdmin);
            startActivity(intent);
        });

        findViewById(R.id.tv_profile_address_label).setOnClickListener(v -> showUpdateAddressDialog());
        findViewById(R.id.tv_profile_address).setOnClickListener(v -> showUpdateAddressDialog());
        
        findViewById(R.id.btn_manage_users).setOnClickListener(v -> {
            startActivity(new Intent(MainActivity.this, UserManagementActivity.class));
        });

        // Nút Quản lý kho hàng (Dành cho Admin)
        if (findViewById(R.id.btn_manage_inventory) != null) {
            findViewById(R.id.btn_manage_inventory).setOnClickListener(v -> {
                startActivity(new Intent(MainActivity.this, InventoryManagementActivity.class));
            });
        }
    }

    private void setupOrderTabs() {
        viewPagerOrders.setAdapter(new OrderPagerAdapter(this));
        new TabLayoutMediator(tabLayoutOrders, viewPagerOrders, (tab, position) -> {
            switch (position) {
                case 0: tab.setText("Chờ xác nhận"); break;
                case 1: tab.setText("Đang giao"); break;
                case 2: tab.setText("Hoàn thành"); break;
                case 3: tab.setText("Đã hủy"); break;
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
                case 0: statuses.add("PENDING"); break;
                case 1: statuses.add("CONFIRMED"); break;
                case 2: statuses.add("DELIVERED"); break;
                case 3: statuses.add("CANCELLED"); break;
            }
            return OrderListFragment.newInstance(statuses, isAdmin);
        }

        @Override
        public int getItemCount() {
            return 4;
        }
    }

    private void showUpdateAddressDialog() {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        View view = LayoutInflater.from(this).inflate(R.layout.dialog_update_address, null);
        EditText etAddress = view.findViewById(R.id.et_update_address);
        
        String currentAddress = ((TextView)findViewById(R.id.tv_profile_address)).getText().toString();
        if (!"Chưa cập nhật địa chỉ".equals(currentAddress)) {
            etAddress.setText(currentAddress);
        }

        builder.setView(view)
                .setTitle("Cập nhật địa chỉ")
                .setPositiveButton("Lưu", (dialog, which) -> {
                    String newAddress = etAddress.getText().toString().trim();
                    updateUserAddress(newAddress);
                })
                .setNegativeButton("Hủy", null)
                .show();
    }

    private void updateUserAddress(String address) {
        String uid = FirebaseAuth.getInstance().getCurrentUser().getUid();
        firestore.collection("users").document(uid)
                .update("address", address)
                .addOnSuccessListener(aVoid -> {
                    Toast.makeText(this, "Cập nhật địa chỉ thành công", Toast.LENGTH_SHORT).show();
                    showProfile();
                });
    }

    private void setupOrderButtons() {
        if (findViewById(R.id.btn_track_order) != null) {
            findViewById(R.id.btn_track_order).setOnClickListener(v -> {
                Intent intent = new Intent(MainActivity.this, OrderManagementActivity.class);
                intent.putExtra("isAdmin", isAdmin);
                intent.putExtra("filterType", "TRACKING");
                startActivity(intent);
            });
        }
    }

    private void checkUserRole() {
        if (FirebaseAuth.getInstance().getCurrentUser() == null) return;
        String uid = FirebaseAuth.getInstance().getCurrentUser().getUid();
        firestore.collection("users").document(uid).get().addOnSuccessListener(documentSnapshot -> {
            User user = documentSnapshot.toObject(User.class);
            if (user != null && "admin".equals(user.getRole())) {
                isAdmin = true;
                setupOrderTabs();
                updateAdminUI();
                showDashboard();
            } else {
                isAdmin = false;
                setupOrderTabs();
                updateUserUI();
                showHome();
            }
        });
    }

    private void updateAdminUI() {
        findViewById(R.id.btn_cart_main).setVisibility(View.GONE);
        BottomNavigationView bottomNav = findViewById(R.id.bottom_navigation);
        bottomNav.getMenu().findItem(R.id.nav_home).setVisible(false);
        bottomNav.getMenu().findItem(R.id.nav_dashboard).setVisible(true);
        bottomNav.getMenu().findItem(R.id.nav_orders).setVisible(true);
        findViewById(R.id.ll_user_stats).setVisibility(View.GONE);
        ((TextView)findViewById(R.id.tv_profile_section_title)).setText("Quản trị hệ thống");
        findViewById(R.id.btn_manage_users).setVisibility(View.VISIBLE);
        findViewById(R.id.view_admin_divider).setVisibility(View.VISIBLE);
        
        // Hiện thêm nút Quản lý kho hàng trong profile admin nếu có
        if (findViewById(R.id.btn_manage_inventory) != null) {
            findViewById(R.id.btn_manage_inventory).setVisibility(View.VISIBLE);
            findViewById(R.id.view_admin_divider_2).setVisibility(View.VISIBLE);
        }

        findViewById(R.id.btn_fav_list).setVisibility(View.GONE);
        findViewById(R.id.view_user_divider_1).setVisibility(View.GONE);
        findViewById(R.id.btn_track_order).setVisibility(View.GONE);
    }

    private void updateUserUI() {
        findViewById(R.id.btn_cart_main).setVisibility(View.VISIBLE);
        BottomNavigationView bottomNav = findViewById(R.id.bottom_navigation);
        bottomNav.getMenu().findItem(R.id.nav_home).setVisible(true);
        bottomNav.getMenu().findItem(R.id.nav_dashboard).setVisible(false);
        bottomNav.getMenu().findItem(R.id.nav_orders).setVisible(false);
        findViewById(R.id.ll_user_stats).setVisibility(View.VISIBLE);
        ((TextView)findViewById(R.id.tv_profile_section_title)).setText("Cá nhân hóa");
        findViewById(R.id.btn_manage_users).setVisibility(View.GONE);
        findViewById(R.id.view_admin_divider).setVisibility(View.GONE);
        if (findViewById(R.id.btn_manage_inventory) != null) {
            findViewById(R.id.btn_manage_inventory).setVisibility(View.GONE);
            findViewById(R.id.view_admin_divider_2).setVisibility(View.GONE);
        }
        findViewById(R.id.btn_fav_list).setVisibility(View.VISIBLE);
        findViewById(R.id.view_user_divider_1).setVisibility(View.VISIBLE);
        findViewById(R.id.btn_track_order).setVisibility(View.VISIBLE);
    }

    private void setupNavigation() {
        BottomNavigationView bottomNav = findViewById(R.id.bottom_navigation);
        bottomNav.setOnItemSelectedListener(item -> {
            int id = item.getItemId();
            if (id == R.id.nav_home) { showHome(); return true; }
            else if (id == R.id.nav_dashboard) { showDashboard(); return true; }
            else if (id == R.id.nav_orders) { showOrders(); return true; }
            else if (id == R.id.nav_categories) { showCategories(); return true; }
            else if (id == R.id.nav_profile) { showProfile(); return true; }
            return false;
        });
    }

    private void showHome() {
        tvTitle.setText("BHS Jewelry");
        layoutHome.setVisibility(View.VISIBLE);
        if (layoutDashboard != null) layoutDashboard.setVisibility(View.GONE);
        lvCategories.setVisibility(View.GONE);
        llOrdersContainer.setVisibility(View.GONE);
        llProfile.setVisibility(View.GONE);
        fabAdd.setVisibility(View.GONE);
        loadBestSellers();
        loadAllProducts();
    }

    private void showDashboard() {
        tvTitle.setText("Thống kê hệ thống");
        layoutHome.setVisibility(View.GONE);
        if (layoutDashboard != null) layoutDashboard.setVisibility(View.VISIBLE);
        lvCategories.setVisibility(View.GONE);
        llOrdersContainer.setVisibility(View.GONE);
        llProfile.setVisibility(View.GONE);
        fabAdd.setVisibility(View.GONE);
        loadDashboardStats();
    }

    private void loadDashboardStats() {
        if (layoutDashboard == null) return;
        
        TextView tvTotalRevenue = layoutDashboard.findViewById(R.id.tv_dash_total_revenue);
        TextView tvTotalOrders = layoutDashboard.findViewById(R.id.tv_dash_total_orders);
        TextView tvTotalUsers = layoutDashboard.findViewById(R.id.tv_dash_total_users);
        TextView tvTotalProducts = layoutDashboard.findViewById(R.id.tv_dash_total_products);
        
        TextView tvPending = layoutDashboard.findViewById(R.id.tv_dash_pending_orders);
        TextView tvDelivered = layoutDashboard.findViewById(R.id.tv_dash_delivered_orders);
        TextView tvCancelled = layoutDashboard.findViewById(R.id.tv_dash_cancelled_orders);
        
        LinearLayout llRecentActivities = layoutDashboard.findViewById(R.id.ll_dash_recent_activities);
        View btnViewAll = layoutDashboard.findViewById(R.id.btn_dash_view_all_orders);
        
        if (btnViewAll != null) {
            btnViewAll.setOnClickListener(v -> {
                BottomNavigationView bottomNav = findViewById(R.id.bottom_navigation);
                bottomNav.setSelectedItemId(R.id.nav_orders);
            });
        }

        // Fetch Orders Stats
        firestore.collection("orders").get().addOnSuccessListener(queryDocumentSnapshots -> {
            int total = queryDocumentSnapshots.size();
            int pending = 0, delivered = 0, cancelled = 0;
            double revenue = 0;
            
            llRecentActivities.removeAllViews();
            List<Order> recentOrders = new ArrayList<>();
            
            for (QueryDocumentSnapshot doc : queryDocumentSnapshots) {
                Order order = doc.toObject(Order.class);
                order.setId(doc.getId()); // Cần set ID vì trong dashboard cần ID
                String status = order.getStatus();
                if ("PENDING".equals(status)) pending++;
                else if ("DELIVERED".equals(status)) {
                    delivered++;
                    revenue += order.getTotalAmount();
                } else if ("CANCELLED".equals(status)) cancelled++;
                
                recentOrders.add(order);
            }
            
            tvTotalOrders.setText(String.valueOf(total));
            tvPending.setText(String.valueOf(pending));
            tvDelivered.setText(String.valueOf(delivered));
            tvCancelled.setText(String.valueOf(cancelled));
            
            DecimalFormat formatter = new DecimalFormat("###,###,###");
            tvTotalRevenue.setText(formatter.format(revenue) + "đ");
            
            // Show top 5 recent orders
            recentOrders.sort((o1, o2) -> Long.compare(o2.getTimestamp(), o1.getTimestamp()));
            int limit = Math.min(recentOrders.size(), 5);
            for (int i = 0; i < limit; i++) {
                addRecentActivity(llRecentActivities, recentOrders.get(i));
            }
        });

        // Fetch Users Count
        firestore.collection("users").get().addOnSuccessListener(queryDocumentSnapshots -> {
            tvTotalUsers.setText(String.valueOf(queryDocumentSnapshots.size()));
        });

        // Fetch Products Count
        firestore.collection("products").get().addOnSuccessListener(queryDocumentSnapshots -> {
            tvTotalProducts.setText(String.valueOf(queryDocumentSnapshots.size()));
        });
    }

    private void addRecentActivity(LinearLayout container, Order order) {
        View view = LayoutInflater.from(this).inflate(R.layout.item_order, container, false);
        
        // Adjusting order item for dashboard
        TextView tvId = view.findViewById(R.id.tv_order_id);
        TextView tvStatus = view.findViewById(R.id.tv_order_status);
        TextView tvAmount = view.findViewById(R.id.tv_order_total);
        TextView tvDate = view.findViewById(R.id.tv_order_date);
        
        DecimalFormat formatter = new DecimalFormat("###,###,###");
        
        if (tvId != null && order.getId() != null) {
            String displayId = order.getId().length() > 8 ? order.getId().substring(0, 8) : order.getId();
            tvId.setText("Đơn hàng: " + displayId);
        }
        if (tvStatus != null) {
            tvStatus.setText(order.getStatus());
            // Style based on status
            if ("DELIVERED".equals(order.getStatus())) tvStatus.setTextColor(getResources().getColor(android.R.color.holo_green_dark));
            else if ("PENDING".equals(order.getStatus())) tvStatus.setTextColor(getResources().getColor(android.R.color.holo_orange_dark));
            else if ("CANCELLED".equals(order.getStatus())) tvStatus.setTextColor(getResources().getColor(android.R.color.holo_red_dark));
        }
        if (tvAmount != null) tvAmount.setText(formatter.format(order.getTotalAmount()) + " đ");
        
        view.setOnClickListener(v -> {
            Intent intent = new Intent(this, OrderDetailActivity.class);
            intent.putExtra("order", order);
            startActivity(intent);
        });

        container.addView(view);
    }

    private void loadBestSellers() {
        firestore.collection("products")
                .orderBy("soldCount", Query.Direction.DESCENDING)
                .limit(10)
                .get()
                .addOnSuccessListener(queryDocumentSnapshots -> {
                    if (llBestSellersContainer != null) {
                        llBestSellersContainer.removeAllViews();
                        DecimalFormat formatter = new DecimalFormat("###,###,###");
                        for (QueryDocumentSnapshot doc : queryDocumentSnapshots) {
                            Product p = doc.toObject(Product.class);
                            p.setId(doc.getId());
                            View itemView = LayoutInflater.from(this).inflate(R.layout.item_product_horizontal, llBestSellersContainer, false);
                            ImageView img = itemView.findViewById(R.id.img_product);
                            TextView name = itemView.findViewById(R.id.tv_product_name);
                            TextView price = itemView.findViewById(R.id.tv_product_price);
                            TextView sold = itemView.findViewById(R.id.tv_sold_count);
                            name.setText(p.getName());
                            price.setText(formatter.format(p.getPrice()) + " đ");
                            sold.setText("Đã bán: " + p.getSoldCount());
                            Glide.with(this).load(p.getImageUrl()).into(img);
                            itemView.setOnClickListener(v -> {
                                Intent intent = new Intent(MainActivity.this, ProductDetailActivity.class);
                                intent.putExtra("product", p);
                                startActivity(intent);
                            });
                            llBestSellersContainer.addView(itemView);
                        }
                    }
                });
    }

    private void showOrders() {
        tvTitle.setText("Quản lý Đơn hàng");
        layoutHome.setVisibility(View.GONE);
        if (layoutDashboard != null) layoutDashboard.setVisibility(View.GONE);
        lvCategories.setVisibility(View.GONE);
        llOrdersContainer.setVisibility(View.VISIBLE);
        llProfile.setVisibility(View.GONE);
        fabAdd.setVisibility(View.GONE);
    }

    private void showCategories() {
        tvTitle.setText("Danh mục sản phẩm");
        layoutHome.setVisibility(View.GONE);
        if (layoutDashboard != null) layoutDashboard.setVisibility(View.GONE);
        lvCategories.setVisibility(View.VISIBLE);
        llOrdersContainer.setVisibility(View.GONE);
        llProfile.setVisibility(View.GONE);
        fabAdd.setVisibility(isAdmin ? View.VISIBLE : View.GONE);
        loadCategories();
    }

    private void showProfile() {
        tvTitle.setText(isAdmin ? "Thông tin Admin" : "Thông tin tài khoản");
        layoutHome.setVisibility(View.GONE);
        if (layoutDashboard != null) layoutDashboard.setVisibility(View.GONE);
        lvCategories.setVisibility(View.GONE);
        llOrdersContainer.setVisibility(View.GONE);
        llProfile.setVisibility(View.VISIBLE);
        fabAdd.setVisibility(View.GONE);
        
        TextView tvEmail = findViewById(R.id.tv_profile_email);
        TextView tvName = findViewById(R.id.tv_profile_name);
        TextView tvAddress = findViewById(R.id.tv_profile_address);
        TextView tvLoyaltyLevel = findViewById(R.id.tv_loyalty_level);
        TextView tvTotalSpent = findViewById(R.id.tv_total_spent);
        TextView tvNextTier = findViewById(R.id.tv_next_tier_info);

        if (FirebaseAuth.getInstance().getCurrentUser() != null) {
            String uid = FirebaseAuth.getInstance().getCurrentUser().getUid();
            syncUserTotalSpent(uid, (newTotal) -> {
                firestore.collection("users").document(uid).get().addOnSuccessListener(doc -> {
                    User u = doc.toObject(User.class);
                    if (u != null) {
                        tvName.setText(u.getFullName() + (isAdmin ? " (Admin)" : ""));
                        tvEmail.setText(u.getEmail());
                        tvAddress.setText((u.getAddress() != null && !u.getAddress().isEmpty()) ? u.getAddress() : "Chưa cập nhật địa chỉ");
                        DecimalFormat formatter = new DecimalFormat("###,###,###");
                        tvLoyaltyLevel.setText("HẠNG " + u.getLoyaltyLevel().toUpperCase());
                        tvTotalSpent.setText(formatter.format(u.getTotalSpent()) + " đ");
                        updateNextTierInfo(u, tvNextTier);
                    }
                });
            });
        }
    }

    private interface SyncCallback { void onSyncComplete(double newTotal); }
    private void syncUserTotalSpent(String uid, SyncCallback callback) {
        firestore.collection("orders").whereEqualTo("userId", uid).whereEqualTo("status", "DELIVERED").get()
                .addOnSuccessListener(queryDocumentSnapshots -> {
                    double total = 0;
                    for (QueryDocumentSnapshot doc : queryDocumentSnapshots) {
                        Order order = doc.toObject(Order.class);
                        total += order.getTotalAmount();
                    }
                    final double finalTotal = total;
                    firestore.collection("users").document(uid).update("totalSpent", finalTotal)
                            .addOnSuccessListener(aVoid -> callback.onSyncComplete(finalTotal))
                            .addOnFailureListener(e -> callback.onSyncComplete(finalTotal));
                });
    }

    private void updateNextTierInfo(User u, TextView tvNextTier) {
        double spent = u.getTotalSpent();
        DecimalFormat formatter = new DecimalFormat("###,###,###");
        if (spent < 30000000) tvNextTier.setText("Bạc: còn thiếu " + formatter.format(30000000 - spent) + " đ");
        else if (spent < 100000000) tvNextTier.setText("Vàng: còn thiếu " + formatter.format(100000000 - spent) + " đ");
        else if (spent < 150000000) tvNextTier.setText("Kim cương: còn thiếu " + formatter.format(150000000 - spent) + " đ");
        else tvNextTier.setText("Bạn đã đạt hạng cao nhất!");
    }

    private void loadAllProducts() {
        firestore.collection("products").orderBy("name", Query.Direction.ASCENDING).get().addOnSuccessListener(queryDocumentSnapshots -> {
            allProductList.clear();
            llProductsContainer.removeAllViews();
            for (QueryDocumentSnapshot doc : queryDocumentSnapshots) {
                Product p = doc.toObject(Product.class);
                p.setId(doc.getId());
                allProductList.add(p);
                View itemView = allProductAdapter.getView(allProductList.size() - 1, null, llProductsContainer);
                itemView.setOnClickListener(v -> {
                    Intent intent = new Intent(MainActivity.this, ProductDetailActivity.class);
                    intent.putExtra("product", p);
                    startActivity(intent);
                });
                llProductsContainer.addView(itemView);
            }
        });
    }

    @Override
    public void onAction(Order order) {
        if (isAdmin) {
            if ("PENDING".equals(order.getStatus())) updateOrderStatus(order, "CONFIRMED");
            else if ("CONFIRMED".equals(order.getStatus())) updateOrderStatus(order, "DELIVERED");
        }
    }

    private void updateOrderStatus(Order order, String newStatus) {
        firestore.collection("orders").document(order.getId()).update("status", newStatus).addOnSuccessListener(aVoid -> {
            Toast.makeText(this, "Cập nhật trạng thái thành công", Toast.LENGTH_SHORT).show();
            if ("DELIVERED".equals(newStatus)) {
                updateSoldCountAndStock(order); // TRỪ KHO Ở ĐÂY
                updateUserTotalSpent(order);
            }
            setupOrderTabs();
        });
    }

    private void updateSoldCountAndStock(Order order) {
        if (order.getItems() == null) return;
        for (CartItem item : order.getItems()) {
            // Trừ kho và tăng số lượng bán
            firestore.collection("products").document(item.getProductId())
                    .update("soldCount", FieldValue.increment(item.getQuantity()),
                            "stockQuantity", FieldValue.increment(-item.getQuantity()));
        }
    }

    private void updateUserTotalSpent(Order order) {
        firestore.collection("users").document(order.getUserId()).update("totalSpent", FieldValue.increment(order.getTotalAmount()));
    }

    private void loadCategories() {
        firestore.collection("categories").get().addOnSuccessListener(queryDocumentSnapshots -> {
            categoryList.clear();
            for (QueryDocumentSnapshot doc : queryDocumentSnapshots) {
                Category c = doc.toObject(Category.class);
                c.setId(doc.getId());
                categoryList.add(c);
            }
            categoryAdapter.notifyDataSetChanged();
        });
    }

    private void showAddCategoryDialog() {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        View view = LayoutInflater.from(this).inflate(R.layout.dialog_add_sector, null);
        EditText etName = view.findViewById(R.id.et_sector_name);
        EditText etId = view.findViewById(R.id.et_sector_id);
        builder.setView(view).setTitle("Thêm danh mục").setPositiveButton("Thêm", (dialog, which) -> {
            String name = etName.getText().toString();
            String sIdStr = etId.getText().toString();
            if (!name.isEmpty() && !sIdStr.isEmpty()) {
                Category c = new Category(Integer.parseInt(sIdStr), name);
                firestore.collection("categories").add(c).addOnSuccessListener(doc -> loadCategories());
            }
        }).show();
    }
}
