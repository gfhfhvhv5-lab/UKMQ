package com.toharifqi.um.ukmq.adapter;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.RatingBar;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.toharifqi.um.ukmq.R;
import com.toharifqi.um.ukmq.model.ReviewModel;

import java.util.List;

public class MyReviewAdapter extends RecyclerView.Adapter<MyReviewAdapter.MyReviewViewHolder> {

    private Context context;
    private List<ReviewModel> reviewList;

    public MyReviewAdapter(Context context, List<ReviewModel> reviewList) {
        this.context = context;
        this.reviewList = reviewList;
    }

    @NonNull
    @Override
    public MyReviewViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_my_review, parent, false);
        return new MyReviewViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull MyReviewViewHolder holder, int position) {
        ReviewModel review = reviewList.get(position);
        holder.productName.setText(review.getProductName());
        holder.ratingBar.setRating(review.getRating());
        holder.comment.setText(review.getComment());
    }

    @Override
    public int getItemCount() {
        return reviewList.size();
    }

    public static class MyReviewViewHolder extends RecyclerView.ViewHolder {
        TextView productName, comment;
        RatingBar ratingBar;

        public MyReviewViewHolder(@NonNull View itemView) {
            super(itemView);
            productName = itemView.findViewById(R.id.my_review_product_name);
            ratingBar = itemView.findViewById(R.id.my_review_rating_bar);
            comment = itemView.findViewById(R.id.my_review_comment);
        }
    }
}
