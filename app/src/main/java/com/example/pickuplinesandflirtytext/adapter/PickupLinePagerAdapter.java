package com.aixsumi.pickuplinesandflirtytext.adapter;

import android.graphics.drawable.GradientDrawable;
import android.view.GestureDetector;
import android.view.LayoutInflater;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewGroup;
import android.view.animation.DecelerateInterpolator;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.core.view.GestureDetectorCompat;
import androidx.recyclerview.widget.RecyclerView;

import com.aixsumi.pickuplinesandflirtytext.CategoryDetailActivity;
import com.aixsumi.pickuplinesandflirtytext.R;
import com.aixsumi.pickuplinesandflirtytext.model.PickupLine;
import com.aixsumi.pickuplinesandflirtytext.util.FavoritesManager;
import com.aixsumi.pickuplinesandflirtytext.util.GradientHelper;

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
        private ImageView heartAnimation;
        private GestureDetectorCompat gestureDetector;

        PickupLineViewHolder(@NonNull View itemView) {
            super(itemView);
            categoryNameView = itemView.findViewById(R.id.category_name);
            pickupLineText = itemView.findViewById(R.id.pickup_line_text);
            likeButton = itemView.findViewById(R.id.btn_like);
            copyButton = itemView.findViewById(R.id.btn_copy);
            shareButton = itemView.findViewById(R.id.btn_share);
            cardView = itemView.findViewById(R.id.card_view);
            heartAnimation = itemView.findViewById(R.id.heart_animation);
            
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

            // Setup gesture detector for double-tap
            gestureDetector = new GestureDetectorCompat(itemView.getContext(), new GestureDetector.SimpleOnGestureListener() {
                @Override
                public boolean onDown(MotionEvent e) {
                    // Return false to allow child views to receive touch events
                    return false;
                }
                
                @Override
                public boolean onDoubleTap(MotionEvent e) {
                    // Handle double-tap - like the item
                    int position = getAdapterPosition();
                    if (position != RecyclerView.NO_POSITION) {
                        PickupLine pickupLine = pickupLines.get(position);
                        // Trigger like action
                        activity.onLikeClick(pickupLine);
                        // Update button state
                        updateLikeButton(pickupLine);
                        // Show heart animation
                        animateHeartIcon();
                    }
                    return true; // We handled the double-tap
                }
                
                @Override
                public boolean onSingleTapConfirmed(MotionEvent e) {
                    // Allow single taps to work normally (for buttons)
                    return false;
                }
            });

            // Make the container clickable to receive touch events
            if (gradientContainer != null) {
                gradientContainer.setClickable(true);
                gradientContainer.setFocusable(true);
                
                // Set touch listener on gradientContainer to detect double-tap anywhere on the card
                // This is the main visible area of the card
                gradientContainer.setOnTouchListener((v, event) -> {
                    // Process the touch event with gesture detector
                    gestureDetector.onTouchEvent(event);
                    // Always return false to allow event to propagate to child views (buttons)
                    return false;
                });
            }
            
            // Also set on cardView as backup to catch touches on card edges
            cardView.setClickable(true);
            cardView.setFocusable(true);
            cardView.setOnTouchListener((v, event) -> {
                gestureDetector.onTouchEvent(event);
                // Always return false to allow event to propagate
                return false;
            });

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

        private void animateHeartIcon() {
            if (heartAnimation == null) {
                // Try to find it again if it's null
                heartAnimation = itemView.findViewById(R.id.heart_animation);
                if (heartAnimation == null) return;
            }

            // Cancel any existing animation
            heartAnimation.animate().cancel();
            heartAnimation.clearAnimation();

            // Reset the heart icon to initial state
            heartAnimation.setVisibility(View.VISIBLE);
            heartAnimation.setScaleX(0f);
            heartAnimation.setScaleY(0f);
            heartAnimation.setAlpha(0f);
            heartAnimation.setTranslationY(0f);
            
            // Set a more vibrant red color for the animation
            heartAnimation.setColorFilter(android.graphics.Color.parseColor("#FF0000")); // Bright red

            // Post to ensure layout is complete and set pivot point
            heartAnimation.post(() -> {
                // Set pivot to center after layout
                int width = heartAnimation.getWidth();
                int height = heartAnimation.getHeight();
                if (width > 0 && height > 0) {
                    heartAnimation.setPivotX(width / 2f);
                    heartAnimation.setPivotY(height / 2f);
                }
                
                // Calculate upward movement distance (convert dp to pixels)
                android.util.DisplayMetrics displayMetrics = heartAnimation.getContext().getResources().getDisplayMetrics();
                float density = displayMetrics.density;
                float flyUpDistance = -150f * density; // Negative value moves up (150dp)
                
                // Animate: scale up, fade in, and fly upward simultaneously
                heartAnimation.animate()
                        .scaleX(4.0f)
                        .scaleY(4.0f)
                        .alpha(1f)
                        .translationY(flyUpDistance * 0.6f) // Move up 60% of the way
                        .setDuration(600)
                        .setInterpolator(new DecelerateInterpolator())
                        .withEndAction(() -> {
                            // After reaching peak, continue flying upward while scaling down and fading out
                            heartAnimation.animate()
                                    .scaleX(2.6f)
                                    .scaleY(2.6f)
                                    .alpha(0f)
                                    .translationY(flyUpDistance) // Continue moving up to full distance
                                    .setDuration(800)
                                    .setInterpolator(new DecelerateInterpolator())
                                    .withEndAction(() -> {
                                        heartAnimation.setVisibility(View.GONE);
                                        // Reset translation for next animation
                                        heartAnimation.setTranslationY(0f);
                                    })
                                    .start();
                        })
                        .start();
            });
        }
    }
}

