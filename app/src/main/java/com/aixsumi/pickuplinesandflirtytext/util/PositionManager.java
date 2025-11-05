package com.aixsumi.pickuplinesandflirtytext.util;

import android.content.Context;
import android.content.SharedPreferences;

public class PositionManager {
    private static final String PREF_NAME = "category_positions_prefs";
    private static final String KEY_POSITION_PREFIX = "position_";

    private SharedPreferences sharedPreferences;

    public PositionManager(Context context) {
        sharedPreferences = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
    }

    /**
     * Save the current position for a specific category
     * @param categoryName The name of the category
     * @param position The position to save
     */
    public void savePosition(String categoryName, int position) {
        String key = KEY_POSITION_PREFIX + categoryName;
        sharedPreferences.edit().putInt(key, position).apply();
    }

    /**
     * Get the saved position for a specific category
     * @param categoryName The name of the category
     * @return The saved position, or 0 if not found
     */
    public int getPosition(String categoryName) {
        String key = KEY_POSITION_PREFIX + categoryName;
        return sharedPreferences.getInt(key, 0);
    }
}

