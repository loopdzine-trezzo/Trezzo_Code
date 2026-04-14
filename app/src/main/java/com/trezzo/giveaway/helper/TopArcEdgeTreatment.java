package com.trezzo.giveaway.helper;

import com.google.android.material.shape.EdgeTreatment;
import android.graphics.Path;

public class TopArcEdgeTreatment extends EdgeTreatment {

    private float radius;

    public TopArcEdgeTreatment(float radius) {
        this.radius = radius;
    }

    public void getEdgePath(float length, float center, float interpolation, Path path) {

        float middle = length / 2;

        // Start from left
        path.lineTo(middle - radius, 0);

        // Create inward arc (cut)
        path.quadTo(
                middle, radius * 2,
                middle + radius, 0
        );

        // Continue to right
        path.lineTo(length, 0);
    }
}