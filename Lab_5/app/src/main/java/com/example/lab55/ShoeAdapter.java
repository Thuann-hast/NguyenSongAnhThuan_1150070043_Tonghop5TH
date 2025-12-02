package com.example.lab55;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;

import java.text.NumberFormat;
import java.util.List;
import java.util.Locale;

public class ShoeAdapter extends RecyclerView.Adapter<ShoeAdapter.ShoeViewHolder> {

    private Context context;
    private List<Shoe> shoeList;
    private OnItemClickListener listener;

    public interface OnItemClickListener {
        void onItemClick(Shoe shoe);

        void onAddToCartClick(Shoe shoe);
    }

    public ShoeAdapter(Context context, List<Shoe> shoeList, OnItemClickListener listener) {
        this.context = context;
        this.shoeList = shoeList;
        this.listener = listener;
    }

    @NonNull
    @Override
    public ShoeViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_shoe, parent, false);
        return new ShoeViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ShoeViewHolder holder, int position) {
        Shoe shoe = shoeList.get(position);

        holder.nameTextView.setText(shoe.getName());
        holder.brandTextView.setText(shoe.getBrand());

        // Format giá tiền
        NumberFormat format = NumberFormat.getCurrencyInstance(Locale.US);
        holder.priceTextView.setText(format.format(shoe.getPrice()));

        // Load ảnh bằng Glide
        if (shoe.getImageURL() != null && !shoe.getImageURL().isEmpty()) {
            Glide.with(context)
                    .load(shoe.getImageURL())
                    .placeholder(R.drawable.ic_launcher_background) // Ảnh mặc định khi đang load
                    .error(R.drawable.ic_launcher_background) // Ảnh mặc định khi lỗi
                    .into(holder.imageView);
        }

        // Xử lý sự kiện click
        holder.itemView.setOnClickListener(v -> {
            if (listener != null) {
                listener.onItemClick(shoe);
            }
        });

        holder.addToCartButton.setOnClickListener(v -> {
            if (listener != null) {
                listener.onAddToCartClick(shoe);
            }
        });
    }

    @Override
    public int getItemCount() {
        return shoeList.size();
    }

    public static class ShoeViewHolder extends RecyclerView.ViewHolder {
        ImageView imageView;
        TextView nameTextView;
        TextView brandTextView;
        TextView priceTextView;
        ImageButton addToCartButton;

        public ShoeViewHolder(@NonNull View itemView) {
            super(itemView);
            imageView = itemView.findViewById(R.id.shoeImageView);
            nameTextView = itemView.findViewById(R.id.shoeNameTextView);
            brandTextView = itemView.findViewById(R.id.shoeBrandTextView);
            priceTextView = itemView.findViewById(R.id.shoePriceTextView);
            addToCartButton = itemView.findViewById(R.id.addToCartButton);
        }
    }
}
