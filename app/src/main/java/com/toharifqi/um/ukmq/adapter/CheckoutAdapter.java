package com.toharifqi.um.ukmq.adapter;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import com.toharifqi.um.ukmq.R;
import com.toharifqi.um.ukmq.model.CartItem;
import java.text.NumberFormat;
import java.util.List;
import java.util.Locale;

public class CheckoutAdapter extends RecyclerView.Adapter<CheckoutAdapter.CheckoutViewHolder> {

    private List<CartItem> cartItemList;

    public CheckoutAdapter(List<CartItem> cartItemList) {
        this.cartItemList = cartItemList;
    }

    @NonNull
    @Override
    public CheckoutViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.checkout_item_row, parent, false);
        return new CheckoutViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull CheckoutViewHolder holder, int position) {
        CartItem cartItem = cartItemList.get(position);
        holder.bind(cartItem);
    }

    @Override
    public int getItemCount() {
        return cartItemList == null ? 0 : cartItemList.size();
    }

    static class CheckoutViewHolder extends RecyclerView.ViewHolder {
        TextView productNameCheckout, quantityPriceCheckout, subtotalCheckout;

        CheckoutViewHolder(@NonNull View itemView) {
            super(itemView);
            productNameCheckout = itemView.findViewById(R.id.text_view_product_name_checkout);
            quantityPriceCheckout = itemView.findViewById(R.id.text_view_quantity_price_checkout);
            subtotalCheckout = itemView.findViewById(R.id.text_view_subtotal_checkout);
        }

        void bind(CartItem cartItem) {
            productNameCheckout.setText(cartItem.getProductName());

            String quantityPriceText = cartItem.getQuantity() + " x " + formatCurrency(cartItem.getPrice());
            quantityPriceCheckout.setText(quantityPriceText);

            double subtotal = cartItem.getPrice() * cartItem.getQuantity();
            subtotalCheckout.setText(formatCurrency(subtotal));
        }

        private String formatCurrency(double amount) {
            NumberFormat formatter = NumberFormat.getCurrencyInstance(new Locale("id", "ID"));
            formatter.setMinimumFractionDigits(0);
            formatter.setMaximumFractionDigits(0);
            return formatter.format(amount);
        }
    }
}