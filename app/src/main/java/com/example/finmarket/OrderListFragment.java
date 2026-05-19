package com.example.finmarket;

import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ListView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.FieldValue;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.ListenerRegistration;
import com.google.firebase.firestore.Query;
import com.google.firebase.firestore.QueryDocumentSnapshot;

import java.util.ArrayList;
import java.util.List;

public class OrderListFragment extends Fragment implements OrderAdapter.OrderActionListener {

    private static final String ARG_STATUSES = "statuses";
    private static final String ARG_IS_ADMIN = "isAdmin";

    private FirebaseFirestore firestore;
    private String userId;
    private List<String> targetStatuses;
    private boolean isAdmin;
    
    private List<Order> orderList;
    private OrderAdapter adapter;
    private ListenerRegistration orderListener;
    
    private ListView lvOrders;
    private TextView tvEmpty;

    public static OrderListFragment newInstance(ArrayList<String> statuses, boolean isAdmin) {
        OrderListFragment fragment = new OrderListFragment();
        Bundle args = new Bundle();
        args.putStringArrayList(ARG_STATUSES, statuses);
        args.putBoolean(ARG_IS_ADMIN, isAdmin);
        fragment.setArguments(args);
        return fragment;
    }

    @Override
    public void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        if (getArguments() != null) {
            targetStatuses = getArguments().getStringArrayList(ARG_STATUSES);
            isAdmin = getArguments().getBoolean(ARG_IS_ADMIN);
        }
        firestore = FirebaseFirestore.getInstance();
        if (FirebaseAuth.getInstance().getCurrentUser() != null) {
            userId = FirebaseAuth.getInstance().getCurrentUser().getUid();
        }
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_order_list, container, false);
        
        lvOrders = view.findViewById(R.id.lv_orders);
        tvEmpty = view.findViewById(R.id.tv_empty_orders);
        
        orderList = new ArrayList<>();
        adapter = new OrderAdapter(getContext(), orderList, isAdmin, this);
        lvOrders.setAdapter(adapter);
        
        lvOrders.setOnItemClickListener((parent, v, position, id) -> {
            Order selectedOrder = orderList.get(position);
            Intent intent = new Intent(getActivity(), OrderDetailActivity.class);
            intent.putExtra("order", selectedOrder);
            startActivity(intent);
        });
        
        return view;
    }

    @Override
    public void onStart() {
        super.onStart();
        startOrderListener();
    }

    @Override
    public void onStop() {
        super.onStop();
        if (orderListener != null) {
            orderListener.remove();
        }
    }

    private void startOrderListener() {
        if (userId == null && !isAdmin) return;

        Query query = firestore.collection("orders");
        
        if (!isAdmin) {
            query = query.whereEqualTo("userId", userId);
        }

        // Tối ưu hóa: Sử dụng whereEqualTo nếu chỉ có 1 trạng thái để tránh yêu cầu index phức tạp
        if (targetStatuses != null && !targetStatuses.isEmpty()) {
            if (targetStatuses.size() == 1) {
                query = query.whereEqualTo("status", targetStatuses.get(0));
            } else {
                query = query.whereIn("status", targetStatuses);
            }
        }

        // Thử sắp xếp theo thời gian
        final Query finalQuery = query.orderBy("timestamp", Query.Direction.DESCENDING);

        orderListener = finalQuery.addSnapshotListener((value, error) -> {
            if (error != null) {
                // Nếu lỗi (thường do thiếu index), thực hiện fallback tải không sắp xếp
                fetchOrdersFallback();
                return;
            }

            if (value != null) {
                updateUIWithOrders(value);
            }
        });
    }

    private void fetchOrdersFallback() {
        Query query = firestore.collection("orders");
        if (!isAdmin) {
            query = query.whereEqualTo("userId", userId);
        }
        
        if (targetStatuses != null && !targetStatuses.isEmpty()) {
            if (targetStatuses.size() == 1) {
                query = query.whereEqualTo("status", targetStatuses.get(0));
            } else {
                query = query.whereIn("status", targetStatuses);
            }
        }
        
        query.get().addOnSuccessListener(value -> {
            updateUIWithOrders(value);
        }).addOnFailureListener(e -> {
            if (getContext() != null) {
                Toast.makeText(getContext(), "Lỗi tải đơn hàng: " + e.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void updateUIWithOrders(com.google.firebase.firestore.QuerySnapshot value) {
        orderList.clear();
        for (QueryDocumentSnapshot doc : value) {
            Order order = doc.toObject(Order.class);
            order.setId(doc.getId());
            orderList.add(order);
        }
        
        // Sắp xếp thủ công trong bộ nhớ để đảm bảo luôn có thứ tự mới nhất
        orderList.sort((o1, o2) -> Long.compare(o2.getTimestamp(), o1.getTimestamp()));

        adapter.notifyDataSetChanged();
        if (tvEmpty != null) {
            tvEmpty.setVisibility(orderList.isEmpty() ? View.VISIBLE : View.GONE);
        }
    }

    @Override
    public void onAction(Order order) {
        if (isAdmin) {
            if ("PENDING".equals(order.getStatus())) {
                updateOrderStatus(order, "CONFIRMED");
            } else if ("CONFIRMED".equals(order.getStatus())) {
                updateOrderStatus(order, "DELIVERED");
            }
        }
    }

    private void updateOrderStatus(Order order, String newStatus) {
        firestore.collection("orders").document(order.getId())
                .update("status", newStatus)
                .addOnSuccessListener(aVoid -> {
                    if (getContext() != null) {
                        Toast.makeText(getContext(), "Cập nhật thành công", Toast.LENGTH_SHORT).show();
                    }
                });
    }
}
