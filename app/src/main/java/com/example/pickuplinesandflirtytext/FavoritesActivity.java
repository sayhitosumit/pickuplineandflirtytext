package com.example.pickuplinesandflirtytext;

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
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.pickuplinesandflirtytext.adapter.FavoritesAdapter;
import com.example.pickuplinesandflirtytext.model.PickupLine;
import com.example.pickuplinesandflirtytext.util.FavoritesManager;
import com.google.android.material.snackbar.Snackbar;

import java.util.List;

public class FavoritesActivity extends AppCompatActivity {
    private RecyclerView recyclerView;
    private FavoritesAdapter adapter;
    private FavoritesManager favoritesManager;
    private TextView emptyView;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_favorites);

        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setDisplayShowHomeEnabled(true);
            getSupportActionBar().setTitle(R.string.favorites);
        }

        favoritesManager = new FavoritesManager(this);
        recyclerView = findViewById(R.id.recycler_view);
        emptyView = findViewById(R.id.empty_view);

        setupRecyclerView();
        loadFavorites();
    }

    private void setupRecyclerView() {
        adapter = new FavoritesAdapter(this);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        recyclerView.setAdapter(adapter);
    }

    private void loadFavorites() {
        List<FavoritesManager.FavoriteItem> favorites = favoritesManager.getFavorites();
        if (favorites.isEmpty()) {
            emptyView.setVisibility(View.VISIBLE);
            recyclerView.setVisibility(View.GONE);
        } else {
            emptyView.setVisibility(View.GONE);
            recyclerView.setVisibility(View.VISIBLE);
            adapter.setFavorites(favorites);
        }
    }

    public void onCopyClick(PickupLine pickupLine) {
        ClipboardManager clipboard = (ClipboardManager) getSystemService(CLIPBOARD_SERVICE);
        ClipData clip = ClipData.newPlainText("Pickup Line", pickupLine.getText());
        clipboard.setPrimaryClip(clip);
        Snackbar.make(recyclerView, R.string.copied, Snackbar.LENGTH_SHORT).show();
    }

    public void onShareClick(PickupLine pickupLine) {
        Intent shareIntent = new Intent(Intent.ACTION_SEND);
        shareIntent.setType("text/plain");
        shareIntent.putExtra(Intent.EXTRA_TEXT, pickupLine.getText());
        startActivity(Intent.createChooser(shareIntent, getString(R.string.share)));
    }

    public void onRemoveFavorite(PickupLine pickupLine, String category) {
        favoritesManager.removeFavorite(pickupLine, category);
        loadFavorites();
        Toast.makeText(this, "Removed from favorites", Toast.LENGTH_SHORT).show();
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadFavorites();
    }

    @Override
    public boolean onSupportNavigateUp() {
        onBackPressed();
        return true;
    }
}

