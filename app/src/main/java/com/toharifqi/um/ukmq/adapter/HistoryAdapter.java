package com.toharifqi.um.ukmq.adapter;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
// import android.widget.ImageView; // Jika Anda memiliki ImageView di item layout

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.toharifqi.um.ukmq.R;
import com.toharifqi.um.ukmq.model.HistoryItemModel;

// import com.bumptech.glide.Glide; // Jika Anda menggunakan Glide untuk gambar

import java.text.NumberFormat;
import java.text.SimpleDateFormat;
import java.util.List;
import java.util.Locale;
import java.util.Date;

public class HistoryAdapter extends RecyclerView.Adapter<HistoryAdapter.HistoryViewHolder> {

    private Context context;
    private List<HistoryItemModel> historyItemList;
    // Listener untuk item click jika diperlukan
    // public interface OnHistoryItemClickListener { void onItemClick(HistoryItemModel item); }
    // private OnHistoryItemClickListener listener;

    public HistoryAdapter(Context context, List<HistoryItemModel> historyItemList) { // , OnHistoryItemClickListener listener) {
        this.context = context;
        this.historyItemList = historyItemList;
        // this.listener = listener;
    }

    @NonNull
    @Override
    public HistoryViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_history_transaction, parent, false);
        return new HistoryViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull HistoryViewHolder holder, int position) {
        HistoryItemModel item = historyItemList.get(position);

        holder.tvProductName.setText(item.getProductName() != null ? item.getProductName() : "Nama Produk Tidak Tersedia");
        holder.tvStatus.setText("Status: " + (item.getStatus() != null ? item.getStatus() : "N/A"));

        // Format Tanggal
        if (item.getOrderDateMillis() > 0) {
            SimpleDateFormat sdf = new SimpleDateFormat("dd MMM yyyy, HH:mm", Locale.getDefault());
            holder.tvDate.setText(sdf.format(new Date(item.getOrderDateMillis())));
        } else {
            holder.tvDate.setText("Tanggal Tidak Tersedia");
        }

        // Format Harga
        NumberFormat formatter = NumberFormat.getCurrencyInstance(new Locale("id", "ID"));
        holder.tvTotal.setText("Total: " + formatter.format(item.getTotalPrice()));

        // Contoh memuat gambar jika ada ImageView dan URL gambar
        // if (item.getProductImageUrl() != null && !item.getProductImageUrl().isEmpty() && holder.ivProductImage != null) {
        //     Glide.with(context)
        //             .load(item.getProductImageUrl())
        //             .placeholder(R.drawable.placeholder_image) // ganti dengan placeholder Anda
        //             .error(R.drawable.error_image) // ganti dengan error image Anda
        //             .into(holder.ivProductImage);
        // } else if (holder.ivProductImage != null) {
        //     holder.ivProductImage.setImageResource(R.drawable.default_product_image); // ganti dengan default image Anda
        // }

        // Set listener untuk item click jika diperlukan
        // holder.itemView.setOnClickListener(v -> {
        //     if (listener != null) {
        //         listener.onItemClick(item);
        //     }
        // });
    }

    @Override
    public int getItemCount() {
        return historyItemList == null ? 0 : historyItemList.size();
    }

    static class HistoryViewHolder extends RecyclerView.ViewHolder {
        TextView tvProductName, tvDate, tvTotal, tvStatus;
        // ImageView ivProductImage; // Jika ada ImageView

        public HistoryViewHolder(@NonNull View itemView) {
            super(itemView);
            tvProductName = itemView.findViewById(R.id.textView_history_item_product_name);
            tvDate = itemView.findViewById(R.id.textView_history_item_date);
            tvTotal = itemView.findViewById(R.id.textView_history_item_total);
            tvStatus = itemView.findViewById(R.id.textView_history_item_status);
            // ivProductImage = itemView.findViewById(R.id.imageView_history_item_product); // Sesuaikan ID jika ada
        }
    }
}
