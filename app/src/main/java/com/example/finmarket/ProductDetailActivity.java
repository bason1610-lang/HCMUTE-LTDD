package com.example.finmarket;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.RatingBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.bumptech.glide.Glide;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.Query;
import com.google.firebase.firestore.QueryDocumentSnapshot;

import java.text.DecimalFormat;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

public class ProductDetailActivity extends AppCompatActivity {

    private FirebaseFirestore firestore;
    private FirebaseAuth mAuth;
    private LinearLayout llReviewsContainer;
    private RatingBar rbInputRating;
    private EditText etReviewComment;
    private Product product;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_product_detail);

        firestore = FirebaseFirestore.getInstance();
        mAuth = FirebaseAuth.getInstance();

        product = (Product) getIntent().getSerializableExtra("product");
        if (product == null) {
            finish();
            return;
        }

        ImageView imgProduct = findViewById(R.id.img_detail_product);
        TextView tvName = findViewById(R.id.tv_detail_name);
        TextView tvPrice = findViewById(R.id.tv_detail_price);
        TextView tvMaterial = findViewById(R.id.tv_detail_material);
        TextView tvDescription = findViewById(R.id.tv_detail_description);
        ImageButton btnBack = findViewById(R.id.btn_detail_back);
        Button btnAddToCart = findViewById(R.id.btn_add_to_cart);
        Button btnBuyNow = findViewById(R.id.btn_buy_now);
        CheckBox cbFavorite = findViewById(R.id.cb_favorite);

        // Review views
        rbInputRating = findViewById(R.id.rb_input_rating);
        etReviewComment = findViewById(R.id.et_review_comment);
        Button btnSubmitReview = findViewById(R.id.btn_submit_review);
        llReviewsContainer = findViewById(R.id.ll_reviews_container);

        tvName.setText(product.getName());
        tvMaterial.setText(product.getMaterial());
        tvDescription.setText(product.getDescription());
        
        DecimalFormat formatter = new DecimalFormat("###,###,###");
        tvPrice.setText(formatter.format(product.getPrice()) + " đ");

        Glide.with(this)
                .load(product.getImageUrl())
                .placeholder(android.R.drawable.ic_menu_gallery)
                .into(imgProduct);

        checkIfFavorite(product.getId(), cbFavorite);

        btnBack.setOnClickListener(v -> finish());
        
        btnAddToCart.setOnClickListener(v -> addToCart(product));
            
        btnBuyNow.setOnClickListener(v -> {
            addToCart(product);
            startActivity(new android.content.Intent(this, CartActivity.class));
        });

        cbFavorite.setOnCheckedChangeListener((buttonView, isChecked) -> {
            if (isChecked) {
                addToFavorites(product);
            } else {
                removeFromFavorites(product.getId());
            }
        });

        btnSubmitReview.setOnClickListener(v -> submitReview());

        loadReviews();
    }

    private void submitReview() {
        FirebaseUser user = mAuth.getCurrentUser();
        if (user == null) {
            Toast.makeText(this, "Vui lòng đăng nhập để đánh giá", Toast.LENGTH_SHORT).show();
            return;
        }

        float rating = rbInputRating.getRating();
        String comment = etReviewComment.getText().toString().trim();

        if (comment.isEmpty()) {
            Toast.makeText(this, "Vui lòng nhập nhận xét", Toast.LENGTH_SHORT).show();
            return;
        }

        String userName = user.getDisplayName();
        if (userName == null || userName.isEmpty()) {
            userName = user.getEmail();
        }

        Review review = new Review(
                user.getUid(),
                userName,
                product.getId(),
                comment,
                rating,
                System.currentTimeMillis()
        );

        firestore.collection("reviews")
                .add(review)
                .addOnSuccessListener(documentReference -> {
                    Toast.makeText(this, "Đã gửi đánh giá", Toast.LENGTH_SHORT).show();
                    etReviewComment.setText("");
                    rbInputRating.setRating(5);
                })
                .addOnFailureListener(e -> Toast.makeText(this, "Lỗi: " + e.getMessage(), Toast.LENGTH_SHORT).show());
    }

    private void loadReviews() {
        firestore.collection("reviews")
                .whereEqualTo("productId", product.getId())
                .orderBy("timestamp", Query.Direction.DESCENDING)
                .addSnapshotListener((value, error) -> {
                    if (error != null) return;
                    if (value != null) {
                        llReviewsContainer.removeAllViews();
                        for (QueryDocumentSnapshot doc : value) {
                            Review review = doc.toObject(Review.class);
                            addReviewToLayout(review);
                        }
                    }
                });
    }

    private void addReviewToLayout(Review review) {
        View view = LayoutInflater.from(this).inflate(R.layout.item_review, llReviewsContainer, false);
        
        TextView tvUser = view.findViewById(R.id.tv_review_user);
        TextView tvDate = view.findViewById(R.id.tv_review_date);
        TextView tvComment = view.findViewById(R.id.tv_review_comment);
        RatingBar rbStars = view.findViewById(R.id.rb_review_stars);

        tvUser.setText(review.getUserName());
        tvComment.setText(review.getComment());
        rbStars.setRating(review.getRating());

        SimpleDateFormat sdf = new SimpleDateFormat("dd/MM/yyyy", Locale.getDefault());
        tvDate.setText(sdf.format(new Date(review.getTimestamp())));

        llReviewsContainer.addView(view);
    }

    private void checkIfFavorite(String productId, CheckBox cbFavorite) {
        if (mAuth.getCurrentUser() == null) return;

        firestore.collection("users").document(mAuth.getCurrentUser().getUid())
                .collection("favorites").document(productId)
                .get()
                .addOnSuccessListener(documentSnapshot -> {
                    if (documentSnapshot.exists()) {
                        cbFavorite.setChecked(true);
                    }
                });
    }

    private void addToFavorites(Product product) {
        if (mAuth.getCurrentUser() == null) return;

        firestore.collection("users").document(mAuth.getCurrentUser().getUid())
                .collection("favorites").document(product.getId())
                .set(product)
                .addOnSuccessListener(aVoid -> Toast.makeText(this, "Đã thêm vào yêu thích", Toast.LENGTH_SHORT).show());
    }

    private void removeFromFavorites(String productId) {
        if (mAuth.getCurrentUser() == null) return;

        firestore.collection("users").document(mAuth.getCurrentUser().getUid())
                .collection("favorites").document(productId)
                .delete()
                .addOnSuccessListener(aVoid -> Toast.makeText(this, "Đã xóa khỏi yêu thích", Toast.LENGTH_SHORT).show());
    }

    private void addToCart(Product product) {
        if (mAuth.getCurrentUser() == null) {
            Toast.makeText(this, "Vui lòng đăng nhập để mua hàng", Toast.LENGTH_SHORT).show();
            return;
        }

        String userId = mAuth.getCurrentUser().getUid();
        CartItem cartItem = new CartItem(
                product.getId(),
                product.getName(),
                product.getImageUrl(),
                product.getPrice(),
                1
        );

        firestore.collection("users").document(userId)
                .collection("cart").document(product.getId())
                .set(cartItem)
                .addOnSuccessListener(aVoid -> 
                    Toast.makeText(this, "Đã thêm vào giỏ hàng", Toast.LENGTH_SHORT).show());
    }
}
