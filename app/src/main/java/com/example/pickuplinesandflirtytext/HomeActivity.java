package com.example.pickuplinesandflirtytext;

import android.content.Intent;
import android.os.Bundle;
import android.view.MenuItem;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.ActionBarDrawerToggle;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.core.view.GravityCompat;
import androidx.drawerlayout.widget.DrawerLayout;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.pickuplinesandflirtytext.adapter.CategoryAdapter;
import com.example.pickuplinesandflirtytext.model.Category;
import com.google.android.material.navigation.NavigationView;

import java.util.ArrayList;
import java.util.List;

public class HomeActivity extends AppCompatActivity implements NavigationView.OnNavigationItemSelectedListener, CategoryAdapter.OnCategoryClickListener {
    private DrawerLayout drawerLayout;
    private NavigationView navigationView;
    private RecyclerView recyclerView;
    private CategoryAdapter adapter;
    private List<Category> categories;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_home);

        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);

        drawerLayout = findViewById(R.id.drawer_layout);
        navigationView = findViewById(R.id.nav_view);
        recyclerView = findViewById(R.id.recycler_view);

        ActionBarDrawerToggle toggle = new ActionBarDrawerToggle(
                this, drawerLayout, toolbar,
                R.string.navigation_drawer_open,
                R.string.navigation_drawer_close);
        drawerLayout.addDrawerListener(toggle);
        toggle.syncState();

        navigationView.setNavigationItemSelectedListener(this);

        setupCategories();
        setupRecyclerView();
    }

    private void setupCategories() {
        categories = new ArrayList<>();
        categories.add(new Category("Romantic", R.color.romantic_color, R.drawable.ic_heart, "romantic.json"));
        categories.add(new Category("Flirty", R.color.flirty_color, R.drawable.ic_heart, "flirty.json"));
        categories.add(new Category("Cheesy", R.color.cheesy_color, R.drawable.ic_heart, "cheesy.json"));
        categories.add(new Category("Bold", R.color.bold_color, R.drawable.ic_heart, "bold.json"));
        categories.add(new Category("Sweetheart", R.color.sweetheart_color, R.drawable.ic_heart, "sweetheart.json"));
        categories.add(new Category("Corny", R.color.corny_color, R.drawable.ic_heart, "corny.json"));
        categories.add(new Category("Spicy", R.color.spicy_color, R.drawable.ic_heart, "spicy.json"));
        categories.add(new Category("Tricky", R.color.tricky_color, R.drawable.ic_heart, "tricky.json"));
        categories.add(new Category("Techie", R.color.techie_color, R.drawable.ic_heart, "techie.json"));
        categories.add(new Category("Foodie", R.color.foodie_color, R.drawable.ic_heart, "foodie.json"));
    }

    private void setupRecyclerView() {
        adapter = new CategoryAdapter(categories, this);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        recyclerView.setAdapter(adapter);
    }

    @Override
    public boolean onNavigationItemSelected(@NonNull MenuItem item) {
        int id = item.getItemId();

        if (id == R.id.nav_favorites) {
            Intent intent = new Intent(this, FavoritesActivity.class);
            startActivity(intent);
        } else if (id == R.id.nav_about) {
            Intent intent = new Intent(this, AboutActivity.class);
            startActivity(intent);
        } else if (id == R.id.nav_contact) {
            Intent intent = new Intent(this, ContactActivity.class);
            startActivity(intent);
        } else if (id == R.id.nav_privacy) {
            Intent intent = new Intent(this, PrivacyPolicyActivity.class);
            startActivity(intent);
        }

        drawerLayout.closeDrawer(GravityCompat.START);
        return true;
    }

    @Override
    public void onCategoryClick(Category category) {
        Intent intent = new Intent(this, CategoryDetailActivity.class);
        intent.putExtra("category_name", category.getName());
        intent.putExtra("category_file", category.getFileName());
        intent.putExtra("category_color", category.getColorResId());
        startActivity(intent);
    }

    @Override
    public void onBackPressed() {
        if (drawerLayout.isDrawerOpen(GravityCompat.START)) {
            drawerLayout.closeDrawer(GravityCompat.START);
        } else {
            super.onBackPressed();
        }
    }
}

