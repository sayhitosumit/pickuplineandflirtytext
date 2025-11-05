package com.aixsumi.pickuplinesandflirtytext.util;

import android.content.Context;
import android.content.SharedPreferences;
import android.util.Log;

import com.aixsumi.pickuplinesandflirtytext.model.PickupLine;
import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;

import java.lang.reflect.Type;
import java.util.ArrayList;
import java.util.List;

public class FavoritesManager {
    private static final String PREF_NAME = "favorites_prefs";
    private static final String KEY_FAVORITES = "favorites";
    private static final String TAG = "FavoritesManager";

    private SharedPreferences sharedPreferences;
    private Gson gson;

    public FavoritesManager(Context context) {
        sharedPreferences = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
        gson = new Gson();
    }

    public void addFavorite(PickupLine pickupLine, String category) {
        List<FavoriteItem> favorites = getFavorites();
        FavoriteItem item = new FavoriteItem(pickupLine, category);
        if (!favorites.contains(item)) {
            favorites.add(item);
            saveFavorites(favorites);
        }
    }

    public void removeFavorite(PickupLine pickupLine, String category) {
        List<FavoriteItem> favorites = getFavorites();
        favorites.remove(new FavoriteItem(pickupLine, category));
        saveFavorites(favorites);
    }

    public boolean isFavorite(PickupLine pickupLine, String category) {
        List<FavoriteItem> favorites = getFavorites();
        return favorites.contains(new FavoriteItem(pickupLine, category));
    }

    public List<FavoriteItem> getFavorites() {
        String json = sharedPreferences.getString(KEY_FAVORITES, null);
        if (json == null) {
            return new ArrayList<>();
        }
        try {
            Type type = new TypeToken<List<FavoriteItem>>() {}.getType();
            return gson.fromJson(json, type);
        } catch (Exception e) {
            Log.e(TAG, "Error loading favorites", e);
            return new ArrayList<>();
        }
    }

    private void saveFavorites(List<FavoriteItem> favorites) {
        String json = gson.toJson(favorites);
        sharedPreferences.edit().putString(KEY_FAVORITES, json).apply();
    }

    public static class FavoriteItem {
        private PickupLine pickupLine;
        private String category;

        public FavoriteItem(PickupLine pickupLine, String category) {
            this.pickupLine = pickupLine;
            this.category = category;
        }

        public PickupLine getPickupLine() {
            return pickupLine;
        }

        public String getCategory() {
            return category;
        }

        @Override
        public boolean equals(Object o) {
            if (this == o) return true;
            if (o == null || getClass() != o.getClass()) return false;
            FavoriteItem that = (FavoriteItem) o;
            return pickupLine.getId() == that.pickupLine.getId() &&
                    category.equals(that.category);
        }
    }
}

