package com.example.pickuplinesandflirtytext.adapter;

import android.graphics.drawable.GradientDrawable;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageButton;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.pickuplinesandflirtytext.CategoryDetailActivity;
import com.example.pickuplinesandflirtytext.R;
import com.example.pickuplinesandflirtytext.model.PickupLine;
import com.example.pickuplinesandflirtytext.util.FavoritesManager;
import com.example.pickuplinesandflirtytext.util.GradientHelper;

import java.util.List;

public class PickupLinePagerAdapter extends RecyclerView.Adapter<PickupLinePagerAdapter.PickupLineViewHolder> {
    private List<PickupLine> pickupLines;
    private String categoryName;
    private int colorResId;
    private CategoryDetailActivity activity;
    private FavoritesManager favoritesManager;

    public PickupLinePagerAdapter(List<PickupLine> pickupLines, String categoryName, int colorResId, CategoryDetailActivity activity) {
        this.pickupLines = pickupLines;
        this.categoryName = categoryName;
        this.colorResId = colorResId;
        this.activity = activity;
        this.favoritesManager = new FavoritesManager(activity);
    }

    @NonNull
    @Override
    public PickupLineViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_pickup_line, parent, false);
        return new PickupLineViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull PickupLineViewHolder holder, int position) {
        PickupLine pickupLine = pickupLines.get(position);
        holder.bind(pickupLine, position);
    }

    @Override
    public int getItemCount() {
        return pickupLines.size();
    }

    class PickupLineViewHolder extends RecyclerView.ViewHolder {
        private TextView categoryNameView;
        private TextView pickupLineText;
        private ImageButton likeButton;
        private ImageButton copyButton;
        private ImageButton shareButton;
        private View cardView;
        private View gradientContainer;

        PickupLineViewHolder(@NonNull View itemView) {
            super(itemView);
            categoryNameView = itemView.findViewById(R.id.category_name);
            pickupLineText = itemView.findViewById(R.id.pickup_line_text);
            likeButton = itemView.findViewById(R.id.btn_like);
            copyButton = itemView.findViewById(R.id.btn_copy);
            shareButton = itemView.findViewById(R.id.btn_share);
            cardView = itemView.findViewById(R.id.card_view);
            
            // Find the inner ConstraintLayout that actually shows the gradient
            gradientContainer = cardView.findViewById(R.id.gradient_container);
            if (gradientContainer == null) {
                // Fallback: find the first child view (ConstraintLayout)
                if (cardView instanceof android.view.ViewGroup) {
                    android.view.ViewGroup cardGroup = (android.view.ViewGroup) cardView;
                    if (cardGroup.getChildCount() > 0) {
                        gradientContainer = cardGroup.getChildAt(0);
                    }
                }
            }

            likeButton.setOnClickListener(v -> {
                int position = getAdapterPosition();
                if (position != RecyclerView.NO_POSITION) {
                    activity.onLikeClick(pickupLines.get(position));
                    updateLikeButton(pickupLines.get(position));
                }
            });

            copyButton.setOnClickListener(v -> {
                int position = getAdapterPosition();
                if (position != RecyclerView.NO_POSITION) {
                    activity.onCopyClick(pickupLines.get(position));
                }
            });

            shareButton.setOnClickListener(v -> {
                int position = getAdapterPosition();
                if (position != RecyclerView.NO_POSITION) {
                    activity.onShareClick(pickupLines.get(position));
                }
            });
        }

        void bind(PickupLine pickupLine, int position) {
            categoryNameView.setText(categoryName);
            pickupLineText.setText(pickupLine.getText());
            
            // Create dynamic gradient based on position
            GradientDrawable gradient = GradientHelper.createGradientForPosition(
                itemView.getContext(),
                colorResId,
                position
            );
            
            // Apply gradient to the inner container view (the one that's actually visible)
            if (gradientContainer != null) {
                gradientContainer.setBackground(gradient);
            } else {
                // Fallback to cardView if container not found
                cardView.setBackground(gradient);
            }
            
            updateLikeButton(pickupLine);
        }

        private void updateLikeButton(PickupLine pickupLine) {
            boolean isFavorite = favoritesManager.isFavorite(pickupLine, categoryName);
            likeButton.setImageResource(isFavorite ? R.drawable.ic_heart_filled : R.drawable.ic_heart);
        }
    }
}

