package com.aixsumi.pickuplinesandflirtytext;

import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.view.View;
import android.widget.ImageButton;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.core.content.ContextCompat;
import androidx.core.view.WindowCompat;
import androidx.core.view.WindowInsetsControllerCompat;
import androidx.viewpager2.widget.ViewPager2;

import com.aixsumi.pickuplinesandflirtytext.adapter.PickupLinePagerAdapter;
import com.aixsumi.pickuplinesandflirtytext.model.CategoryData;
import com.aixsumi.pickuplinesandflirtytext.model.PickupLine;
import com.aixsumi.pickuplinesandflirtytext.util.FavoritesManager;
import com.aixsumi.pickuplinesandflirtytext.util.JsonLoader;
import com.aixsumi.pickuplinesandflirtytext.util.PositionManager;
import com.google.android.material.snackbar.Snackbar;

public class CategoryDetailActivity extends AppCompatActivity {
    private ViewPager2 viewPager;
    private PickupLinePagerAdapter adapter;
    private CategoryData categoryData;
    private FavoritesManager favoritesManager;
    private PositionManager positionManager;
    private String categoryName;
    private int currentPosition = 0;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_category_detail);

        // Configure status bar to be transparent and set light icons
        WindowCompat.setDecorFitsSystemWindows(getWindow(), false);
        WindowInsetsControllerCompat windowInsetsController = WindowCompat.getInsetsController(getWindow(), getWindow().getDecorView());
        windowInsetsController.setAppearanceLightStatusBars(false); // Light icons for dark toolbar
        getWindow().setStatusBarColor(android.graphics.Color.TRANSPARENT);

        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setDisplayShowHomeEnabled(true);
        }

        categoryName = getIntent().getStringExtra("category_name");
        String fileName = getIntent().getStringExtra("category_file");
        int colorResId = getIntent().getIntExtra("category_color", R.color.romantic_color);

        if (categoryName != null) {
            toolbar.setTitle(categoryName);
        }

        favoritesManager = new FavoritesManager(this);
        positionManager = new PositionManager(this);
        categoryData = JsonLoader.loadCategoryData(this, fileName);

        if (categoryData == null || categoryData.getLines() == null || categoryData.getLines().isEmpty()) {
            Toast.makeText(this, "Error loading pickup lines", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        viewPager = findViewById(R.id.view_pager);
        adapter = new PickupLinePagerAdapter(categoryData.getLines(), categoryName, colorResId, this);
        viewPager.setAdapter(adapter);

        // Restore saved position for this category
        int savedPosition = positionManager.getPosition(categoryName);
        viewPager.setCurrentItem(savedPosition, false);
        currentPosition = savedPosition;

        viewPager.registerOnPageChangeCallback(new ViewPager2.OnPageChangeCallback() {
            @Override
            public void onPageSelected(int position) {
                super.onPageSelected(position);
                currentPosition = position;
                // Save position immediately when page changes
                positionManager.savePosition(categoryName, position);
            }
        });
    }

    public void onLikeClick(PickupLine pickupLine) {
        Toast toast;
        if (favoritesManager.isFavorite(pickupLine, categoryName)) {
            favoritesManager.removeFavorite(pickupLine, categoryName);
            toast = Toast.makeText(this, "Removed from favorites", Toast.LENGTH_SHORT);
        } else {
            favoritesManager.addFavorite(pickupLine, categoryName);
            toast = Toast.makeText(this, "Added to favorites", Toast.LENGTH_SHORT);
        }
        
        // Position toast 1 cm from the top of the screen
        // 1 cm = 0.394 inches, and at mdpi (160dpi), 1 inch = 160dp
        // So 1 cm = 0.394 * 160 ≈ 63dp, convert to pixels based on screen density
        android.util.DisplayMetrics displayMetrics = getResources().getDisplayMetrics();
        float density = displayMetrics.density;
        // 1 cm in dp: 1 cm = (1/2.54) inches = 0.394 inches
        // At mdpi (160dpi): 0.394 * 160 = 63.04 dp
        // Convert to pixels: 63.04 * density
        float oneCmInPixels = 63.04f * density;
        
        toast.setGravity(android.view.Gravity.CENTER_HORIZONTAL | android.view.Gravity.TOP, 0, (int)oneCmInPixels);
        
        toast.show();
        
        // Cancel toast after shorter duration (1000ms = 1 second)
        Handler handler = new Handler(Looper.getMainLooper());
        handler.postDelayed(() -> {
            try {
                toast.cancel();
            } catch (Exception e) {
                // Ignore if toast is already dismissed
            }
        }, 1000);
        
        // Notify adapter to update the current item
        adapter.notifyItemChanged(currentPosition);
    }

    public void onCopyClick(PickupLine pickupLine) {
        ClipboardManager clipboard = (ClipboardManager) getSystemService(CLIPBOARD_SERVICE);
        ClipData clip = ClipData.newPlainText("Pickup Line", pickupLine.getText());
        clipboard.setPrimaryClip(clip);
        Snackbar.make(viewPager, R.string.copied, Snackbar.LENGTH_SHORT).show();
    }

    public void onShareClick(PickupLine pickupLine) {
        Intent shareIntent = new Intent(Intent.ACTION_SEND);
        shareIntent.setType("text/plain");
        shareIntent.putExtra(Intent.EXTRA_TEXT, pickupLine.getText());
        startActivity(Intent.createChooser(shareIntent, getString(R.string.share)));
    }

    @Override
    protected void onPause() {
        super.onPause();
        // Backup: save position when activity is paused
        if (categoryName != null && positionManager != null) {
            positionManager.savePosition(categoryName, currentPosition);
        }
    }

    @Override
    public boolean onSupportNavigateUp() {
        onBackPressed();
        return true;
    }
}

