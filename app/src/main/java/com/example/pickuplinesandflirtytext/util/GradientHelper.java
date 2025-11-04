package com.example.pickuplinesandflirtytext.util;

import android.content.Context;
import android.graphics.drawable.GradientDrawable;
import androidx.core.content.ContextCompat;

import com.example.pickuplinesandflirtytext.R;

public class GradientHelper {
    
    /**
     * Creates a gradient drawable with slight color variations based on position
     * @param context Context to access resources
     * @param baseColorResId Base color resource ID
     * @param position Position in the list (for variation)
     * @return GradientDrawable with slight color variation
     */
    public static GradientDrawable createGradientForPosition(Context context, int baseColorResId, int position) {
        int baseColor = ContextCompat.getColor(context, baseColorResId);
        
        // Extract RGB components
        int red = (baseColor >> 16) & 0xFF;
        int green = (baseColor >> 8) & 0xFF;
        int blue = baseColor & 0xFF;
        
        // Create variation based on position (extremely visible changes)
        // Using sine/cosine for smooth color transitions with very large increments
        double angle = (position * 90.0) * Math.PI / 180.0; // 90 degrees per card for maximum distinct changes
        
        // Vary the color components differently for each RGB channel with very large variations
        int redVariation = (int) (Math.sin(angle) * 80);
        int greenVariation = (int) (Math.sin(angle + 2.0 * Math.PI / 3.0) * 80); // 120 degrees offset
        int blueVariation = (int) (Math.sin(angle + 4.0 * Math.PI / 3.0) * 80); // 240 degrees offset
        
        // Darken colors slightly for better text contrast (multiply by 0.85 to make them darker)
        int redStart = Math.max(0, Math.min(255, (int) ((red + redVariation) * 0.85)));
        int greenStart = Math.max(0, Math.min(255, (int) ((green + greenVariation) * 0.85)));
        int blueStart = Math.max(0, Math.min(255, (int) ((blue + blueVariation) * 0.85)));
        
        int startColor = (0xFF << 24) | (redStart << 16) | (greenStart << 8) | blueStart;
        
        // For end color, use a complementary variation with very large differences
        double angle2 = (position * 90.0 + 180.0) * Math.PI / 180.0;
        int redVariation2 = (int) (Math.sin(angle2) * 100);
        int greenVariation2 = (int) (Math.sin(angle2 + 2.0 * Math.PI / 3.0) * 100);
        int blueVariation2 = (int) (Math.sin(angle2 + 4.0 * Math.PI / 3.0) * 100);
        
        // Darken end color slightly for better text contrast
        int redEnd = Math.max(0, Math.min(255, (int) ((red + redVariation2) * 0.85)));
        int greenEnd = Math.max(0, Math.min(255, (int) ((green + greenVariation2) * 0.85)));
        int blueEnd = Math.max(0, Math.min(255, (int) ((blue + blueVariation2) * 0.85)));
        
        int endColor = (0xFF << 24) | (redEnd << 16) | (greenEnd << 8) | blueEnd;
        
        // Create gradient (pink to orange style)
        GradientDrawable gradient = new GradientDrawable(
            GradientDrawable.Orientation.TOP_BOTTOM,
            new int[]{startColor, endColor}
        );
        gradient.setCornerRadius(24f * context.getResources().getDisplayMetrics().density);
        
        return gradient;
    }
}

