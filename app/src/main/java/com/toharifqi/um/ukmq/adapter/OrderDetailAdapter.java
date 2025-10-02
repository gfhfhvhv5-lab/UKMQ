package com.toharifqi.um.ukmq.adapter;

import android.content.Context;
import android.content.Intent;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;
import com.toharifqi.um.ukmq.AddReviewActivity; // PERBAIKAN: Menggunakan AddReviewActivity
import com.toharifqi.um.ukmq.R;
import com.toharifqi.um.ukmq.model.CartItem;

import java.text.NumberFormat;
import java.util.List;
import java.util.Locale;

public class OrderDetailAdapter extends RecyclerView.Adapter<OrderDetailAdapter.OrderDetailViewHolder> {

    private Context context;
    private List<CartItem> itemList;
    private String orderStatus;
    private String orderId;

    public OrderDetailAdapter(Context context, List<CartItem> itemList) {
        this.context = context;
        this.itemList = itemList;
    }

    public void setOrderDetails(String orderId, String orderStatus) {
        this.orderId = orderId;
        this.orderStatus = orderStatus;
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public OrderDetailViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_order_detail, parent, false);
        return new OrderDetailViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull OrderDetailViewHolder holder, int position) {
        CartItem item = itemList.get(position);
        holder.bind(item);
    }

    @Override
    public int getItemCount() {
        return itemList.size();
    }

    class OrderDetailViewHolder extends RecyclerView.ViewHolder {
        ImageView productImage;
        TextView productName, productPrice, productQuantity;
        Button btnReview;

        OrderDetailViewHolder(@NonNull View itemView) {
            super(itemView);
            productImage = itemView.findViewById(R.id.order_detail_item_image);
            productName = itemView.findViewById(R.id.order_detail_item_name);
            productPrice = itemView.findViewById(R.id.order_detail_item_price);
            productQuantity = itemView.findViewById(R.id.order_detail_item_quantity);
            btnReview = itemView.findViewById(R.id.btn_review_item);
        }

        void bind(final CartItem item) {
            productName.setText(item.getProductName());
            productPrice.setText(NumberFormat.getCurrencyInstance(new Locale("id", "ID")).format(item.getPrice()));
            productQuantity.setText("x" + item.getQuantity());

            Glide.with(context).load(item.getImageUrl()).placeholder(R.drawable.placeholder_image).into(productImage);

            if ("Selesai".equalsIgnoreCase(orderStatus)) {
                // PERBAIKAN: Menggunakan ID unik yang konsisten
                String reviewId = orderId + "_" + item.getProductId();
                DatabaseReference reviewRef = FirebaseDatabase.getInstance().getReference("reviews")
                        .child(item.getProductId())
                        .child(reviewId);

                reviewRef.addListenerForSingleValueEvent(new ValueEventListener() {
                    @Override
                    public void onDataChange(@NonNull DataSnapshot snapshot) {
                        if (snapshot.exists()) {
                            btnReview.setVisibility(View.VISIBLE);
                            btnReview.setText("Sudah Diulas");
                            btnReview.setEnabled(false);
                        } else {
                            btnReview.setVisibility(View.VISIBLE);
                            btnReview.setText("Beri Ulasan");
                            btnReview.setEnabled(true);
                            btnReview.setOnClickListener(v -> {
                                // PERBAIKAN: Memanggil AddReviewActivity dan menggunakan konstanta yang benar
                                Intent intent = new Intent(context, AddReviewActivity.class);
                                intent.putExtra(AddReviewActivity.EXTRA_ORDER_ID, orderId);
                                intent.putExtra(AddReviewActivity.EXTRA_PRODUCT_ID, item.getProductId());
                                intent.putExtra(AddReviewActivity.EXTRA_PRODUCT_NAME, item.getProductName());
                                intent.putExtra(AddReviewActivity.EXTRA_IMAGE_URL, item.getImageUrl());
                                context.startActivity(intent);
                            });
                        }
                    }

                    @Override
                    public void onCancelled(@NonNull DatabaseError error) {
                        btnReview.setVisibility(View.GONE);
                    }
                });
            } else {
                btnReview.setVisibility(View.GONE);
            }
        }
    }
}
