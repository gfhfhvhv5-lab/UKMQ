package com.toharifqi.um.ukmq.adapter;

import android.content.Context;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.toharifqi.um.ukmq.R;
import com.toharifqi.um.ukmq.model.CartItem;
import com.toharifqi.um.ukmq.model.OrderModel;

import java.text.NumberFormat;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.Locale;
import java.util.Map;

public class OrderAdapter extends RecyclerView.Adapter<OrderAdapter.OrderViewHolder> {
    // Pastikan TAG ini unik dan mudah dicari di Logcat
    private static final String TAG = "LogOrderAdapter"; 

    private Context context;
    private List<OrderModel> orderList;
    private OnOrderClickListener listener;

    public interface OnOrderClickListener {
        void onOrderClick(OrderModel order);
    }

    public OrderAdapter(Context context, List<OrderModel> orderList, OnOrderClickListener listener) {
        this.context = context;
        this.orderList = orderList;
        this.listener = listener;
    }

    @NonNull
    @Override
    public OrderViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_order, parent, false);
        return new OrderViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull OrderViewHolder holder, int position) {
        OrderModel order = orderList.get(position);
        // Log sebelum memanggil bind
        Log.d(TAG, "onBindViewHolder - Posisi: " + position + ", Order ID yang akan di-bind: " + (order != null ? order.getOrderId() : "ORDER MODEL IS NULL"));
        if (order != null) {
            holder.bind(order, listener);
        } else {
            Log.e(TAG, "onBindViewHolder - OrderModel adalah null pada posisi: " + position + ". Item tidak akan ditampilkan.");
            holder.itemView.setVisibility(View.GONE); 
        }
    }

    @Override
    public int getItemCount() {
        return orderList != null ? orderList.size() : 0;
    }

    static class OrderViewHolder extends RecyclerView.ViewHolder {
        TextView textOrderItemId;
        TextView textOrderItemDate;
        TextView textOrderItemTotal;
        TextView textOrderItemStatus;
        
        TextView labelFirstItem;
        TextView textOrderFirstItemNameQty;
        TextView textOrderMoreItemsIndicator;

        public OrderViewHolder(@NonNull View itemView) {
            super(itemView);
            textOrderItemId = itemView.findViewById(R.id.text_order_item_id);
            textOrderItemDate = itemView.findViewById(R.id.text_order_item_date);
            textOrderItemTotal = itemView.findViewById(R.id.text_order_item_total);
            textOrderItemStatus = itemView.findViewById(R.id.text_order_item_status);
            
            labelFirstItem = itemView.findViewById(R.id.text_order_first_item_name_qty_label);
            textOrderFirstItemNameQty = itemView.findViewById(R.id.text_order_first_item_name_qty);
            textOrderMoreItemsIndicator = itemView.findViewById(R.id.text_order_more_items_indicator);
        }

        public void bind(final OrderModel order, final OnOrderClickListener listener) {
            // Log data yang diterima oleh ViewHolder.bind()
            Log.d(TAG, "ViewHolder.bind() - Order ID: " + order.getOrderId());
            Log.d(TAG, "  ViewHolder.bind() - OrderTime: " + order.getOrderTime() + ", TotalPrice: " + order.getTotalPrice() + ", Status: " + order.getOrderStatus());
            if (order.getItems() == null || order.getItems().isEmpty()){
                 Log.w(TAG, "  ViewHolder.bind() - ITEMS NULL atau KOSONG untuk Order ID: " + order.getOrderId());
            } else {
                 Log.d(TAG, "  ViewHolder.bind() - Jumlah items: " + order.getItems().size());
            }
            
            itemView.setVisibility(View.VISIBLE);

            textOrderItemId.setText(order.getOrderId());
            textOrderItemDate.setText(formatDate(order.getOrderTime()));
            textOrderItemTotal.setText(formatPrice(order.getTotalPrice()));
            textOrderItemStatus.setText(order.getOrderStatus());

            Log.i(TAG, "  ViewHolder Tampilan SET: OrderID=" + order.getOrderId() + 
                               ", Date=" + textOrderItemDate.getText() +
                               ", Total=" + textOrderItemTotal.getText() +
                               ", Status=" + textOrderItemStatus.getText());

            Map<String, CartItem> items = order.getItems();

            if (items != null && !items.isEmpty()) {
                Log.i(TAG, "  ViewHolder.bind() - Items DITEMUKAN, jumlah: " + items.size());
                CartItem firstItem = null;
                try {
                    firstItem = items.values().iterator().next();
                } catch (Exception e) {
                    Log.e(TAG, "  ViewHolder.bind() - Gagal mendapatkan firstItem: " + e.getMessage());
                }
                
                if (firstItem != null) {
                    String itemName = "N/A";
                    if (firstItem.getProductName() != null && !firstItem.getProductName().isEmpty()) {
                        itemName = firstItem.getProductName();
                    } else {
                        Log.w(TAG, "  ViewHolder.bind() - Nama produk item pertama null atau kosong.");
                    }
                    int quantity = firstItem.getQuantity();

                    String itemDetails = String.format(Locale.getDefault(), "%s (x%d)", itemName, quantity);
                    textOrderFirstItemNameQty.setText(itemDetails);
                    Log.i(TAG, "    ViewHolder Tampilan SET - First Item Details: " + itemDetails);
                    
                    labelFirstItem.setVisibility(View.VISIBLE);
                    textOrderFirstItemNameQty.setVisibility(View.VISIBLE);

                    if (items.size() > 1) {
                        String moreItemsText = String.format(Locale.getDefault(), "(dan %d item lainnya)", items.size() - 1);
                        textOrderMoreItemsIndicator.setText(moreItemsText);
                        textOrderMoreItemsIndicator.setVisibility(View.VISIBLE);
                        Log.i(TAG, "    ViewHolder Tampilan SET - More Items Indicator: " + moreItemsText);
                    } else {
                        textOrderMoreItemsIndicator.setVisibility(View.GONE);
                    }
                } else {
                    Log.w(TAG, "  ViewHolder.bind() - firstItem adalah null setelah mencoba mengambil dari map.");
                    labelFirstItem.setVisibility(View.GONE);
                    textOrderFirstItemNameQty.setVisibility(View.GONE);
                    textOrderMoreItemsIndicator.setVisibility(View.GONE);
                }
            } else {
                Log.w(TAG, "  ViewHolder.bind() - TIDAK ADA items atau map items null/kosong. Menyembunyikan detail item.");
                labelFirstItem.setVisibility(View.GONE);
                textOrderFirstItemNameQty.setVisibility(View.GONE);
                textOrderMoreItemsIndicator.setVisibility(View.GONE);
            }

            itemView.setOnClickListener(v -> {
                Log.d(TAG, "Order ID " + order.getOrderId() + " diklik.");
                listener.onOrderClick(order);
            });
        }

        private String formatDate(long timestamp) {
            if (timestamp == 0) {
                Log.w(TAG, "formatDate - Timestamp adalah 0, mengembalikan 'Invalid date'");
                return "Invalid date";
            }
            try {
                Date date = new Date(timestamp);
                SimpleDateFormat sdf = new SimpleDateFormat("dd MMM yyyy, HH:mm", Locale.getDefault());
                return sdf.format(date);
            } catch (Exception e) {
                Log.e(TAG, "formatDate - Error memformat tanggal: " + timestamp, e);
                return "Invalid date";
            }
        }

        private String formatPrice(double price) {
            try {
                NumberFormat formatter = NumberFormat.getCurrencyInstance(new Locale("id", "ID"));
                return formatter.format(price);
            } catch (Exception e) {
                Log.e(TAG, "formatPrice - Error memformat harga: " + price, e);
                return "Rp " + String.format(Locale.US, "%,.0f", price).replace(",", "."); 
            }
        }
    }
}
