package com.example.pickuplinesandflirtytext.adapter;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageButton;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.pickuplinesandflirtytext.FavoritesActivity;
import com.example.pickuplinesandflirtytext.R;
import com.example.pickuplinesandflirtytext.model.PickupLine;
import com.example.pickuplinesandflirtytext.util.FavoritesManager;

import java.util.ArrayList;
import java.util.List;

public class FavoritesAdapter extends RecyclerView.Adapter<FavoritesAdapter.FavoriteViewHolder> {
    private List<FavoritesManager.FavoriteItem> favoritesList;
    private FavoritesActivity activity;

    public FavoritesAdapter(FavoritesActivity activity) {
        this.activity = activity;
        this.favoritesList = new ArrayList<>();
    }

    public void setFavorites(List<FavoritesManager.FavoriteItem> favorites) {
        this.favoritesList = favorites;
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public FavoriteViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_favorite, parent, false);
        return new FavoriteViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull FavoriteViewHolder holder, int position) {
        FavoritesManager.FavoriteItem item = favoritesList.get(position);
        holder.bind(item);
    }

    @Override
    public int getItemCount() {
        return favoritesList.size();
    }

    class FavoriteViewHolder extends RecyclerView.ViewHolder {
        private TextView categoryName;
        private TextView pickupLineText;
        private ImageButton copyButton;
        private ImageButton shareButton;
        private ImageButton removeButton;

        FavoriteViewHolder(@NonNull View itemView) {
            super(itemView);
            categoryName = itemView.findViewById(R.id.category_name);
            pickupLineText = itemView.findViewById(R.id.pickup_line_text);
            copyButton = itemView.findViewById(R.id.btn_copy);
            shareButton = itemView.findViewById(R.id.btn_share);
            removeButton = itemView.findViewById(R.id.btn_remove);

            copyButton.setOnClickListener(v -> {
                int position = getAdapterPosition();
                if (position != RecyclerView.NO_POSITION) {
                    activity.onCopyClick(favoritesList.get(position).getPickupLine());
                }
            });

            shareButton.setOnClickListener(v -> {
                int position = getAdapterPosition();
                if (position != RecyclerView.NO_POSITION) {
                    activity.onShareClick(favoritesList.get(position).getPickupLine());
                }
            });

            removeButton.setOnClickListener(v -> {
                int position = getAdapterPosition();
                if (position != RecyclerView.NO_POSITION) {
                    FavoritesManager.FavoriteItem item = favoritesList.get(position);
                    activity.onRemoveFavorite(item.getPickupLine(), item.getCategory());
                }
            });
        }

        void bind(FavoritesManager.FavoriteItem item) {
            categoryName.setText(item.getCategory());
            pickupLineText.setText(item.getPickupLine().getText());
        }
    }
}

