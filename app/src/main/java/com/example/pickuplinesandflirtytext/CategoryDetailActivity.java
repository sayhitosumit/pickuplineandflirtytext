package com.aixsumi.pickuplinesandflirtytext;

import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.ImageButton;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.core.content.ContextCompat;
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
        if (favoritesManager.isFavorite(pickupLine, categoryName)) {
            favoritesManager.removeFavorite(pickupLine, categoryName);
            Toast.makeText(this, "Removed from favorites", Toast.LENGTH_SHORT).show();
        } else {
            favoritesManager.addFavorite(pickupLine, categoryName);
            Toast.makeText(this, "Added to favorites", Toast.LENGTH_SHORT).show();
        }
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

