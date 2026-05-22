package com.example.cryptotracker;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import com.bumptech.glide.Glide;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class CryptoAdapter extends RecyclerView.Adapter<CryptoAdapter.ViewHolder> {

    private List<CryptoCurrency> cryptoList = new ArrayList<>();
    private final OnFavoriteClickListener favoriteClickListener;

    public interface OnFavoriteClickListener {
        void onFavoriteClick(CryptoCurrency crypto);
    }

    public CryptoAdapter(OnFavoriteClickListener listener) {
        this.favoriteClickListener = listener;
    }

    public void setCryptoList(List<CryptoCurrency> list) {
        this.cryptoList = list;
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_crypto, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        CryptoCurrency crypto = cryptoList.get(position);
        holder.tvName.setText(crypto.getName());
        holder.tvSymbol.setText(crypto.getSymbol());
        holder.tvPrice.setText(String.format(Locale.US, "$%.2f", crypto.getCurrentPrice()));
        
        Glide.with(holder.itemView.getContext())
                .load(crypto.getImage())
                .into(holder.ivIcon);

        holder.ivFavorite.setImageResource(crypto.isFavorite() ? 
                android.R.drawable.btn_star_big_on : android.R.drawable.btn_star_big_off);

        holder.ivFavorite.setOnClickListener(v -> {
            crypto.setFavorite(!crypto.isFavorite());
            notifyItemChanged(position);
            if (favoriteClickListener != null) {
                favoriteClickListener.onFavoriteClick(crypto);
            }
        });
    }

    @Override
    public int getItemCount() {
        return cryptoList.size();
    }

    static class ViewHolder extends RecyclerView.ViewHolder {
        ImageView ivIcon, ivFavorite;
        TextView tvName, tvSymbol, tvPrice;

        ViewHolder(View itemView) {
            super(itemView);
            ivIcon = itemView.findViewById(R.id.ivCoinIcon);
            ivFavorite = itemView.findViewById(R.id.ivFavorite);
            tvName = itemView.findViewById(R.id.tvCoinName);
            tvSymbol = itemView.findViewById(R.id.tvCoinSymbol);
            tvPrice = itemView.findViewById(R.id.tvCoinPrice);
        }
    }
}
