package com.example.finmarket;

import android.os.Bundle;
import android.text.TextUtils;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.BaseAdapter;
import android.widget.EditText;
import android.widget.ListView;
import android.widget.RadioGroup;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.QueryDocumentSnapshot;

import java.text.DecimalFormat;
import java.util.ArrayList;
import java.util.List;

public class UserManagementActivity extends AppCompatActivity {

    private FirebaseFirestore firestore;
    private FirebaseAuth mAuth;
    private ListView lvUsers;
    private List<User> userList;
    private UserAdapter adapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_user_management);

        firestore = FirebaseFirestore.getInstance();
        mAuth = FirebaseAuth.getInstance();
        lvUsers = findViewById(R.id.lv_users);
        userList = new ArrayList<>();
        adapter = new UserAdapter();
        lvUsers.setAdapter(adapter);

        findViewById(R.id.btn_user_mgmt_back).setOnClickListener(v -> finish());
        findViewById(R.id.fab_add_user).setOnClickListener(v -> showAddUserDialog());

        loadUsers();
    }

    private void loadUsers() {
        firestore.collection("users").get().addOnSuccessListener(queryDocumentSnapshots -> {
            userList.clear();
            for (QueryDocumentSnapshot doc : queryDocumentSnapshots) {
                User user = doc.toObject(User.class);
                userList.add(user);
            }
            adapter.notifyDataSetChanged();
        });
    }

    private void showAddUserDialog() {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        View view = LayoutInflater.from(this).inflate(R.layout.dialog_add_user, null);
        
        EditText etName = view.findViewById(R.id.et_user_full_name);
        EditText etEmail = view.findViewById(R.id.et_user_email);
        EditText etPhone = view.findViewById(R.id.et_user_phone);
        EditText etPass = view.findViewById(R.id.et_user_password);
        RadioGroup rgRole = view.findViewById(R.id.rg_role);

        builder.setView(view)
                .setPositiveButton("Tạo", (dialog, which) -> {
                    String name = etName.getText().toString().trim();
                    String email = etEmail.getText().toString().trim();
                    String phone = etPhone.getText().toString().trim();
                    String pass = etPass.getText().toString().trim();
                    String role = rgRole.getCheckedRadioButtonId() == R.id.rb_admin ? "admin" : "user";

                    if (validateInput(name, email, phone, pass)) {
                        createUser(name, email, phone, pass, role);
                    }
                })
                .setNegativeButton("Hủy", null)
                .show();
    }

    private boolean validateInput(String name, String email, String phone, String pass) {
        if (TextUtils.isEmpty(name) || TextUtils.isEmpty(email) || TextUtils.isEmpty(phone) || TextUtils.isEmpty(pass)) {
            Toast.makeText(this, "Vui lòng nhập đủ thông thông tin", Toast.LENGTH_SHORT).show();
            return false;
        }
        if (pass.length() < 6) {
            Toast.makeText(this, "Mật khẩu phải ít nhất 6 ký tự", Toast.LENGTH_SHORT).show();
            return false;
        }
        return true;
    }

    private void createUser(String name, String email, String phone, String pass, String role) {
        String dummyUid = firestore.collection("users").document().getId();
        User newUser = new User(dummyUid, name, email, phone, role);
        
        firestore.collection("users").document(dummyUid).set(newUser)
                .addOnSuccessListener(aVoid -> {
                    Toast.makeText(this, "Đã thêm người dùng mới", Toast.LENGTH_SHORT).show();
                    loadUsers();
                })
                .addOnFailureListener(e -> Toast.makeText(this, "Lỗi: " + e.getMessage(), Toast.LENGTH_SHORT).show());
    }

    private class UserAdapter extends BaseAdapter {
        @Override
        public int getCount() { return userList.size(); }
        @Override
        public Object getItem(int position) { return userList.get(position); }
        @Override
        public long getItemId(int position) { return position; }

        @Override
        public View getView(int position, View convertView, ViewGroup parent) {
            if (convertView == null) {
                convertView = LayoutInflater.from(UserManagementActivity.this).inflate(R.layout.item_user, parent, false);
            }
            User user = userList.get(position);
            
            TextView tvName = convertView.findViewById(R.id.tv_user_name);
            TextView tvEmail = convertView.findViewById(R.id.tv_user_email);
            TextView tvRole = convertView.findViewById(R.id.tv_user_role);
            TextView tvLoyalty = convertView.findViewById(R.id.tv_user_loyalty);

            tvName.setText(user.getFullName());
            tvEmail.setText(user.getEmail());
            tvRole.setText(user.getRole().toUpperCase());
            
            DecimalFormat formatter = new DecimalFormat("###,###,###");
            String loyaltyInfo = "Hạng: " + user.getLoyaltyLevel() + " - Chi tiêu: " + formatter.format(user.getTotalSpent()) + " đ";
            tvLoyalty.setText(loyaltyInfo);

            if ("admin".equals(user.getRole())) {
                tvRole.setBackgroundResource(R.drawable.bg_role_tag_admin);
            } else {
                tvRole.setBackgroundResource(R.drawable.bg_role_tag_user);
            }

            return convertView;
        }
    }
}
