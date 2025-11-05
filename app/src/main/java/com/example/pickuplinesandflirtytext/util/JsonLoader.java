package com.aixsumi.pickuplinesandflirtytext.util;

import android.content.Context;
import android.util.Log;

import com.aixsumi.pickuplinesandflirtytext.model.CategoryData;
import com.aixsumi.pickuplinesandflirtytext.model.PickupLine;
import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;

import java.io.IOException;
import java.io.InputStream;
import java.lang.reflect.Type;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;

public class JsonLoader {
    private static final String TAG = "JsonLoader";

    public static CategoryData loadCategoryData(Context context, String fileName) {
        try {
            InputStream inputStream = context.getAssets().open(fileName);
            int size = inputStream.available();
            byte[] buffer = new byte[size];
            inputStream.read(buffer);
            inputStream.close();
            String json = new String(buffer, StandardCharsets.UTF_8);

            Gson gson = new Gson();
            return gson.fromJson(json, CategoryData.class);
        } catch (IOException e) {
            Log.e(TAG, "Error loading JSON file: " + fileName, e);
            return null;
        }
    }
}

